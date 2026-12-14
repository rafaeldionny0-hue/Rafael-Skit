package com.skitstudio.demo.menureal.modelo;

// Projeto que agrupa tarefas e notas.
public class Projeto {

    public long id;
    public String nome = "";
    public String descricao = "";
    public String icone = "";
    public int cor;
    public long prazo;
    public boolean arquivado;
    public boolean favorito;
    public boolean exemplo;
    public long criadoEm;
    public long atualizadoEm;

    // Preenchidos por consulta (nao persistem na tabela).
    public int totalTarefas;
    public int tarefasConcluidas;
}
