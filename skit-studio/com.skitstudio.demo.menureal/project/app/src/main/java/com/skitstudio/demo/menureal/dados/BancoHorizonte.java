package com.skitstudio.demo.menureal.dados;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

// Banco SQLite local do Horizonte: cria o esquema, indices e migracoes sem perder dados.
public class BancoHorizonte extends SQLiteOpenHelper {

    public static final String NOME = "horizonte.db";
    public static final int VERSAO = 1;

    public static final String T_PROJETOS = "projetos";
    public static final String T_TAREFAS = "tarefas";
    public static final String T_SUBTAREFAS = "subtarefas";
    public static final String T_EVENTOS = "eventos";
    public static final String T_HABITOS = "habitos";
    public static final String T_MARCACOES = "marcacoes";
    public static final String T_ETIQUETAS = "etiquetas";
    public static final String T_TAREFA_ETIQUETAS = "tarefa_etiquetas";
    public static final String T_NOTAS = "notas";

    private static BancoHorizonte instancia;

    public static synchronized BancoHorizonte obter(Context contexto) {
        if (instancia == null) {
            instancia = new BancoHorizonte(contexto.getApplicationContext());
        }
        return instancia;
    }

    private BancoHorizonte(Context contexto) {
        super(contexto, NOME, null, VERSAO);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onOpen(SQLiteDatabase db) {
        super.onOpen(db);
        if (!db.isReadOnly()) {
            db.execSQL("PRAGMA foreign_keys = ON");
        }
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.beginTransaction();
        try {
            db.execSQL("CREATE TABLE " + T_PROJETOS + " ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "nome TEXT NOT NULL, "
                    + "descricao TEXT NOT NULL DEFAULT '', "
                    + "icone TEXT NOT NULL DEFAULT '', "
                    + "cor INTEGER NOT NULL DEFAULT 0, "
                    + "prazo INTEGER NOT NULL DEFAULT 0, "
                    + "arquivado INTEGER NOT NULL DEFAULT 0, "
                    + "favorito INTEGER NOT NULL DEFAULT 0, "
                    + "exemplo INTEGER NOT NULL DEFAULT 0, "
                    + "criado_em INTEGER NOT NULL DEFAULT 0, "
                    + "atualizado_em INTEGER NOT NULL DEFAULT 0)");

            db.execSQL("CREATE TABLE " + T_TAREFAS + " ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "projeto_id INTEGER REFERENCES " + T_PROJETOS + "(id) ON DELETE SET NULL, "
                    + "titulo TEXT NOT NULL, "
                    + "nota TEXT NOT NULL DEFAULT '', "
                    + "busca TEXT NOT NULL DEFAULT '', "
                    + "prioridade INTEGER NOT NULL DEFAULT 1, "
                    + "status INTEGER NOT NULL DEFAULT 0, "
                    + "prazo INTEGER NOT NULL DEFAULT 0, "
                    + "concluida_em INTEGER NOT NULL DEFAULT 0, "
                    + "favorita INTEGER NOT NULL DEFAULT 0, "
                    + "exemplo INTEGER NOT NULL DEFAULT 0, "
                    + "criado_em INTEGER NOT NULL DEFAULT 0, "
                    + "atualizado_em INTEGER NOT NULL DEFAULT 0)");

            db.execSQL("CREATE TABLE " + T_SUBTAREFAS + " ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "tarefa_id INTEGER NOT NULL REFERENCES " + T_TAREFAS + "(id) ON DELETE CASCADE, "
                    + "titulo TEXT NOT NULL, "
                    + "concluida INTEGER NOT NULL DEFAULT 0, "
                    + "ordem INTEGER NOT NULL DEFAULT 0)");

            db.execSQL("CREATE TABLE " + T_EVENTOS + " ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "titulo TEXT NOT NULL, "
                    + "local TEXT NOT NULL DEFAULT '', "
                    + "descricao TEXT NOT NULL DEFAULT '', "
                    + "inicio INTEGER NOT NULL, "
                    + "fim INTEGER NOT NULL, "
                    + "dia TEXT NOT NULL, "
                    + "projeto_id INTEGER REFERENCES " + T_PROJETOS + "(id) ON DELETE SET NULL, "
                    + "favorito INTEGER NOT NULL DEFAULT 0, "
                    + "exemplo INTEGER NOT NULL DEFAULT 0, "
                    + "criado_em INTEGER NOT NULL DEFAULT 0, "
                    + "atualizado_em INTEGER NOT NULL DEFAULT 0)");

            db.execSQL("CREATE TABLE " + T_HABITOS + " ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "nome TEXT NOT NULL, "
                    + "dias_semana INTEGER NOT NULL DEFAULT 127, "
                    + "meta_frequencia INTEGER NOT NULL DEFAULT 1, "
                    + "cor INTEGER NOT NULL DEFAULT 0, "
                    + "favorito INTEGER NOT NULL DEFAULT 0, "
                    + "exemplo INTEGER NOT NULL DEFAULT 0, "
                    + "criado_em INTEGER NOT NULL DEFAULT 0, "
                    + "atualizado_em INTEGER NOT NULL DEFAULT 0)");

            db.execSQL("CREATE TABLE " + T_MARCACOES + " ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "habito_id INTEGER NOT NULL REFERENCES " + T_HABITOS + "(id) ON DELETE CASCADE, "
                    + "dia TEXT NOT NULL, "
                    + "UNIQUE(habito_id, dia))");

            db.execSQL("CREATE TABLE " + T_ETIQUETAS + " ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "nome TEXT NOT NULL UNIQUE, "
                    + "cor INTEGER NOT NULL DEFAULT 0)");

            db.execSQL("CREATE TABLE " + T_TAREFA_ETIQUETAS + " ("
                    + "tarefa_id INTEGER NOT NULL REFERENCES " + T_TAREFAS + "(id) ON DELETE CASCADE, "
                    + "etiqueta_id INTEGER NOT NULL REFERENCES " + T_ETIQUETAS + "(id) ON DELETE CASCADE, "
                    + "PRIMARY KEY (tarefa_id, etiqueta_id))");

            db.execSQL("CREATE TABLE " + T_NOTAS + " ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "titulo TEXT NOT NULL, "
                    + "corpo TEXT NOT NULL DEFAULT '', "
                    + "busca TEXT NOT NULL DEFAULT '', "
                    + "cor INTEGER NOT NULL DEFAULT 0, "
                    + "fixada INTEGER NOT NULL DEFAULT 0, "
                    + "favorita INTEGER NOT NULL DEFAULT 0, "
                    + "projeto_id INTEGER REFERENCES " + T_PROJETOS + "(id) ON DELETE SET NULL, "
                    + "exemplo INTEGER NOT NULL DEFAULT 0, "
                    + "criado_em INTEGER NOT NULL DEFAULT 0, "
                    + "atualizado_em INTEGER NOT NULL DEFAULT 0)");

            db.execSQL("CREATE INDEX idx_projetos_arquivado ON " + T_PROJETOS + "(arquivado)");
            db.execSQL("CREATE INDEX idx_tarefas_prazo ON " + T_TAREFAS + "(prazo)");
            db.execSQL("CREATE INDEX idx_tarefas_status ON " + T_TAREFAS + "(status)");
            db.execSQL("CREATE INDEX idx_tarefas_projeto ON " + T_TAREFAS + "(projeto_id)");
            db.execSQL("CREATE INDEX idx_subtarefas_tarefa ON " + T_SUBTAREFAS + "(tarefa_id)");
            db.execSQL("CREATE INDEX idx_eventos_inicio ON " + T_EVENTOS + "(inicio)");
            db.execSQL("CREATE INDEX idx_eventos_dia ON " + T_EVENTOS + "(dia)");
            db.execSQL("CREATE INDEX idx_eventos_projeto ON " + T_EVENTOS + "(projeto_id)");
            db.execSQL("CREATE INDEX idx_marcacoes_habito ON " + T_MARCACOES + "(habito_id)");
            db.execSQL("CREATE INDEX idx_marcacoes_dia ON " + T_MARCACOES + "(dia)");
            db.execSQL("CREATE INDEX idx_notas_atualizado ON " + T_NOTAS + "(atualizado_em)");
            db.execSQL("CREATE INDEX idx_notas_projeto ON " + T_NOTAS + "(projeto_id)");
            db.execSQL("CREATE INDEX idx_tarefa_etiquetas_etiqueta ON " + T_TAREFA_ETIQUETAS + "(etiqueta_id)");

            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int antiga, int nova) {
        for (int versao = antiga + 1; versao <= nova; versao++) {
            aplicarMigracao(db, versao);
        }
    }

    @Override
    public void onDowngrade(SQLiteDatabase db, int antiga, int nova) {
        // Mantem os dados: nunca recria o banco em downgrade.
    }

    // Cada versao futura entra aqui com ALTER TABLE, sem apagar dados do usuario.
    private void aplicarMigracao(SQLiteDatabase db, int versao) {
        if (versao <= VERSAO) {
            return;
        }
    }

    public static void adicionarColunaSeFaltar(SQLiteDatabase db, String tabela, String coluna, String definicao) {
        if (!existeColuna(db, tabela, coluna)) {
            db.execSQL("ALTER TABLE " + tabela + " ADD COLUMN " + coluna + " " + definicao);
        }
    }

    public static boolean existeColuna(SQLiteDatabase db, String tabela, String coluna) {
        Cursor c = db.rawQuery("PRAGMA table_info(" + tabela + ")", null);
        try {
            int indice = c.getColumnIndex("name");
            while (c.moveToNext()) {
                if (indice >= 0 && coluna.equals(c.getString(indice))) {
                    return true;
                }
            }
            return false;
        } finally {
            c.close();
        }
    }
}
