package com.skitstudio.demo.menureal.modelo;

import java.util.ArrayList;

// Tarefa com prioridade, status, prazo e subtarefas.
public class Tarefa {

    public static final int PRIORIDADE_BAIXA = 0;
    public static final int PRIORIDADE_MEDIA = 1;
    public static final int PRIORIDADE_ALTA = 2;

    public static final int STATUS_ABERTA = 0;
    public static final int STATUS_FAZENDO = 1;
    public static final int STATUS_CONCLUIDA = 2;

    public long id;
    public long projetoId;
    public String titulo = "";
    public String nota = "";
    public int prioridade = PRIORIDADE_MEDIA;
    public int status = STATUS_ABERTA;
    public long prazo;
    public long concluidaEm;
    public boolean favorita;
    public boolean exemplo;
    public long criadoEm;
    public long atualizadoEm;

    // Preenchidos por consulta.
    public String projetoNome = "";
    public int projetoCor;
    public int totalSubtarefas;
    public int subtarefasConcluidas;
    public ArrayList<Subtarefa> subtarefas = new ArrayList<>();

    public boolean concluida() {
        return status == STATUS_CONCLUIDA;
    }

    public boolean atrasada(long agora) {
        return prazo > 0 && prazo < agora && status != STATUS_CONCLUIDA;
    }

    public int progressoSubtarefas() {
        if (totalSubtarefas <= 0) {
            return 0;
        }
        return Math.round(100f * subtarefasConcluidas / totalSubtarefas);
    }
}
