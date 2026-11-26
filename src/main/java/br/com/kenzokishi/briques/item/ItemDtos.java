package br.com.kenzokishi.briques.item;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public final class ItemDtos {

    private ItemDtos() { }

    public record NovoItem(
            @NotBlank @Size(max = 120) String nome,
            @NotBlank @Size(max = 40) String categoria,
            @NotNull @DecimalMin("0.00") BigDecimal custo,
            @PastOrPresent LocalDate dataEntrada,
            @Size(max = 500) String observacao) { }

    public record PecaDoKit(
            @NotBlank @Size(max = 120) String nome,
            @NotBlank @Size(max = 40) String categoria,
            @NotNull @DecimalMin(value = "0.01") BigDecimal valorEstimado) { }

    public record Desmonte(@NotEmpty @Size(min = 2) List<@Valid PecaDoKit> pecas) { }

    public record ItemResposta(
            Long id, String nome, String categoria, BigDecimal custo, StatusItem status, OrigemItem origem,
            LocalDate dataEntrada, Long kitOrigemId, Long vendaOrigemId, String observacao) {

        public static ItemResposta de(Item i) {
            return new ItemResposta(i.getId(), i.getNome(), i.getCategoria(), i.getCusto(), i.getStatus(), i.getOrigem(),
                    i.getDataEntrada(), i.getKitOrigemId(), i.getVendaOrigemId(), i.getObservacao());
        }
    }
}
