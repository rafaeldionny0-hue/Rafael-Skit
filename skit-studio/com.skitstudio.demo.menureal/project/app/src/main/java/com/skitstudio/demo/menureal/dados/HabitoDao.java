package com.skitstudio.demo.menureal.dados;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.skitstudio.demo.menureal.modelo.Habito;
import com.skitstudio.demo.menureal.util.Datas;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

// Acesso aos habitos e as marcacoes diarias (sem duplicar por dia).
public class HabitoDao {

    private final BancoHorizonte banco;

    public HabitoDao(Context contexto) {
        this.banco = BancoHorizonte.obter(contexto);
    }

    public long inserir(Habito h) {
        long agora = Datas.agora();
        if (h.criadoEm == 0) {
            h.criadoEm = agora;
        }
        h.atualizadoEm = agora;
        ContentValues v = valores(h);
        v.put("criado_em", h.criadoEm);
        long id = banco.getWritableDatabase().insert(BancoHorizonte.T_HABITOS, null, v);
        h.id = id;
        return id;
    }

    public boolean atualizar(Habito h) {
        if (h.id <= 0) {
            return false;
        }
        h.atualizadoEm = Datas.agora();
        return banco.getWritableDatabase().update(BancoHorizonte.T_HABITOS, valores(h), "id = ?",
                new String[]{String.valueOf(h.id)}) > 0;
    }

    public boolean excluir(long id) {
        return banco.getWritableDatabase().delete(BancoHorizonte.T_HABITOS, "id = ?",
                new String[]{String.valueOf(id)}) > 0;
    }

    public boolean definirFavorito(long id, boolean favorito) {
        ContentValues v = new ContentValues();
        v.put("favorito", favorito ? 1 : 0);
        v.put("atualizado_em", Datas.agora());
        return banco.getWritableDatabase().update(BancoHorizonte.T_HABITOS, v, "id = ?",
                new String[]{String.valueOf(id)}) > 0;
    }

    public Habito buscar(long id) {
        Cursor c = banco.getReadableDatabase().query(BancoHorizonte.T_HABITOS, null, "id = ?",
                new String[]{String.valueOf(id)}, null, null, null);
        try {
            return c.moveToFirst() ? ler(c) : null;
        } finally {
            c.close();
        }
    }

    public List<Habito> listar() {
        Cursor c = banco.getReadableDatabase().query(BancoHorizonte.T_HABITOS, null, null, null,
                null, null, "favorito DESC, nome COLLATE NOCASE ASC");
        List<Habito> lista = new ArrayList<>();
        try {
            while (c.moveToNext()) {
                lista.add(ler(c));
            }
        } finally {
            c.close();
        }
        return lista;
    }

    public boolean marcar(long habitoId, long momento) {
        ContentValues v = new ContentValues();
        v.put("habito_id", habitoId);
        v.put("dia", Datas.chaveDia(momento));
        long id = banco.getWritableDatabase().insertWithOnConflict(BancoHorizonte.T_MARCACOES, null, v,
                SQLiteDatabase.CONFLICT_IGNORE);
        return id > 0;
    }

    public boolean desmarcar(long habitoId, long momento) {
        return banco.getWritableDatabase().delete(BancoHorizonte.T_MARCACOES,
                "habito_id = ? AND dia = ?",
                new String[]{String.valueOf(habitoId), Datas.chaveDia(momento)}) > 0;
    }

    public boolean estaMarcado(long habitoId, long momento) {
        Cursor c = banco.getReadableDatabase().rawQuery("SELECT COUNT(*) FROM " + BancoHorizonte.T_MARCACOES
                        + " WHERE habito_id = ? AND dia = ?",
                new String[]{String.valueOf(habitoId), Datas.chaveDia(momento)});
        try {
            return c.moveToFirst() && c.getInt(0) > 0;
        } finally {
            c.close();
        }
    }

    public boolean alternar(long habitoId, long momento) {
        if (estaMarcado(habitoId, momento)) {
            desmarcar(habitoId, momento);
            return false;
        }
        marcar(habitoId, momento);
        return true;
    }

    public TreeSet<String> diasMarcados(long habitoId) {
        TreeSet<String> dias = new TreeSet<>();
        Cursor c = banco.getReadableDatabase().query(BancoHorizonte.T_MARCACOES, new String[]{"dia"},
                "habito_id = ?", new String[]{String.valueOf(habitoId)}, null, null, "dia ASC");
        try {
            while (c.moveToNext()) {
                dias.add(c.getString(0));
            }
        } finally {
            c.close();
        }
        return dias;
    }

    public int contarMarcacoes(long habitoId) {
        Cursor c = banco.getReadableDatabase().rawQuery("SELECT COUNT(*) FROM " + BancoHorizonte.T_MARCACOES
                + " WHERE habito_id = ?", new String[]{String.valueOf(habitoId)});
        try {
            return c.moveToFirst() ? c.getInt(0) : 0;
        } finally {
            c.close();
        }
    }

    public boolean removerExemplos() {
        return banco.getWritableDatabase().delete(BancoHorizonte.T_HABITOS, "exemplo = 1", null) > 0;
    }

    private ContentValues valores(Habito h) {
        ContentValues v = new ContentValues();
        v.put("nome", h.nome);
        v.put("dias_semana", h.diasSemana);
        v.put("meta_frequencia", Math.max(1, h.metaFrequencia));
        v.put("cor", h.cor);
        v.put("favorito", h.favorito ? 1 : 0);
        v.put("exemplo", h.exemplo ? 1 : 0);
        v.put("atualizado_em", h.atualizadoEm);
        return v;
    }

    public static Habito ler(Cursor c) {
        Habito h = new Habito();
        h.id = c.getLong(c.getColumnIndexOrThrow("id"));
        h.nome = c.getString(c.getColumnIndexOrThrow("nome"));
        h.diasSemana = c.getInt(c.getColumnIndexOrThrow("dias_semana"));
        h.metaFrequencia = c.getInt(c.getColumnIndexOrThrow("meta_frequencia"));
        h.cor = c.getInt(c.getColumnIndexOrThrow("cor"));
        h.favorito = c.getInt(c.getColumnIndexOrThrow("favorito")) == 1;
        h.exemplo = c.getInt(c.getColumnIndexOrThrow("exemplo")) == 1;
        h.criadoEm = c.getLong(c.getColumnIndexOrThrow("criado_em"));
        h.atualizadoEm = c.getLong(c.getColumnIndexOrThrow("atualizado_em"));
        return h;
    }
}
