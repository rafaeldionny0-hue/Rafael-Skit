package com.skitstudio.demo.menureal.dados;

import android.os.Handler;
import android.os.Looper;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// Roda o acesso ao banco fora da thread principal e devolve o resultado na thread de UI.
public class ExecutorDeBanco {

    public interface Resultado<T> {
        T executar() throws Exception;
    }

    public interface Retorno<T> {
        void sucesso(T valor);

        void erro(Exception e);
    }

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler principal = new Handler(Looper.getMainLooper());

    public void rodar(Runnable tarefa) {
        if (tarefa != null) {
            executor.execute(tarefa);
        }
    }

    public <T> void consultar(final Resultado<T> consulta, final Retorno<T> retorno) {
        if (consulta == null || retorno == null) {
            return;
        }
        executor.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    final T valor = consulta.executar();
                    principal.post(new Runnable() {
                        @Override
                        public void run() {
                            retorno.sucesso(valor);
                        }
                    });
                } catch (final Exception e) {
                    principal.post(new Runnable() {
                        @Override
                        public void run() {
                            retorno.erro(e);
                        }
                    });
                }
            }
        });
    }

    public void encerrar() {
        executor.shutdown();
    }
}
