package com.example.ac2_1205;

public class Receita {
    private String id;
    private String nome;
    private String categoria;
    private int tempo;
    private String ingredientes;
    private String dificuldade;
    private boolean favorito;

    public Receita(){}

    public Receita(String id, String nome, String categoria, int tempo, String ingredientes, String dificuldade, boolean favorito) {
        this.id = id;
        this.nome = nome;
        this.categoria = categoria;
        this.tempo = tempo;
        this.ingredientes = ingredientes;
        this.dificuldade = dificuldade;
        this.favorito = favorito;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public int getTempo() {
        return tempo;
    }

    public void setTempo(int tempo) {
        this.tempo = tempo;
    }

    public String getIngredientes() {
        return ingredientes;
    }

    public void setIngredientes(String ingredientes) {
        this.ingredientes = ingredientes;
    }

    public String getDificuldade() {
        return dificuldade;
    }

    public void setDificuldade(String dificuldade) {
        this.dificuldade = dificuldade;
    }

    public boolean isFavorito() {
        return favorito;
    }

    public void setFavorito(boolean favorito) {
        this.favorito = favorito;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }
}
