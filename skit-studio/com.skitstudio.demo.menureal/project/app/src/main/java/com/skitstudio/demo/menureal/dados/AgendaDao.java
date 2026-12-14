package com.skitstudio.demo.menureal.dados;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.skitstudio.demo.menureal.modelo.EventoAgenda;
import com.skitstudio.demo.menureal.util.Datas;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Acesso aos eventos da agenda: CRUD, intervalo, conflitos e contagem por dia.
public class AgendaDao {

    private final BancoHorizonte banco;

    public AgendaDao(Context contexto) {
        this.banco = BancoHorizonte.obter(contexto);
    }

    public long inserir(EventoAgenda e) {
        long agora = Datas.agora();
        if (e.criadoEm == 0) {
            e.criadoEm = agora;
        }
        e.atualizadoEm = agora;
        ContentValues v = valores(e);
        v.put("criado_em", e.criadoEm);
        long id = banco.getWritableDatabase().insert(BancoHorizonte.T_EVENTOS, null, v);
        e.id = id;
        return id;
    }

    public boolean atualizar(EventoAgenda e) {
        if (e.id <= 0) {
            return false;
        }
        e.atualizadoEm = Datas.agora();
        return banco.getWritableDatabase().update(BancoHorizonte.T_EVENTOS, valores(e), "id = ?",
                new String[]{String.valueOf(e.id)}) > 0;
    }

    public boolean excluir(long id) {
        return banco.getWritableDatabase().delete(BancoHorizonte.T_EVENTOS, "id = ?",
                new String[]{String.valueOf(id)}) > 0;
    }

    public boolean definirFavorito(long id, boolean favorito) {
        ContentValues v = new ContentValues();
        v.put("favorito", favorito ? 1 : 0);
        v.put("atualizado_em", Datas.agora());
        return banco.getWritableDatabase().update(BancoHorizonte.T_EVENTOS, v, "id = ?",
                new String[]{String.valueOf(id)}) > 0;
    }

    public EventoAgenda buscar(long id) {
        Cursor c = banco.getReadableDatabase().query(BancoHorizonte.T_EVENTOS, null, "id = ?",
                new String[]{String.valueOf(id)}, null, null, null);
        try {
            return c.moveToFirst() ? ler(c) : null;
        } finally {
            c.close();
        }
    }

    public List<EventoAgenda> listarEntre(long inicio, long fim) {
        String sql = "SELECT e.*, p.nome AS projeto_nome, p.cor AS projeto_cor FROM "
                + BancoHorizonte.T_EVENTOS + " e LEFT JOIN " + BancoHorizonte.T_PROJETOS
                + " p ON p.id = e.projeto_id WHERE e.inicio >= ? AND e.inicio <= ? ORDER BY e.inicio ASC";
        Cursor c = banco.getReadableDatabase().rawQuery(sql,
                new String[]{String.valueOf(inicio), String.valueOf(fim)});
        List<EventoAgenda> lista = new ArrayList<>();
        try {
            while (c.moveToNext()) {
                lista.add(ler(c));
            }
        } finally {
            c.close();
        }
        return lista;
    }

    public List<EventoAgenda> listarDoDia(long dia) {
        return listarEntre(Datas.inicioDoDia(dia), Datas.fimDoDia(dia));
    }

    public List<EventoAgenda> proximos(long de, int limite) {
        String sql = "SELECT e.*, p.nome AS projeto_nome, p.cor AS projeto_cor FROM "
                + BancoHorizonte.T_EVENTOS + " e LEFT JOIN " + BancoHorizonte.T_PROJETOS
                + " p ON p.id = e.projeto_id WHERE e.fim >= ? ORDER BY e.inicio ASC LIMIT ?";
        Cursor c = banco.getReadableDatabase().rawQuery(sql,
                new String[]{String.valueOf(de), String.valueOf(Math.max(1, limite))});
        List<EventoAgenda> lista = new ArrayList<>();
        try {
            while (c.moveToNext()) {
                lista.add(ler(c));
            }
        } finally {
            c.close();
        }
        return lista;
    }

    public Map<String, Integer> contarPorDia(long inicio, long fim) {
        Map<String, Integer> mapa = new LinkedHashMap<>();
        Cursor c = banco.getReadableDatabase().rawQuery("SELECT dia, COUNT(*) FROM " + BancoHorizonte.T_EVENTOS
                        + " WHERE inicio >= ? AND inicio <= ? GROUP BY dia",
                new String[]{String.valueOf(inicio), String.valueOf(fim)});
        try {
            while (c.moveToNext()) {
                mapa.put(c.getString(0), c.getInt(1));
            }
        } finally {
            c.close();
        }
        return mapa;
    }

    public boolean existeConflito(long inicio, long fim, long ignorarId) {
        Cursor c = banco.getReadableDatabase().rawQuery("SELECT COUNT(*) FROM " + BancoHorizonte.T_EVENTOS
                        + " WHERE inicio < ? AND fim > ? AND id <> ?",
                new String[]{String.valueOf(fim), String.valueOf(inicio), String.valueOf(ignorarId)});
        try {
            return c.moveToFirst() && c.getInt(0) > 0;
        } finally {
            c.close();
        }
    }

    public int contarEntre(long inicio, long fim) {
        Cursor c = banco.getReadableDatabase().rawQuery("SELECT COUNT(*) FROM " + BancoHorizonte.T_EVENTOS
                        + " WHERE inicio >= ? AND inicio <= ?",
                new String[]{String.valueOf(inicio), String.valueOf(fim)});
        try {
            return c.moveToFirst() ? c.getInt(0) : 0;
        } finally {
            c.close();
        }
    }

    public boolean removerExemplos() {
        SQLiteDatabase db = banco.getWritableDatabase();
        return db.delete(BancoHorizonte.T_EVENTOS, "exemplo = 1", null) > 0;
    }

    private ContentValues valores(EventoAgenda e) {
        ContentValues v = new ContentValues();
        v.put("titulo", e.titulo);
        v.put("local", e.local);
        v.put("descricao", e.descricao);
        v.put("inicio", e.inicio);
        v.put("fim", e.fim);
        v.put("dia", Datas.chaveDia(e.inicio));
        v.put("favorito", e.favorito ? 1 : 0);
        v.put("exemplo", e.exemplo ? 1 : 0);
        v.put("atualizado_em", e.atualizadoEm);
        if (e.projetoId > 0) {
            v.put("projeto_id", e.projetoId);
        } else {
            v.putNull("projeto_id");
        }
        return v;
    }

    public static EventoAgenda ler(Cursor c) {
        EventoAgenda e = new EventoAgenda();
        e.id = c.getLong(c.getColumnIndexOrThrow("id"));
        e.titulo = c.getString(c.getColumnIndexOrThrow("titulo"));
        e.local = c.getString(c.getColumnIndexOrThrow("local"));
        e.descricao = c.getString(c.getColumnIndexOrThrow("descricao"));
        e.inicio = c.getLong(c.getColumnIndexOrThrow("inicio"));
        e.fim = c.getLong(c.getColumnIndexOrThrow("fim"));
        int idxProjeto = c.getColumnIndexOrThrow("projeto_id");
        e.projetoId = c.isNull(idxProjeto) ? 0 : c.getLong(idxProjeto);
        e.favorito = c.getInt(c.getColumnIndexOrThrow("favorito")) == 1;
        e.exemplo = c.getInt(c.getColumnIndexOrThrow("exemplo")) == 1;
        e.criadoEm = c.getLong(c.getColumnIndexOrThrow("criado_em"));
        e.atualizadoEm = c.getLong(c.getColumnIndexOrThrow("atualizado_em"));
        int idxNome = c.getColumnIndex("projeto_nome");
        e.projetoNome = idxNome >= 0 && !c.isNull(idxNome) ? c.getString(idxNome) : "";
        int idxCor = c.getColumnIndex("projeto_cor");
        e.projetoCor = idxCor >= 0 && !c.isNull(idxCor) ? c.getInt(idxCor) : 0;
        return e;
    }
}
