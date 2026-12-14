package com.skitstudio.demo.menureal;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.skitstudio.demo.menureal.glb.LeitorGlb;
import com.skitstudio.demo.menureal.glb.ModeloGlb;
import com.skitstudio.demo.menureal.glb.VisualizadorGlb;

import java.io.InputStream;

// Tela principal: abrir direto no visualizador 3D de GLB, com interface montada em Java.
public class MainActivity extends Activity {

    private static final int PEDIDO_ARQUIVO = 1001;

    private VisualizadorGlb visualizador;
    private TextView nomeArquivo;
    private TextView estatisticas;
    private TextView statusCarregamento;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        construirTela();
        if (savedInstanceState == null) {
            carregarAtivoPadrao();
        } else {
            statusCarregamento.setText("Pronto para abrir um GLB");
        }
    }

    private void construirTela() {
        int corFundo    = 0xFF070B14;
        int corBarra    = 0xFF101A33;
        int corTexto    = 0xFFE8EEF9;
        int corSubtexto = 0xFF9FB0D0;
        int corAcento   = 0xFF4DB6AC;
        int corIndigo   = 0xFF3F51B5;

        LinearLayout raiz = new LinearLayout(this);
        raiz.setOrientation(LinearLayout.VERTICAL);
        raiz.setBackgroundColor(corFundo);
        raiz.setFitsSystemWindows(true);

        LinearLayout topo = new LinearLayout(this);
        topo.setOrientation(LinearLayout.VERTICAL);
        topo.setBackgroundColor(corBarra);
        topo.setPadding(dp(16), dp(14), dp(16), dp(14));

        TextView titulo = new TextView(this);
        titulo.setText("Visualizador 3D");
        titulo.setTextColor(corTexto);
        titulo.setTextSize(22);
        titulo.setTypeface(Typeface.DEFAULT_BOLD);
        topo.addView(titulo);

        nomeArquivo = new TextView(this);
        nomeArquivo.setText("—");
        nomeArquivo.setTextColor(corAcento);
        nomeArquivo.setTextSize(14);
        nomeArquivo.setPadding(0, dp(4), 0, 0);
        topo.addView(nomeArquivo);

        estatisticas = new TextView(this);
        estatisticas.setText("Nenhum modelo carregado");
        estatisticas.setTextColor(corSubtexto);
        estatisticas.setTextSize(12);
        topo.addView(estatisticas);

        raiz.addView(topo, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        FrameLayout area = new FrameLayout(this);

        visualizador = new VisualizadorGlb(this);
        visualizador.setId(View.generateViewId());
        visualizador.setBackgroundColor(corFundo);
        area.addView(visualizador, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        statusCarregamento = new TextView(this);
        statusCarregamento.setText("Aguardando...");
        statusCarregamento.setTextColor(corSubtexto);
        statusCarregamento.setTextSize(12);
        statusCarregamento.setPadding(dp(12), dp(10), dp(12), dp(10));
        FrameLayout.LayoutParams lpStatus = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpStatus.gravity = Gravity.BOTTOM | Gravity.START;
        area.addView(statusCarregamento, lpStatus);

        raiz.addView(area, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        LinearLayout rodape = new LinearLayout(this);
        rodape.setOrientation(LinearLayout.HORIZONTAL);
        rodape.setBackgroundColor(corBarra);
        rodape.setPadding(dp(8), dp(8), dp(8), dp(8));
        rodape.setGravity(Gravity.CENTER_VERTICAL);

        Button bCentro = new Button(this);
        bCentro.setText("Centralizar");
        bCentro.setAllCaps(false);
        bCentro.setTextColor(corTexto);
        bCentro.setTextSize(15);
        bCentro.setBackgroundColor(corIndigo);
        LinearLayout.LayoutParams lpB = new LinearLayout.LayoutParams(0, dp(48), 1f);
        lpB.rightMargin = dp(6);
        rodape.addView(bCentro, lpB);

        Button bAbrir = new Button(this);
        bAbrir.setText("Abrir GLB");
        bAbrir.setAllCaps(false);
        bAbrir.setTextColor(corTexto);
        bAbrir.setTextSize(15);
        bAbrir.setBackgroundColor(corIndigo);
        LinearLayout.LayoutParams lpA = new LinearLayout.LayoutParams(0, dp(48), 1f);
        lpA.leftMargin = dp(6);
        rodape.addView(bAbrir, lpA);

        raiz.addView(rodape, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        setContentView(raiz);

        bCentro.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                visualizador.centralizar();
                statusCarregamento.setText("Vista centralizada");
            }
        });
        bAbrir.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selecionarArquivo();
            }
        });
    }

    private void carregarAtivoPadrao() {
        nomeArquivo.setText("Ninja GLB.glb");
        estatisticas.setText("Lendo malha...");
        statusCarregamento.setText("Carregando do pacote de ativos...");
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    InputStream is = getAssets().open("Ninja GLB.glb");
                    final ModeloGlb m = LeitorGlb.ler(is);
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            aplicarModelo(m, "Ninja GLB.glb");
                        }
                    });
                } catch (final Exception e) {
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            falhar(e);
                        }
                    });
                }
            }
        }, "carga-assets").start();
    }

    private void selecionarArquivo() {
        try {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("*/*");
            startActivityForResult(i, PEDIDO_ARQUIVO);
        } catch (Exception e) {
            statusCarregamento.setText("Seletor indisponível neste aparelho");
        }
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req == PEDIDO_ARQUIVO && res == RESULT_OK && data != null && data.getData() != null) {
            carregarUri(data.getData());
        }
    }

    private void carregarUri(final Uri uri) {
        nomeArquivo.setText(ultimoTrecho(uri));
        estatisticas.setText("Lendo malha...");
        statusCarregamento.setText("Carregando arquivo selecionado...");
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    InputStream is = getContentResolver().openInputStream(uri);
                    final ModeloGlb m = LeitorGlb.ler(is);
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            aplicarModelo(m, ultimoTrecho(uri));
                        }
                    });
                } catch (final Exception e) {
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            falhar(e);
                        }
                    });
                }
            }
        }, "carga-uri").start();
    }

    private String ultimoTrecho(Uri uri) {
        String s = uri.getLastPathSegment();
        if (s == null) s = uri.toString();
        int corte = s.lastIndexOf('/');
        if (corte >= 0 && corte + 1 < s.length()) s = s.substring(corte + 1);
        return s;
    }

    private void aplicarModelo(ModeloGlb m, String nome) {
        visualizador.definirModelo(m);
        nomeArquivo.setText(nome);
        estatisticas.setText(m.malhas.size() + " malhas • " + m.totalTriangulos
                + " triângulos • " + m.totalVertices + " vértices");
        statusCarregamento.setText("Arraste para girar • pinça para ampliar");
    }

    private void falhar(Exception e) {
        String msg = e.getMessage();
        if (msg == null) msg = e.getClass().getSimpleName();
        nomeArquivo.setText("—");
        estatisticas.setText("Nenhum modelo carregado");
        statusCarregamento.setText("Falha: " + msg);
        visualizador.definirModelo(null);
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density + 0.5f);
    }
}
