package br.com.kenzokishi.briques.relatorio;

import br.com.kenzokishi.briques.config.AppProperties;
import br.com.kenzokishi.briques.item.Item;
import br.com.kenzokishi.briques.item.ItemRepository;
import br.com.kenzokishi.briques.item.StatusItem;
import br.com.kenzokishi.briques.venda.Negocio;
import br.com.kenzokishi.briques.venda.VendaDtos.VendaResposta;
import br.com.kenzokishi.briques.venda.VendaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.function.Function;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/relatorios")
@Tag(name = "Relatórios")
@SecurityRequirement(name = "jwt")
public class RelatorioController {

    public record ItemParado(Long id, String nome, BigDecimal custo, LocalDate dataEntrada, long dias) { }

    public record Mes(
            String mes, int vendas, BigDecimal faturamento,
            BigDecimal lucroConfirmado, BigDecimal lucroAConfirmar,
            BigDecimal aReceberNoTotal, int itensEmEstoque, BigDecimal custoDoEstoque,
            List<ItemParado> parados) { }

    private final VendaService vendas;
    private final ItemRepository itens;
    private final AppProperties props;
    private final Clock relogio;

    public RelatorioController(VendaService vendas, ItemRepository itens, AppProperties props, Clock relogio) {
        this.vendas = vendas;
        this.itens = itens;
        this.props = props;
        this.relogio = relogio;
    }

    @GetMapping("/mes")
    @Operation(summary = "Resumo do mês: faturamento, lucro confirmado e a confirmar, fiado e estoque parado")
    public Mes mes(@RequestParam(required = false) YearMonth mes) {
        var hoje = LocalDate.now(relogio);
        var m = mes != null ? mes : YearMonth.from(hoje);
        List<VendaResposta> doMes = vendas.doPeriodo(m.atDay(1), m.atEndOfMonth());

        var confirmado = soma(doMes.stream().filter(v -> v.situacao() == Negocio.Situacao.CONFIRMADO).toList(), VendaResposta::lucro);
        var aConfirmar = soma(doMes.stream().filter(v -> v.situacao() == Negocio.Situacao.A_CONFIRMAR).toList(), VendaResposta::lucro);
        var aReceber = soma(vendas.comSaldo(), VendaResposta::saldoAReceber);

        List<Item> estoque = itens.findByStatusOrderByDataEntradaAsc(StatusItem.EM_ESTOQUE);
        var custoEstoque = estoque.stream().map(Item::getCusto).reduce(BigDecimal.ZERO, BigDecimal::add);
        var limite = hoje.minusDays(props.diasParado());
        var parados = itens.findByStatusAndDataEntradaBeforeOrderByDataEntradaAsc(StatusItem.EM_ESTOQUE, limite).stream()
                .map(i -> new ItemParado(i.getId(), i.getNome(), i.getCusto(), i.getDataEntrada(),
                        java.time.temporal.ChronoUnit.DAYS.between(i.getDataEntrada(), hoje)))
                .toList();

        return new Mes(m.toString(), doMes.size(), soma(doMes, VendaResposta::valor), confirmado, aConfirmar,
                aReceber, estoque.size(), custoEstoque, parados);
    }

    private static BigDecimal soma(List<VendaResposta> lista, Function<VendaResposta, BigDecimal> campo) {
        return lista.stream().map(campo).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
