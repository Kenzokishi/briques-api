package br.com.kenzokishi.briques;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

// Precisa de um PostgreSQL de teste (DATABASE_URL_TEST). Localmente: docker compose up -d db
@SpringBootTest(properties = {
        "spring.datasource.url=${DATABASE_URL_TEST:jdbc:postgresql://localhost:5432/briques_test}",
        "app.senha=senha-de-teste",
        "app.jwt-segredo=segredo-de-teste-com-mais-de-32-caracteres"
})
@AutoConfigureMockMvc
class ApiTest {

    @TestConfiguration
    static class RelogioFixo {
        @Bean
        @Primary
        Clock relogioDeTeste() {
            return Clock.fixed(Instant.parse("2026-11-20T15:00:00Z"), ZoneId.of("America/Porto_Velho"));
        }
    }

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired JdbcTemplate jdbc;

    private String token;

    @BeforeEach
    void limpar() throws Exception {
        jdbc.execute("TRUNCATE pagamento, venda, item RESTART IDENTITY CASCADE");
        var resposta = mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"usuario\":\"dono\",\"senha\":\"senha-de-teste\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        token = json.readTree(resposta).get("token").asText();
    }

    private ResultActions enviar(String url, String corpo) throws Exception {
        return mvc.perform(post(url).header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content(corpo));
    }

    private ResultActions buscar(String url) throws Exception {
        return mvc.perform(get(url).header("Authorization", "Bearer " + token));
    }

    private long comprar(String nome, String custo) throws Exception {
        var r = enviar("/itens", "{\"nome\":\"" + nome + "\",\"categoria\":\"kit\",\"custo\":" + custo + "}")
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return json.readTree(r).get("id").asLong();
    }

    private JsonNode ler(ResultActions r) throws Exception {
        return json.readTree(r.andReturn().getResponse().getContentAsString());
    }

    @Test
    void semTokenNaoEntra() throws Exception {
        mvc.perform(get("/itens")).andExpect(status().isUnauthorized());
    }

    @Test
    void senhaErradaNaoGeraToken() throws Exception {
        mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"usuario\":\"dono\",\"senha\":\"errada\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void validaOsCampos() throws Exception {
        enviar("/itens", "{\"nome\":\"\",\"categoria\":\"kit\",\"custo\":-1}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos", hasSize(2)));
    }

    @Test
    void vendaComRoloEFiadoSoConfirmaNoFim() throws Exception {
        long kit = comprar("Kit Ryzen 5 + B450", "1000.00");

        // Vende por 1.500: 300 em peça (rolo), 700 na hora e 500 no fiado. Taxa de 50.
        var venda = ler(enviar("/vendas", """
                {"itemId": %d, "valor": 1500, "taxas": 50, "cliente": "João",
                 "rolos": [{"nome": "GTX 1050 Ti", "categoria": "placa de vídeo", "valorAtribuido": 300}],
                 "pagoAgora": 700}
                """.formatted(kit)).andExpect(status().isCreated()));

        long vendaId = venda.get("id").asLong();
        long rolo = venda.get("rolosIds").get(0).asLong();
        org.assertj.core.api.Assertions.assertThat(venda.get("lucro").decimalValue()).isEqualByComparingTo("450");
        org.assertj.core.api.Assertions.assertThat(venda.get("saldoAReceber").decimalValue()).isEqualByComparingTo("500");
        org.assertj.core.api.Assertions.assertThat(venda.get("situacao").asText()).isEqualTo("A_CONFIRMAR");

        // O rolo entrou no estoque com custo 300
        buscar("/itens/" + rolo).andExpect(jsonPath("$.origem").value("ROLO"))
                .andExpect(jsonPath("$.custo").value(300.0))
                .andExpect(jsonPath("$.vendaOrigemId").value(vendaId));

        // Cliente paga o resto, mas o rolo ainda não foi vendido
        enviar("/vendas/" + vendaId + "/pagamentos", "{\"valor\": 500}")
                .andExpect(jsonPath("$.saldoAReceber").value(0))
                .andExpect(jsonPath("$.situacao").value("A_CONFIRMAR"));

        // Vende o rolo: agora o primeiro negócio está confirmado
        enviar("/vendas", "{\"itemId\": %d, \"valor\": 420, \"pagoAgora\": 420}".formatted(rolo))
                .andExpect(status().isCreated());
        buscar("/vendas/" + vendaId).andExpect(jsonPath("$.situacao").value("CONFIRMADO"));

        // Relatório do mês: 450 confirmado + 120 do rolo
        buscar("/relatorios/mes?mes=2026-11")
                .andExpect(jsonPath("$.vendas").value(2))
                .andExpect(jsonPath("$.faturamento").value(1920.0))
                .andExpect(jsonPath("$.lucroConfirmado").value(570.0))
                .andExpect(jsonPath("$.aReceberNoTotal").value(0));
    }

    @Test
    void naoVendeDuasVezesNemAceitaRoloMaiorQueAVenda() throws Exception {
        long item = comprar("SSD 480GB", "120.00");
        enviar("/vendas", "{\"itemId\": %d, \"valor\": 100, \"rolos\": [{\"nome\":\"HD\",\"categoria\":\"hd\",\"valorAtribuido\":150}]}"
                .formatted(item)).andExpect(status().isUnprocessableEntity());
        enviar("/vendas", "{\"itemId\": %d, \"valor\": 180}".formatted(item)).andExpect(status().isCreated());
        enviar("/vendas", "{\"itemId\": %d, \"valor\": 180}".formatted(item)).andExpect(status().isUnprocessableEntity());
    }

    @Test
    void naoRecebeMaisQueOSaldo() throws Exception {
        long item = comprar("Fonte 600W", "150.00");
        long venda = ler(enviar("/vendas", "{\"itemId\": %d, \"valor\": 250, \"pagoAgora\": 200}".formatted(item))).get("id").asLong();
        enviar("/vendas/" + venda + "/pagamentos", "{\"valor\": 60}").andExpect(status().isUnprocessableEntity());
        buscar("/vendas?fiado=true").andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void desmontaKitDividindoOCusto() throws Exception {
        long kit = comprar("Kit i5 + H410 + 8GB", "1000.00");
        enviar("/itens/" + kit + "/desmontar", """
                {"pecas": [
                  {"nome": "i5 10400", "categoria": "processador", "valorEstimado": 600},
                  {"nome": "H410", "categoria": "placa-mãe", "valorEstimado": 300},
                  {"nome": "8GB DDR4", "categoria": "memória", "valorEstimado": 100}]}
                """)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].custo").value(600.0))
                .andExpect(jsonPath("$[1].custo").value(300.0))
                .andExpect(jsonPath("$[2].custo").value(100.0))
                .andExpect(jsonPath("$[0].kitOrigemId").value(kit));

        buscar("/itens/" + kit).andExpect(jsonPath("$.status").value("DESMONTADO"));
        buscar("/itens").andExpect(jsonPath("$", hasSize(3)));
    }

    @Test
    void relatorioMostraEstoqueParado() throws Exception {
        enviar("/itens", "{\"nome\":\"Gabinete antigo\",\"categoria\":\"gabinete\",\"custo\":80,\"dataEntrada\":\"2026-09-01\"}")
                .andExpect(status().isCreated());
        comprar("Placa nova", "300");
        buscar("/relatorios/mes?mes=2026-11")
                .andExpect(jsonPath("$.itensEmEstoque").value(2))
                .andExpect(jsonPath("$.custoDoEstoque").value(380.0))
                .andExpect(jsonPath("$.parados", hasSize(1)))
                .andExpect(jsonPath("$.parados[0].dias").value(80));
    }
}
