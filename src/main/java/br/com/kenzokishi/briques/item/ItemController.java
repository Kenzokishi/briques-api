package br.com.kenzokishi.briques.item;

import br.com.kenzokishi.briques.item.ItemDtos.Desmonte;
import br.com.kenzokishi.briques.item.ItemDtos.ItemResposta;
import br.com.kenzokishi.briques.item.ItemDtos.NovoItem;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/itens")
@Tag(name = "Estoque")
@SecurityRequirement(name = "jwt")
public class ItemController {

    private final ItemService servico;

    public ItemController(ItemService servico) {
        this.servico = servico;
    }

    @GetMapping
    @Operation(summary = "Lista os itens por status (padrão: em estoque), do mais antigo para o mais novo")
    public List<ItemResposta> listar(@RequestParam(required = false) StatusItem status,
                                     @RequestParam(required = false) String categoria) {
        return servico.listar(status, categoria).stream().map(ItemResposta::de).toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca um item")
    public ItemResposta buscar(@PathVariable Long id) {
        return ItemResposta.de(servico.buscar(id));
    }

    @PostMapping
    @Operation(summary = "Registra a compra de uma peça ou kit")
    public ResponseEntity<ItemResposta> comprar(@Valid @RequestBody NovoItem novo) {
        var item = servico.comprar(novo);
        return ResponseEntity.created(URI.create("/itens/" + item.getId())).body(ItemResposta.de(item));
    }

    @PostMapping("/{id}/desmontar")
    @Operation(summary = "Desmonta um kit em peças, dividindo o custo pelo valor estimado de cada peça")
    public List<ItemResposta> desmontar(@PathVariable Long id, @Valid @RequestBody Desmonte desmonte) {
        return servico.desmontar(id, desmonte).stream().map(ItemResposta::de).toList();
    }
}
