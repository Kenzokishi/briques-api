package br.com.kenzokishi.briques;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.kenzokishi.briques.item.Rateio;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

class RateioTest {

    private static BigDecimal r(String v) {
        return new BigDecimal(v);
    }

    @Test
    void divideNaProporcaoDoValorEstimado() {
        var partes = Rateio.dividir(r("1000.00"), List.of(r("600"), r("300"), r("100")));
        assertThat(partes).containsExactly(r("600.00"), r("300.00"), r("100.00"));
    }

    @Test
    void aUltimaPecaFicaComADiferencaDoArredondamento() {
        var partes = Rateio.dividir(r("100.00"), List.of(r("1"), r("1"), r("1")));
        assertThat(partes).containsExactly(r("33.33"), r("33.33"), r("33.34"));
        assertThat(partes.stream().reduce(BigDecimal.ZERO, BigDecimal::add)).isEqualByComparingTo("100.00");
    }

    @Test
    void recusaListaVazia() {
        assertThatThrownBy(() -> Rateio.dividir(r("10"), List.of())).isInstanceOf(IllegalArgumentException.class);
    }
}
