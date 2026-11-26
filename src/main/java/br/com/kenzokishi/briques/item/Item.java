package br.com.kenzokishi.briques.item;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
public class Item {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nome;
    private String categoria;
    private BigDecimal custo;

    @Enumerated(EnumType.STRING)
    private StatusItem status = StatusItem.EM_ESTOQUE;

    @Enumerated(EnumType.STRING)
    private OrigemItem origem = OrigemItem.COMPRA;

    private LocalDate dataEntrada;

    @Column(name = "kit_origem_id")
    private Long kitOrigemId;

    @Column(name = "venda_origem_id")
    private Long vendaOrigemId;

    private String observacao;

    protected Item() { }

    public Item(String nome, String categoria, BigDecimal custo, OrigemItem origem, LocalDate dataEntrada) {
        this.nome = nome;
        this.categoria = categoria;
        this.custo = custo;
        this.origem = origem;
        this.dataEntrada = dataEntrada;
    }

    public boolean emEstoque() {
        return status == StatusItem.EM_ESTOQUE;
    }

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public String getCategoria() { return categoria; }
    public BigDecimal getCusto() { return custo; }
    public StatusItem getStatus() { return status; }
    public OrigemItem getOrigem() { return origem; }
    public LocalDate getDataEntrada() { return dataEntrada; }
    public Long getKitOrigemId() { return kitOrigemId; }
    public Long getVendaOrigemId() { return vendaOrigemId; }
    public String getObservacao() { return observacao; }

    public void setStatus(StatusItem status) { this.status = status; }
    public void setKitOrigemId(Long kitOrigemId) { this.kitOrigemId = kitOrigemId; }
    public void setVendaOrigemId(Long vendaOrigemId) { this.vendaOrigemId = vendaOrigemId; }
    public void setObservacao(String observacao) { this.observacao = observacao; }
}
