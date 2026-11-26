package br.com.kenzokishi.briques.item;

import br.com.kenzokishi.briques.comum.NaoEncontradoException;
import br.com.kenzokishi.briques.comum.RegraDeNegocioException;
import br.com.kenzokishi.briques.item.ItemDtos.Desmonte;
import br.com.kenzokishi.briques.item.ItemDtos.NovoItem;
import br.com.kenzokishi.briques.item.ItemDtos.PecaDoKit;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ItemService {

    private final ItemRepository itens;
    private final Clock relogio;

    public ItemService(ItemRepository itens, Clock relogio) {
        this.itens = itens;
        this.relogio = relogio;
    }

    @Transactional
    public Item comprar(NovoItem novo) {
        var data = novo.dataEntrada() != null ? novo.dataEntrada() : LocalDate.now(relogio);
        var item = new Item(novo.nome().trim(), novo.categoria().trim(), novo.custo(), OrigemItem.COMPRA, data);
        item.setObservacao(novo.observacao());
        return itens.save(item);
    }

    public Item buscar(Long id) {
        return itens.findById(id).orElseThrow(() -> new NaoEncontradoException("Item " + id + " não encontrado"));
    }

    public List<Item> listar(StatusItem status, String categoria) {
        var s = status != null ? status : StatusItem.EM_ESTOQUE;
        if (categoria != null && !categoria.isBlank()) {
            return itens.findByStatusAndCategoriaIgnoreCaseOrderByDataEntradaAsc(s, categoria.trim());
        }
        return itens.findByStatusOrderByDataEntradaAsc(s);
    }

    /** Desmonta um kit: o kit sai do estoque e cada peça entra com uma parte do custo dele. */
    @Transactional
    public List<Item> desmontar(Long kitId, Desmonte desmonte) {
        var kit = buscar(kitId);
        if (!kit.emEstoque()) {
            throw new RegraDeNegocioException("Só dá para desmontar um item que está em estoque");
        }
        var custos = Rateio.dividir(kit.getCusto(), desmonte.pecas().stream().map(PecaDoKit::valorEstimado).toList());
        var hoje = LocalDate.now(relogio);
        List<Item> pecas = new ArrayList<>();
        for (int i = 0; i < desmonte.pecas().size(); i++) {
            var p = desmonte.pecas().get(i);
            var peca = new Item(p.nome().trim(), p.categoria().trim(), custos.get(i), OrigemItem.DESMONTE, hoje);
            peca.setKitOrigemId(kit.getId());
            pecas.add(peca);
        }
        kit.setStatus(StatusItem.DESMONTADO);
        return itens.saveAll(pecas);
    }
}
