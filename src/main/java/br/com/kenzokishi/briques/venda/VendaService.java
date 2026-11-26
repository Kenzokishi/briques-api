package br.com.kenzokishi.briques.venda;

import br.com.kenzokishi.briques.comum.NaoEncontradoException;
import br.com.kenzokishi.briques.comum.RegraDeNegocioException;
import br.com.kenzokishi.briques.item.Item;
import br.com.kenzokishi.briques.item.ItemRepository;
import br.com.kenzokishi.briques.item.ItemService;
import br.com.kenzokishi.briques.item.OrigemItem;
import br.com.kenzokishi.briques.item.StatusItem;
import br.com.kenzokishi.briques.venda.VendaDtos.NovaVenda;
import br.com.kenzokishi.briques.venda.VendaDtos.NovoPagamento;
import br.com.kenzokishi.briques.venda.VendaDtos.PagamentoResposta;
import br.com.kenzokishi.briques.venda.VendaDtos.Rolo;
import br.com.kenzokishi.briques.venda.VendaDtos.VendaResposta;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class VendaService {

    private final VendaRepository vendas;
    private final ItemRepository itens;
    private final ItemService itemService;
    private final Clock relogio;

    public VendaService(VendaRepository vendas, ItemRepository itens, ItemService itemService, Clock relogio) {
        this.vendas = vendas;
        this.itens = itens;
        this.itemService = itemService;
        this.relogio = relogio;
    }

    @Transactional
    public VendaResposta vender(NovaVenda nova) {
        Item item = itemService.buscar(nova.itemId());
        if (!item.emEstoque()) {
            throw new RegraDeNegocioException("O item " + item.getId() + " não está em estoque");
        }
        List<Rolo> rolos = nova.rolos() != null ? nova.rolos() : List.of();
        BigDecimal emRolos = rolos.stream().map(Rolo::valorAtribuido).reduce(BigDecimal.ZERO, BigDecimal::add);
        if (emRolos.compareTo(nova.valor()) > 0) {
            throw new RegraDeNegocioException("O valor dos rolos passa do valor da venda");
        }
        BigDecimal pagoAgora = nova.pagoAgora() != null ? nova.pagoAgora() : BigDecimal.ZERO;
        if (pagoAgora.compareTo(nova.valor().subtract(emRolos)) > 0) {
            throw new RegraDeNegocioException("O valor pago passa do que falta em dinheiro");
        }

        LocalDate dia = nova.data() != null ? nova.data() : LocalDate.now(relogio);
        BigDecimal taxas = nova.taxas() != null ? nova.taxas() : BigDecimal.ZERO;
        var venda = new Venda(item, nova.valor(), taxas, dia, nova.cliente());
        if (pagoAgora.signum() > 0) venda.receber(pagoAgora, dia);
        vendas.save(venda);
        item.setStatus(StatusItem.VENDIDO);

        // Cada peça recebida no rolo entra no estoque com custo igual ao valor que foi dado a ela.
        for (Rolo r : rolos) {
            var novoItem = new Item(r.nome().trim(), r.categoria().trim(), r.valorAtribuido(), OrigemItem.ROLO, dia);
            novoItem.setVendaOrigemId(venda.getId());
            itens.save(novoItem);
        }
        return resposta(venda);
    }

    @Transactional
    public VendaResposta receber(Long vendaId, NovoPagamento pagamento) {
        var venda = buscar(vendaId);
        var saldo = negocio(venda).saldoAReceber();
        if (pagamento.valor().compareTo(saldo) > 0) {
            throw new RegraDeNegocioException("O pagamento passa do saldo a receber (R$ " + saldo + ")");
        }
        venda.receber(pagamento.valor(), pagamento.data() != null ? pagamento.data() : LocalDate.now(relogio));
        return resposta(venda);
    }

    @Transactional(readOnly = true)
    public VendaResposta detalhar(Long id) {
        return resposta(buscar(id));
    }

    @Transactional(readOnly = true)
    public List<VendaResposta> listar() {
        return vendas.findAllByOrderByDataDescIdDesc().stream().map(this::resposta).toList();
    }

    @Transactional(readOnly = true)
    public List<VendaResposta> doPeriodo(LocalDate inicio, LocalDate fim) {
        return vendas.findByDataBetweenOrderByDataAscIdAsc(inicio, fim).stream().map(this::resposta).toList();
    }

    @Transactional(readOnly = true)
    public List<VendaResposta> comSaldo() {
        return listar().stream().filter(v -> v.saldoAReceber().signum() > 0).toList();
    }

    private Venda buscar(Long id) {
        return vendas.findById(id).orElseThrow(() -> new NaoEncontradoException("Venda " + id + " não encontrada"));
    }

    private Negocio negocio(Venda venda) {
        var rolos = itens.findByVendaOrigemId(venda.getId());
        var emRolos = rolos.stream().map(Item::getCusto).reduce(BigDecimal.ZERO, BigDecimal::add);
        int pendentes = (int) rolos.stream().filter(r -> r.getStatus() == StatusItem.EM_ESTOQUE).count();
        return new Negocio(venda.getValor(), venda.getItem().getCusto(), venda.getTaxas(), emRolos,
                venda.recebidoEmDinheiro(), pendentes);
    }

    private VendaResposta resposta(Venda v) {
        var n = negocio(v);
        var rolosIds = itens.findByVendaOrigemId(v.getId()).stream().map(Item::getId).toList();
        var pagamentos = v.getPagamentos().stream().map(p -> new PagamentoResposta(p.getValor(), p.getData())).toList();
        return new VendaResposta(v.getId(), v.getItem().getId(), v.getItem().getNome(), v.getCliente(), v.getData(),
                v.getValor(), v.getItem().getCusto(), v.getTaxas(), n.lucro(), n.valorEmRolos(), rolosIds,
                n.recebidoEmDinheiro(), n.saldoAReceber(), n.situacao(), pagamentos);
    }
}
