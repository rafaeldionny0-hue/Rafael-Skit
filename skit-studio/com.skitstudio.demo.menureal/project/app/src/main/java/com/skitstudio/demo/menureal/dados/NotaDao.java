package com.skitstudio.demo.menureal.dados;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;

import com.skitstudio.demo.menureal.modelo.Nota;
import com.skitstudio.demo.menureal.util.Datas;
import com.skitstudio.demo.menureal.util.TextoUtil;

import java.util.ArrayList;
import java.util.List;

// Acesso as notas: CRUD, busca em titulo e corpo, fixacao e favoritos.
public class NotaDao {

    private final BancoHorizonte banco;

    public NotaDao(Context contexto) {
        this.banco = BancoHorizonte.obter(contexto);
    }

    public long inserir(Nota n) {
        long agora = Datas.agora();
        if (n.criadoEm == 0) {
            n.criadoEm = agora;
        }
        n.atualizadoEm = agora;
        ContentValues v = valores(n);
        v.put("criado_em", n.criadoEm);
        long id = banco.getWritableDatabase().insert(BancoHorizonte.T_NOTAS, null, v);
        n.id = id;
        return id;
    }

    public boolean atualizar(Nota n) {
        if (n.id <= 0) {
            return false;
        }
        n.atualizadoEm = Datas.agora();
        return banco.getWritableDatabase().update(BancoHorizonte.T_NOTAS, valores(n), "id = ?",
                new String[]{String.valueOf(n.id)}) > 0;
    }

    public boolean excluir(long id) {
        return banco.getWritableDatabase().delete(BancoHorizonte.T_NOTAS, "id = ?",
                new String[]{String.valueOf(id)}) > 0;
    }

    public boolean definirFavorita(long id, boolean favorita) {
        ContentValues v = new ContentValues();
        v.put("favorita", favorita ? 1 : 0);
        v.put("atualizado_em", Datas.agora());
        return banco.getWritableDatabase().update(BancoHorizonte.T_NOTAS, v, "id = ?",
                new String[]{String.valueOf(id)}) > 0;
    }

    public boolean definirFixada(long id, boolean fixada) {
        ContentValues v = new ContentValues();
        v.put("fixada", fixada ? 1 : 0);
        v.put("atualizado_em", Datas.agora());
        return banco.getWritableDatabase().update(BancoHorizonte.T_NOTAS, v, "id = ?",
                new String[]{String.valueOf(id)}) > 0;
    }

    public Nota buscar(long id) {
        Cursor c = banco.getReadableDatabase().query(BancoHorizonte.T_NOTAS, null, "id = ?",
                new String[]{String.valueOf(id)}, null, null, null);
        try {
            return c.moveToFirst() ? ler(c) : null;
        } finally {
            c.close();
        }
    }

    public List<Nota> listar(String busca, boolean somenteFavoritas) {
        StringBuilder sql = new StringBuilder("SELECT n.*, p.nome AS projeto_nome FROM ")
                .append(BancoHorizonte.T_NOTAS).append(" n LEFT JOIN ")
                .append(BancoHorizonte.T_PROJETOS).append(" p ON p.id = n.projeto_id WHERE 1 = 1");
        List<String> args = new ArrayList<>();
        if (somenteFavoritas) {
            sql.append(" AND n.favorita = 1");
        }
        if (!TextoUtil.vazio(busca)) {
            sql.append(" AND n.busca LIKE ?");
            args.add("%" + TextoUtil.normalizar(busca) + "%");
        }
        sql.append(" ORDER BY n.fixada DESC, n.atualizado_em DESC");
        Cursor c = banco.getReadableDatabase().rawQuery(sql.toString(), args.toArray(new String[0]));
        List<Nota> lista = new ArrayList<>();
        try {
            while (c.moveToNext()) {
                lista.add(ler(c));
            }
        } finally {
            c.close();
        }
        return lista;
    }

    public List<Nota> listarPorProjeto(long projetoId) {
        Cursor c = banco.getReadableDatabase().query(BancoHorizonte.T_NOTAS, null, "projeto_id = ?",
                new String[]{String.valueOf(projetoId)}, null, null, "atualizado_em DESC");
        List<Nota> lista = new ArrayList<>();
        try {
            while (c.moveToNext()) {
                lista.add(ler(c));
            }
        } finally {
            c.close();
        }
        return lista;
    }

    public boolean removerExemplos() {
        return banco.getWritableDatabase().delete(BancoHorizonte.T_NOTAS, "exemplo = 1", null) > 0;
    }

    private ContentValues valores(Nota n) {
        ContentValues v = new ContentValues();
        v.put("titulo", TextoUtil.seguro(n.titulo));
        v.put("corpo", TextoUtil.seguro(n.corpo));
        v.put("busca", TextoUtil.normalizar(TextoUtil.seguro(n.titulo) + " " + TextoUtil.seguro(n.corpo)));
        v.put("cor", n.cor);
        v.put("fixada", n.fixada ? 1 : 0);
        v.put("favorita", n.favorita ? 1 : 0);
        v.put("exemplo", n.exemplo ? 1 : 0);
        v.put("atualizado_em", n.atualizadoEm);
        if (n.projetoId > 0) {
            v.put("projeto_id", n.projetoId);
        } else {
            v.putNull("projeto_id");
        }
        return v;
    }

    public static Nota ler(Cursor c) {
        Nota n = new Nota();
        n.id = c.getLong(c.getColumnIndexOrThrow("id"));
        n.titulo = c.getString(c.getColumnIndexOrThrow("titulo"));
        n.corpo = c.getString(c.getColumnIndexOrThrow("corpo"));
        n.cor = c.getInt(c.getColumnIndexOrThrow("cor"));
        n.fixada = c.getInt(c.getColumnIndexOrThrow("fixada")) == 1;
        n.favorita = c.getInt(c.getColumnIndexOrThrow("favorita")) == 1;
        int idxProjeto = c.getColumnIndexOrThrow("projeto_id");
        n.projetoId = c.isNull(idxProjeto) ? 0 : c.getLong(idxProjeto);
        n.exemplo = c.getInt(c.getColumnIndexOrThrow("exemplo")) == 1;
        n.criadoEm = c.getLong(c.getColumnIndexOrThrow("criado_em"));
        n.atualizadoEm = c.getLong(c.getColumnIndexOrThrow("atualizado_em"));
        int idxNome = c.getColumnIndex("projeto_nome");
        n.projetoNome = idxNome >= 0 && !c.isNull(idxNome) ? c.getString(idxNome) : "";
        return n;
    }
}
