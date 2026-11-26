package br.com.kenzokishi.briques.venda;

import br.com.kenzokishi.briques.venda.VendaDtos.NovaVenda;
import br.com.kenzokishi.briques.venda.VendaDtos.NovoPagamento;
import br.com.kenzokishi.briques.venda.VendaDtos.VendaResposta;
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
@RequestMapping("/vendas")
@Tag(name = "Vendas")
@SecurityRequirement(name = "jwt")
public class VendaController {

    private final VendaService servico;

    public VendaController(VendaService servico) {
        this.servico = servico;
    }

    @PostMapping
    @Operation(summary = "Registra uma venda, com rolos e pagamento parcial opcionais")
    public ResponseEntity<VendaResposta> vender(@Valid @RequestBody NovaVenda nova) {
        var venda = servico.vender(nova);
        return ResponseEntity.created(URI.create("/vendas/" + venda.id())).body(venda);
    }

    @GetMapping
    @Operation(summary = "Lista as vendas; com fiado=true, só as que ainda têm saldo a receber")
    public List<VendaResposta> listar(@RequestParam(defaultValue = "false") boolean fiado) {
        return fiado ? servico.comSaldo() : servico.listar();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Detalha uma venda com lucro, rolos e pagamentos")
    public VendaResposta detalhar(@PathVariable Long id) {
        return servico.detalhar(id);
    }

    @PostMapping("/{id}/pagamentos")
    @Operation(summary = "Registra um pagamento do fiado")
    public VendaResposta receber(@PathVariable Long id, @Valid @RequestBody NovoPagamento pagamento) {
        return servico.receber(id, pagamento);
    }
}
