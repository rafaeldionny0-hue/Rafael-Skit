package com.skitstudio.demo.menureal.dados;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.skitstudio.demo.menureal.modelo.Projeto;
import com.skitstudio.demo.menureal.util.Datas;

import java.util.ArrayList;
import java.util.List;

// Acesso a tabela de projetos com ContentValues, transacoes e consultas parametrizadas.
public class ProjetoDao {

    private final BancoHorizonte banco;

    public ProjetoDao(Context contexto) {
        this.banco = BancoHorizonte.obter(contexto);
    }

    public long inserir(Projeto p) {
        long agora = Datas.agora();
        if (p.criadoEm == 0) {
            p.criadoEm = agora;
        }
        p.atualizadoEm = agora;
        ContentValues v = valores(p);
        v.put("criado_em", p.criadoEm);
        long id = banco.getWritableDatabase().insert(BancoHorizonte.T_PROJETOS, null, v);
        p.id = id;
        return id;
    }

    public boolean atualizar(Projeto p) {
        if (p.id <= 0) {
            return false;
        }
        p.atualizadoEm = Datas.agora();
        int linhas = banco.getWritableDatabase().update(BancoHorizonte.T_PROJETOS, valores(p),
                "id = ?", new String[]{String.valueOf(p.id)});
        return linhas > 0;
    }

    public boolean excluir(long id, boolean manterTarefas, boolean manterNotas) {
        SQLiteDatabase db = banco.getWritableDatabase();
        db.beginTransaction();
        try {
            if (manterTarefas) {
                ContentValues v = new ContentValues();
                v.putNull("projeto_id");
                db.update(BancoHorizonte.T_TAREFAS, v, "projeto_id = ?", new String[]{String.valueOf(id)});
            } else {
                db.delete(BancoHorizonte.T_TAREFAS, "projeto_id = ?", new String[]{String.valueOf(id)});
            }
            if (manterNotas) {
                ContentValues v = new ContentValues();
                v.putNull("projeto_id");
                db.update(BancoHorizonte.T_NOTAS, v, "projeto_id = ?", new String[]{String.valueOf(id)});
            } else {
                db.delete(BancoHorizonte.T_NOTAS, "projeto_id = ?", new String[]{String.valueOf(id)});
            }
            ContentValues evento = new ContentValues();
            evento.putNull("projeto_id");
            db.update(BancoHorizonte.T_EVENTOS, evento, "projeto_id = ?", new String[]{String.valueOf(id)});
            db.delete(BancoHorizonte.T_PROJETOS, "id = ?", new String[]{String.valueOf(id)});
            db.setTransactionSuccessful();
            return true;
        } catch (Exception e) {
            return false;
        } finally {
            db.endTransaction();
        }
    }

    public Projeto buscar(long id) {
        Cursor c = banco.getReadableDatabase().query(BancoHorizonte.T_PROJETOS, null, "id = ?",
                new String[]{String.valueOf(id)}, null, null, null);
        try {
            if (c.moveToFirst()) {
                Projeto p = ler(c);
                preencherContadores(p);
                return p;
            }
            return null;
        } finally {
            c.close();
        }
    }

    public List<Projeto> listar(boolean incluirArquivados) {
        String selecao = incluirArquivados ? null : "arquivado = 0";
        Cursor c = banco.getReadableDatabase().query(BancoHorizonte.T_PROJETOS, null, selecao, null,
                null, null, "arquivado ASC, nome COLLATE NOCASE ASC");
        List<Projeto> lista = new ArrayList<>();
        try {
            while (c.moveToNext()) {
                Projeto p = ler(c);
                preencherContadores(p);
                lista.add(p);
            }
        } finally {
            c.close();
        }
        return lista;
    }

    public boolean definirArquivado(long id, boolean arquivado) {
        ContentValues v = new ContentValues();
        v.put("arquivado", arquivado ? 1 : 0);
        v.put("atualizado_em", Datas.agora());
        return banco.getWritableDatabase().update(BancoHorizonte.T_PROJETOS, v, "id = ?",
                new String[]{String.valueOf(id)}) > 0;
    }

    public boolean removerExemplos() {
        return banco.getWritableDatabase().delete(BancoHorizonte.T_PROJETOS, "exemplo = 1", null) > 0;
    }

    public boolean definirFavorito(long id, boolean favorito) {
        ContentValues v = new ContentValues();
        v.put("favorito", favorito ? 1 : 0);
        v.put("atualizado_em", Datas.agora());
        return banco.getWritableDatabase().update(BancoHorizonte.T_PROJETOS, v, "id = ?",
                new String[]{String.valueOf(id)}) > 0;
    }

    public int contarTarefas(long projetoId) {
        return contar("projeto_id = ?", new String[]{String.valueOf(projetoId)});
    }

    public int contarTarefasConcluidas(long projetoId) {
        return contar("projeto_id = ? AND status = 2", new String[]{String.valueOf(projetoId)});
    }

    private int contar(String selecao, String[] args) {
        Cursor c = banco.getReadableDatabase().rawQuery("SELECT COUNT(*) FROM " + BancoHorizonte.T_TAREFAS
                + " WHERE " + selecao, args);
        try {
            return c.moveToFirst() ? c.getInt(0) : 0;
        } finally {
            c.close();
        }
    }

    private void preencherContadores(Projeto p) {
        p.totalTarefas = contarTarefas(p.id);
        p.tarefasConcluidas = contarTarefasConcluidas(p.id);
    }

    private ContentValues valores(Projeto p) {
        ContentValues v = new ContentValues();
        v.put("nome", p.nome);
        v.put("descricao", p.descricao);
        v.put("icone", p.icone);
        v.put("cor", p.cor);
        v.put("prazo", p.prazo);
        v.put("arquivado", p.arquivado ? 1 : 0);
        v.put("favorito", p.favorito ? 1 : 0);
        v.put("exemplo", p.exemplo ? 1 : 0);
        v.put("atualizado_em", p.atualizadoEm);
        return v;
    }

    public static Projeto ler(Cursor c) {
        Projeto p = new Projeto();
        p.id = c.getLong(c.getColumnIndexOrThrow("id"));
        p.nome = c.getString(c.getColumnIndexOrThrow("nome"));
        p.descricao = c.getString(c.getColumnIndexOrThrow("descricao"));
        p.icone = c.getString(c.getColumnIndexOrThrow("icone"));
        p.cor = c.getInt(c.getColumnIndexOrThrow("cor"));
        p.prazo = c.getLong(c.getColumnIndexOrThrow("prazo"));
        p.arquivado = c.getInt(c.getColumnIndexOrThrow("arquivado")) == 1;
        p.favorito = c.getInt(c.getColumnIndexOrThrow("favorito")) == 1;
        p.exemplo = c.getInt(c.getColumnIndexOrThrow("exemplo")) == 1;
        p.criadoEm = c.getLong(c.getColumnIndexOrThrow("criado_em"));
        p.atualizadoEm = c.getLong(c.getColumnIndexOrThrow("atualizado_em"));
        return p;
    }
}
