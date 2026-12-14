package com.skitstudio.demo.menureal.dados;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;

import com.skitstudio.demo.menureal.modelo.Subtarefa;
import com.skitstudio.demo.menureal.modelo.Tarefa;
import com.skitstudio.demo.menureal.util.Datas;
import com.skitstudio.demo.menureal.util.TextoUtil;

import java.util.ArrayList;
import java.util.List;

// Acesso as tarefas: CRUD, filtros, ordenacao, busca sem acentos e contadores.
public class TarefaDao {

    public static final int FILTRO_TODAS = 0;
    public static final int FILTRO_HOJE = 1;
    public static final int FILTRO_ATRASADAS = 2;
    public static final int FILTRO_SEMANA = 3;

    public static final int ORDEM_PRAZO = 0;
    public static final int ORDEM_PRIORIDADE = 1;

    private final BancoHorizonte banco;
    private final SubtarefaDao subtarefas;

    public TarefaDao(Context contexto) {
        this.banco = BancoHorizonte.obter(contexto);
        this.subtarefas = new SubtarefaDao(contexto);
    }

    public long inserir(Tarefa t) {
        long agora = Datas.agora();
        if (t.criadoEm == 0) {
            t.criadoEm = agora;
        }
        t.atualizadoEm = agora;
        ContentValues v = valores(t);
        v.put("criado_em", t.criadoEm);
        long id = banco.getWritableDatabase().insert(BancoHorizonte.T_TAREFAS, null, v);
        t.id = id;
        return id;
    }

    public boolean atualizar(Tarefa t) {
        if (t.id <= 0) {
            return false;
        }
        t.atualizadoEm = Datas.agora();
        return banco.getWritableDatabase().update(BancoHorizonte.T_TAREFAS, valores(t),
                "id = ?", new String[]{String.valueOf(t.id)}) > 0;
    }

    public boolean excluir(long id) {
        return banco.getWritableDatabase().delete(BancoHorizonte.T_TAREFAS, "id = ?",
                new String[]{String.valueOf(id)}) > 0;
    }

    public boolean concluir(long id) {
        return definirStatus(id, Tarefa.STATUS_CONCLUIDA);
    }

    public boolean definirStatus(long id, int status) {
        ContentValues v = new ContentValues();
        v.put("status", status);
        v.put("concluida_em", status == Tarefa.STATUS_CONCLUIDA ? Datas.agora() : 0);
        v.put("atualizado_em", Datas.agora());
        return banco.getWritableDatabase().update(BancoHorizonte.T_TAREFAS, v, "id = ?",
                new String[]{String.valueOf(id)}) > 0;
    }

    public boolean definirFavorita(long id, boolean favorita) {
        ContentValues v = new ContentValues();
        v.put("favorita", favorita ? 1 : 0);
        v.put("atualizado_em", Datas.agora());
        return banco.getWritableDatabase().update(BancoHorizonte.T_TAREFAS, v, "id = ?",
                new String[]{String.valueOf(id)}) > 0;
    }

    public boolean moverParaProjeto(long id, long projetoId) {
        ContentValues v = new ContentValues();
        if (projetoId > 0) {
            v.put("projeto_id", projetoId);
        } else {
            v.putNull("projeto_id");
        }
        v.put("atualizado_em", Datas.agora());
        return banco.getWritableDatabase().update(BancoHorizonte.T_TAREFAS, v, "id = ?",
                new String[]{String.valueOf(id)}) > 0;
    }

    public Tarefa buscar(long id) {
        String sql = "SELECT t.*, p.nome AS projeto_nome, p.cor AS projeto_cor, "
                + "(SELECT COUNT(*) FROM " + BancoHorizonte.T_SUBTAREFAS + " s WHERE s.tarefa_id = t.id) AS total_sub, "
                + "(SELECT COUNT(*) FROM " + BancoHorizonte.T_SUBTAREFAS + " s WHERE s.tarefa_id = t.id AND s.concluida = 1) AS sub_feitas "
                + "FROM " + BancoHorizonte.T_TAREFAS + " t LEFT JOIN " + BancoHorizonte.T_PROJETOS
                + " p ON p.id = t.projeto_id WHERE t.id = ?";
        Cursor c = banco.getReadableDatabase().rawQuery(sql, new String[]{String.valueOf(id)});
        try {
            if (c.moveToFirst()) {
                Tarefa t = ler(c);
                ArrayList<Subtarefa> itens = subtarefas.listarPorTarefa(t.id);
                t.subtarefas = itens;
                t.totalSubtarefas = itens.size();
                int feitas = 0;
                for (Subtarefa s : itens) {
                    if (s.concluida) {
                        feitas++;
                    }
                }
                t.subtarefasConcluidas = feitas;
                return t;
            }
            return null;
        } finally {
            c.close();
        }
    }

    public List<Tarefa> listar(int filtro, int ordem, String busca) {
        return consultar(filtro, ordem, busca, null, null);
    }

    public List<Tarefa> listarPorProjeto(long projetoId) {
        return consultar(FILTRO_TODAS, ORDEM_PRIORIDADE, null, " AND t.projeto_id = ?", String.valueOf(projetoId));
    }

    private List<Tarefa> consultar(int filtro, int ordem, String busca, String extra, String extraArg) {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT t.*, p.nome AS projeto_nome, p.cor AS projeto_cor, ");
        sql.append("(SELECT COUNT(*) FROM ").append(BancoHorizonte.T_SUBTAREFAS).append(" s WHERE s.tarefa_id = t.id) AS total_sub, ");
        sql.append("(SELECT COUNT(*) FROM ").append(BancoHorizonte.T_SUBTAREFAS).append(" s WHERE s.tarefa_id = t.id AND s.concluida = 1) AS sub_feitas ");
        sql.append("FROM ").append(BancoHorizonte.T_TAREFAS).append(" t LEFT JOIN ").append(BancoHorizonte.T_PROJETOS).append(" p ON p.id = t.projeto_id WHERE 1 = 1");
        List<String> args = new ArrayList<>();
        long agora = Datas.agora();
        if (filtro == FILTRO_HOJE) {
            sql.append(" AND t.prazo BETWEEN ? AND ? AND t.status <> 2");
            args.add(String.valueOf(Datas.inicioDoDia(agora)));
            args.add(String.valueOf(Datas.fimDoDia(agora)));
        } else if (filtro == FILTRO_ATRASADAS) {
            sql.append(" AND t.prazo > 0 AND t.prazo < ? AND t.status <> 2");
            args.add(String.valueOf(agora));
        } else if (filtro == FILTRO_SEMANA) {
            sql.append(" AND t.prazo BETWEEN ? AND ? AND t.status <> 2");
            args.add(String.valueOf(Datas.inicioDoDia(agora)));
            args.add(String.valueOf(Datas.fimDoDia(Datas.somarDias(agora, 7))));
        }
        if (!TextoUtil.vazio(busca)) {
            sql.append(" AND t.busca LIKE ?");
            args.add("%" + TextoUtil.normalizar(busca) + "%");
        }
        if (extra != null) {
            sql.append(extra);
            if (extraArg != null) {
                args.add(extraArg);
            }
        }
        if (ordem == ORDEM_PRIORIDADE) {
            sql.append(" ORDER BY CASE WHEN t.status = 2 THEN 1 ELSE 0 END ASC, t.prioridade DESC, t.prazo ASC, t.id DESC");
        } else {
            sql.append(" ORDER BY CASE WHEN t.status = 2 THEN 1 ELSE 0 END ASC, ")
                    .append("CASE WHEN t.prazo = 0 THEN 1 ELSE 0 END ASC, t.prazo ASC, t.prioridade DESC, t.id DESC");
        }
        Cursor c = banco.getReadableDatabase().rawQuery(sql.toString(), args.toArray(new String[0]));
        List<Tarefa> lista = new ArrayList<>();
        try {
            while (c.moveToNext()) {
                lista.add(ler(c));
            }
        } finally {
            c.close();
        }
        return lista;
    }

    public int contarAbertas() {
        return contar("status <> 2", null);
    }

    public int contarHoje() {
        long agora = Datas.agora();
        return contar("status <> 2 AND prazo BETWEEN ? AND ?",
                new String[]{String.valueOf(Datas.inicioDoDia(agora)), String.valueOf(Datas.fimDoDia(agora))});
    }

    public int contarAtrasadas() {
        return contar("status <> 2 AND prazo > 0 AND prazo < ?", new String[]{String.valueOf(Datas.agora())});
    }

    public int contarConcluidasEntre(long inicio, long fim) {
        return contar("status = 2 AND concluida_em BETWEEN ? AND ?",
                new String[]{String.valueOf(inicio), String.valueOf(fim)});
    }

    public int contarConcluidasHoje() {
        long agora = Datas.agora();
        return contarConcluidasEntre(Datas.inicioDoDia(agora), Datas.fimDoDia(agora));
    }

    public int contarCriadasEntre(long inicio, long fim) {
        return contar("criado_em BETWEEN ? AND ?",
                new String[]{String.valueOf(inicio), String.valueOf(fim)});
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

    public boolean removerExemplos() {
        return banco.getWritableDatabase().delete(BancoHorizonte.T_TAREFAS, "exemplo = 1", null) > 0;
    }

    private ContentValues valores(Tarefa t) {
        ContentValues v = new ContentValues();
        v.put("titulo", t.titulo);
        v.put("nota", TextoUtil.seguro(t.nota));
        v.put("busca", TextoUtil.normalizar(TextoUtil.seguro(t.titulo) + " " + TextoUtil.seguro(t.nota)));
        v.put("prioridade", t.prioridade);
        v.put("status", t.status);
        v.put("prazo", t.prazo);
        v.put("concluida_em", t.concluidaEm);
        v.put("favorita", t.favorita ? 1 : 0);
        v.put("exemplo", t.exemplo ? 1 : 0);
        v.put("atualizado_em", t.atualizadoEm);
        if (t.projetoId > 0) {
            v.put("projeto_id", t.projetoId);
        } else {
            v.putNull("projeto_id");
        }
        return v;
    }

    public static Tarefa ler(Cursor c) {
        Tarefa t = new Tarefa();
        t.id = c.getLong(c.getColumnIndexOrThrow("id"));
        int idxProjeto = c.getColumnIndexOrThrow("projeto_id");
        t.projetoId = c.isNull(idxProjeto) ? 0 : c.getLong(idxProjeto);
        t.titulo = c.getString(c.getColumnIndexOrThrow("titulo"));
        t.nota = c.getString(c.getColumnIndexOrThrow("nota"));
        t.prioridade = c.getInt(c.getColumnIndexOrThrow("prioridade"));
        t.status = c.getInt(c.getColumnIndexOrThrow("status"));
        t.prazo = c.getLong(c.getColumnIndexOrThrow("prazo"));
        t.concluidaEm = c.getLong(c.getColumnIndexOrThrow("concluida_em"));
        t.favorita = c.getInt(c.getColumnIndexOrThrow("favorita")) == 1;
        t.exemplo = c.getInt(c.getColumnIndexOrThrow("exemplo")) == 1;
        t.criadoEm = c.getLong(c.getColumnIndexOrThrow("criado_em"));
        t.atualizadoEm = c.getLong(c.getColumnIndexOrThrow("atualizado_em"));
        int idxNome = c.getColumnIndex("projeto_nome");
        t.projetoNome = idxNome >= 0 && !c.isNull(idxNome) ? c.getString(idxNome) : "";
        int idxCor = c.getColumnIndex("projeto_cor");
        t.projetoCor = idxCor >= 0 && !c.isNull(idxCor) ? c.getInt(idxCor) : 0;
        int idxTotal = c.getColumnIndex("total_sub");
        t.totalSubtarefas = idxTotal >= 0 ? c.getInt(idxTotal) : 0;
        int idxFeitas = c.getColumnIndex("sub_feitas");
        t.subtarefasConcluidas = idxFeitas >= 0 ? c.getInt(idxFeitas) : 0;
        return t;
    }
}
