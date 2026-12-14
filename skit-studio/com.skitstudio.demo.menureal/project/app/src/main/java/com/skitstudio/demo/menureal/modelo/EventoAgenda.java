package com.skitstudio.demo.menureal.modelo;

// Compromisso da agenda com intervalo de inicio e fim.
public class EventoAgenda {

    public long id;
    public String titulo = "";
    public String local = "";
    public String descricao = "";
    public long inicio;
    public long fim;
    public long projetoId;
    public boolean favorito;
    public boolean exemplo;
    public long criadoEm;
    public long atualizadoEm;

    // Preenchidos por consulta.
    public String projetoNome = "";
    public int projetoCor;

    public long duracaoMinutos() {
        if (fim <= inicio) {
            return 0;
        }
        return (fim - inicio) / 60000L;
    }
}
