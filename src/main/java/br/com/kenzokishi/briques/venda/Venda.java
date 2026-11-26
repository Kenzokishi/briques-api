package br.com.kenzokishi.briques.venda;

import br.com.kenzokishi.briques.item.Item;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.OrderBy;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Venda {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "item_id")
    private Item item;

    private BigDecimal valor;
    private BigDecimal taxas = BigDecimal.ZERO;
    private LocalDate data;
    private String cliente;

    @OneToMany(mappedBy = "venda", cascade = CascadeType.ALL)
    @OrderBy("data, id")
    private List<Pagamento> pagamentos = new ArrayList<>();

    protected Venda() { }

    public Venda(Item item, BigDecimal valor, BigDecimal taxas, LocalDate data, String cliente) {
        this.item = item;
        this.valor = valor;
        this.taxas = taxas;
        this.data = data;
        this.cliente = cliente;
    }

    public void receber(BigDecimal quantia, LocalDate dia) {
        pagamentos.add(new Pagamento(this, quantia, dia));
    }

    public BigDecimal recebidoEmDinheiro() {
        return pagamentos.stream().map(Pagamento::getValor).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Long getId() { return id; }
    public Item getItem() { return item; }
    public BigDecimal getValor() { return valor; }
    public BigDecimal getTaxas() { return taxas; }
    public LocalDate getData() { return data; }
    public String getCliente() { return cliente; }
    public List<Pagamento> getPagamentos() { return pagamentos; }
}
