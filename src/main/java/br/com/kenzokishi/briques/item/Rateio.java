package br.com.kenzokishi.briques.item;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/** Divide o custo de um kit entre as peças, na proporção do valor estimado de cada uma. */
public final class Rateio {

    private Rateio() { }

    public static List<BigDecimal> dividir(BigDecimal custoTotal, List<BigDecimal> pesos) {
        if (pesos.isEmpty()) throw new IllegalArgumentException("Informe pelo menos uma peça");
        BigDecimal somaPesos = pesos.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        if (somaPesos.signum() <= 0) throw new IllegalArgumentException("Os valores estimados precisam ser maiores que zero");

        List<BigDecimal> partes = new ArrayList<>();
        BigDecimal distribuido = BigDecimal.ZERO;
        for (int i = 0; i < pesos.size(); i++) {
            BigDecimal parte;
            if (i == pesos.size() - 1) {
                // A última peça fica com a diferença dos arredondamentos, para a soma bater com o custo do kit.
                parte = custoTotal.subtract(distribuido);
            } else {
                parte = custoTotal.multiply(pesos.get(i)).divide(somaPesos, 2, RoundingMode.HALF_UP);
                distribuido = distribuido.add(parte);
            }
            partes.add(parte.setScale(2, RoundingMode.HALF_UP));
        }
        return partes;
    }
}
