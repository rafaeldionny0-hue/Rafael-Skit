package com.skitstudio.demo.menureal.dados;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;

import com.skitstudio.demo.menureal.modelo.Subtarefa;

import java.util.ArrayList;

// Acesso as subtarefas (checklist) de uma tarefa.
public class SubtarefaDao {

    private final BancoHorizonte banco;

    public SubtarefaDao(Context contexto) {
        this.banco = BancoHorizonte.obter(contexto);
    }

    public long inserir(Subtarefa s) {
        ContentValues v = new ContentValues();
        v.put("tarefa_id", s.tarefaId);
        v.put("titulo", s.titulo);
        v.put("concluida", s.concluida ? 1 : 0);
        v.put("ordem", s.ordem);
        long id = banco.getWritableDatabase().insert(BancoHorizonte.T_SUBTAREFAS, null, v);
        s.id = id;
        return id;
    }

    public boolean atualizar(Subtarefa s) {
        ContentValues v = new ContentValues();
        v.put("titulo", s.titulo);
        v.put("concluida", s.concluida ? 1 : 0);
        v.put("ordem", s.ordem);
        return banco.getWritableDatabase().update(BancoHorizonte.T_SUBTAREFAS, v, "id = ?",
                new String[]{String.valueOf(s.id)}) > 0;
    }

    public boolean definirConcluida(long id, boolean concluida) {
        ContentValues v = new ContentValues();
        v.put("concluida", concluida ? 1 : 0);
        return banco.getWritableDatabase().update(BancoHorizonte.T_SUBTAREFAS, v, "id = ?",
                new String[]{String.valueOf(id)}) > 0;
    }

    public boolean excluir(long id) {
        return banco.getWritableDatabase().delete(BancoHorizonte.T_SUBTAREFAS, "id = ?",
                new String[]{String.valueOf(id)}) > 0;
    }

    public int excluirPorTarefa(long tarefaId) {
        return banco.getWritableDatabase().delete(BancoHorizonte.T_SUBTAREFAS, "tarefa_id = ?",
                new String[]{String.valueOf(tarefaId)});
    }

    public ArrayList<Subtarefa> listarPorTarefa(long tarefaId) {
        Cursor c = banco.getReadableDatabase().query(BancoHorizonte.T_SUBTAREFAS, null, "tarefa_id = ?",
                new String[]{String.valueOf(tarefaId)}, null, null, "ordem ASC, id ASC");
        ArrayList<Subtarefa> lista = new ArrayList<>();
        try {
            while (c.moveToNext()) {
                lista.add(ler(c));
            }
        } finally {
            c.close();
        }
        return lista;
    }

    public static Subtarefa ler(Cursor c) {
        Subtarefa s = new Subtarefa();
        s.id = c.getLong(c.getColumnIndexOrThrow("id"));
        s.tarefaId = c.getLong(c.getColumnIndexOrThrow("tarefa_id"));
        s.titulo = c.getString(c.getColumnIndexOrThrow("titulo"));
        s.concluida = c.getInt(c.getColumnIndexOrThrow("concluida")) == 1;
        s.ordem = c.getInt(c.getColumnIndexOrThrow("ordem"));
        return s;
    }
}
