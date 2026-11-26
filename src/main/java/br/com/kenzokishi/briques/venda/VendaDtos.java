package br.com.kenzokishi.briques.venda;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public final class VendaDtos {

    private VendaDtos() { }

    /** Peça que o cliente deu como parte do pagamento. */
    public record Rolo(
            @NotBlank @Size(max = 120) String nome,
            @NotBlank @Size(max = 40) String categoria,
            @NotNull @DecimalMin("0.01") BigDecimal valorAtribuido) { }

    public record NovaVenda(
            @NotNull Long itemId,
            @NotNull @DecimalMin("0.01") BigDecimal valor,
            @DecimalMin("0.00") BigDecimal taxas,
            @PastOrPresent LocalDate data,
            @Size(max = 100) String cliente,
            List<@Valid Rolo> rolos,
            @DecimalMin("0.00") BigDecimal pagoAgora) { }

    public record NovoPagamento(
            @NotNull @DecimalMin("0.01") BigDecimal valor,
            @PastOrPresent LocalDate data) { }

    public record PagamentoResposta(BigDecimal valor, LocalDate data) { }

    public record VendaResposta(
            Long id, Long itemId, String item, String cliente, LocalDate data,
            BigDecimal valor, BigDecimal custoItem, BigDecimal taxas, BigDecimal lucro,
            BigDecimal valorEmRolos, List<Long> rolosIds,
            BigDecimal recebidoEmDinheiro, BigDecimal saldoAReceber,
            Negocio.Situacao situacao, List<PagamentoResposta> pagamentos) { }
}
