package com.skitstudio.demo.menureal.modelo;

// Nota livre com titulo, corpo, cor, fixacao e favorito.
public class Nota {

    public long id;
    public String titulo = "";
    public String corpo = "";
    public int cor;
    public boolean fixada;
    public boolean favorita;
    public long projetoId;
    public boolean exemplo;
    public long criadoEm;
    public long atualizadoEm;

    // Preenchidos por consulta.
    public String projetoNome = "";
}
