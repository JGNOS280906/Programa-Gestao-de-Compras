package src.models;

import java.io.Serializable;

public class Compra implements Serializable {
    private static final long serialVersionUID = 2L;
    private int idCompra;
    private Produto produto;
    private Fornecedor fornecedor;
    private int quantidade;
    private float valorCompra;
    private String data;
    private String descricao;

    public Compra(int idCompra, Produto produto, Fornecedor fornecedor, int quantidade, float valorCompra, String data, String descricao) {
        this.idCompra = idCompra;
        this.produto = produto;
        this.fornecedor = fornecedor;
        this.quantidade = quantidade;
        this.valorCompra = valorCompra;
        this.data = data;
        this.descricao = descricao;
    }

    public int getIdCompra() {
        return idCompra;
    }

    public Produto getProduto() {
        return produto;
    }

    public void setProduto(Produto p) {
        this.produto = p;
    }

    public Fornecedor getFornecedor() {
        return fornecedor;
    }

    public void setFornecedor(Fornecedor f) {
        this.fornecedor = f;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(int q) {
        this.quantidade = q;
    }

    public float getValorCompra() {
        return valorCompra;
    }

    public void setValorCompra(float v) {
        this.valorCompra = v;
    }

    public String getData() {
        return data;
    }

    public void setData(String d) {
        this.data = d;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String d) {
        this.descricao = d;
    }
}

