package com.skitstudio.demo.menureal.dados;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.skitstudio.demo.menureal.modelo.Etiqueta;
import com.skitstudio.demo.menureal.util.TextoUtil;

import java.util.ArrayList;
import java.util.List;

// Acesso as etiquetas coloridas e ao vinculo com tarefas.
public class EtiquetaDao {

    private final BancoHorizonte banco;

    public EtiquetaDao(Context contexto) {
        this.banco = BancoHorizonte.obter(contexto);
    }

    public long inserir(String nome, int cor) {
        ContentValues v = new ContentValues();
        v.put("nome", TextoUtil.seguro(nome).trim());
        v.put("cor", cor);
        long id = banco.getWritableDatabase().insertWithOnConflict(BancoHorizonte.T_ETIQUETAS, null, v,
                SQLiteDatabase.CONFLICT_IGNORE);
        if (id <= 0) {
            Etiqueta existente = buscarPorNome(nome);
            return existente == null ? 0 : existente.id;
        }
        return id;
    }

    public List<Etiqueta> listar() {
        Cursor c = banco.getReadableDatabase().query(BancoHorizonte.T_ETIQUETAS, null, null, null,
                null, null, "nome COLLATE NOCASE ASC");
        List<Etiqueta> lista = new ArrayList<>();
        try {
            while (c.moveToNext()) {
                lista.add(ler(c));
            }
        } finally {
            c.close();
        }
        return lista;
    }

    public Etiqueta buscarPorNome(String nome) {
        Cursor c = banco.getReadableDatabase().query(BancoHorizonte.T_ETIQUETAS, null,
                "nome = ? COLLATE NOCASE", new String[]{TextoUtil.seguro(nome).trim()}, null, null, null);
        try {
            return c.moveToFirst() ? ler(c) : null;
        } finally {
            c.close();
        }
    }

    public boolean excluir(long id) {
        return banco.getWritableDatabase().delete(BancoHorizonte.T_ETIQUETAS, "id = ?",
                new String[]{String.valueOf(id)}) > 0;
    }

    public boolean vincular(long tarefaId, long etiquetaId) {
        ContentValues v = new ContentValues();
        v.put("tarefa_id", tarefaId);
        v.put("etiqueta_id", etiquetaId);
        long id = banco.getWritableDatabase().insertWithOnConflict(BancoHorizonte.T_TAREFA_ETIQUETAS, null, v,
                SQLiteDatabase.CONFLICT_IGNORE);
        return id > 0;
    }

    public boolean desvincular(long tarefaId, long etiquetaId) {
        return banco.getWritableDatabase().delete(BancoHorizonte.T_TAREFA_ETIQUETAS,
                "tarefa_id = ? AND etiqueta_id = ?",
                new String[]{String.valueOf(tarefaId), String.valueOf(etiquetaId)}) > 0;
    }

    public List<Etiqueta> listarDaTarefa(long tarefaId) {
        String sql = "SELECT e.* FROM " + BancoHorizonte.T_ETIQUETAS + " e INNER JOIN "
                + BancoHorizonte.T_TAREFA_ETIQUETAS + " te ON te.etiqueta_id = e.id WHERE te.tarefa_id = ?"
                + " ORDER BY e.nome COLLATE NOCASE ASC";
        Cursor c = banco.getReadableDatabase().rawQuery(sql, new String[]{String.valueOf(tarefaId)});
        List<Etiqueta> lista = new ArrayList<>();
        try {
            while (c.moveToNext()) {
                lista.add(ler(c));
            }
        } finally {
            c.close();
        }
        return lista;
    }

    public static Etiqueta ler(Cursor c) {
        Etiqueta e = new Etiqueta();
        e.id = c.getLong(c.getColumnIndexOrThrow("id"));
        e.nome = c.getString(c.getColumnIndexOrThrow("nome"));
        e.cor = c.getInt(c.getColumnIndexOrThrow("cor"));
        return e;
    }
}
