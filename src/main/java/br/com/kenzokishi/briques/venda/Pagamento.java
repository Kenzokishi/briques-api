package br.com.kenzokishi.briques.venda;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
public class Pagamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "venda_id")
    private Venda venda;

    private BigDecimal valor;
    private LocalDate data;

    protected Pagamento() { }

    Pagamento(Venda venda, BigDecimal valor, LocalDate data) {
        this.venda = venda;
        this.valor = valor;
        this.data = data;
    }

    public Long getId() { return id; }
    public BigDecimal getValor() { return valor; }
    public LocalDate getData() { return data; }
}
