package br.com.kenzokishi.briques.venda;

import java.math.BigDecimal;

/**
 * As contas de uma venda.
 *
 * <p>O cliente paga parte em dinheiro e, às vezes, parte com peças (o "rolo"). O lucro é o valor da venda
 * menos o custo do item e as taxas. Esse lucro só é considerado "confirmado" quando todo o dinheiro já
 * entrou e todas as peças recebidas como rolo já foram vendidas ou desmontadas.
 */
public record Negocio(
        BigDecimal valor,
        BigDecimal custoItem,
        BigDecimal taxas,
        BigDecimal valorEmRolos,
        BigDecimal recebidoEmDinheiro,
        int rolosAindaEmEstoque) {

    public enum Situacao { CONFIRMADO, A_CONFIRMAR }

    public BigDecimal lucro() {
        return valor.subtract(custoItem).subtract(taxas);
    }

    /** Quanto do valor da venda o cliente paga em dinheiro. */
    public BigDecimal devidoEmDinheiro() {
        return valor.subtract(valorEmRolos);
    }

    /** O que ainda falta o cliente pagar (fiado). */
    public BigDecimal saldoAReceber() {
        return devidoEmDinheiro().subtract(recebidoEmDinheiro).max(BigDecimal.ZERO);
    }

    public Situacao situacao() {
        return saldoAReceber().signum() == 0 && rolosAindaEmEstoque == 0 ? Situacao.CONFIRMADO : Situacao.A_CONFIRMAR;
    }
}
