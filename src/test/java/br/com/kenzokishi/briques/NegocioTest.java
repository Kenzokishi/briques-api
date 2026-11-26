package br.com.kenzokishi.briques;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.kenzokishi.briques.venda.Negocio;
import br.com.kenzokishi.briques.venda.Negocio.Situacao;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class NegocioTest {

    private static Negocio negocio(String recebido, int rolosEmEstoque) {
        // Venda de R$ 1.500 de um item que custou R$ 1.000, com R$ 50 de taxa e R$ 300 pagos com uma peça.
        return new Negocio(new BigDecimal("1500"), new BigDecimal("1000"), new BigDecimal("50"),
                new BigDecimal("300"), new BigDecimal(recebido), rolosEmEstoque);
    }

    @Test
    void lucroDescontaCustoETaxas() {
        assertThat(negocio("0", 0).lucro()).isEqualByComparingTo("450");
    }

    @Test
    void saldoEhODinheiroQueFalta() {
        var n = negocio("700", 1);
        assertThat(n.devidoEmDinheiro()).isEqualByComparingTo("1200");
        assertThat(n.saldoAReceber()).isEqualByComparingTo("500");
        assertThat(n.situacao()).isEqualTo(Situacao.A_CONFIRMAR);
    }

    @Test
    void soConfirmaQuandoODinheiroEntrouEORoloFoiVendido() {
        assertThat(negocio("1200", 1).situacao()).isEqualTo(Situacao.A_CONFIRMAR);
        assertThat(negocio("1200", 0).situacao()).isEqualTo(Situacao.CONFIRMADO);
    }
}
