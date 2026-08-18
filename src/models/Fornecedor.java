package src.models;

import java.io.Serializable;

public class Fornecedor implements Serializable {
    private static final long serialVersionUID = 1L;
    private int id;
    private String nome;

    public Fornecedor(int id, String nome) {
        this.id = id;
        this.nome = nome;
    }

    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    @Override
    public String toString() {
        if (id == -1) {
            return nome;
        }
        return id + " - " + nome;
    }
}


