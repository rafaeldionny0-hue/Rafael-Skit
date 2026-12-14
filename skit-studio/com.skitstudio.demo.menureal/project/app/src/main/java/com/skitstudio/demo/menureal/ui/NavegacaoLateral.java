package com.skitstudio.demo.menureal.ui;

import android.view.View;
import android.widget.TextView;

import androidx.drawerlayout.widget.DrawerLayout;

// Controla o painel lateral: abrir, fechar, selecionar item e trocar o conteúdo da tela.
public class NavegacaoLateral {

    public static final int TELA_INICIO = 0;
    public static final int TELA_FAVORITOS = 1;
    public static final int TELA_CONFIGURACOES = 2;

    private static final int COR_ITEM_SELECIONADO = 0xFFE8EAF6;
    private static final int COR_ITEM_NORMAL = 0x00000000;

    private final DrawerLayout drawer;
    private final View painelLateral;
    private final TextView tituloTela;
    private final View[] telas;
    private final View[] itens;
    private final String[] titulos;

    private int telaAtual = -1;

    public NavegacaoLateral(DrawerLayout drawer, View painelLateral, TextView tituloTela,
                            View[] telas, View[] itens, String[] titulos) {
        this.drawer = drawer;
        this.painelLateral = painelLateral;
        this.tituloTela = tituloTela;
        this.telas = telas;
        this.itens = itens;
        this.titulos = titulos;
    }

    public void abrirMenu() {
        if (!drawer.isDrawerOpen(painelLateral)) {
            drawer.openDrawer(painelLateral);
        }
    }

    public void fecharMenu() {
        if (drawer.isDrawerOpen(painelLateral)) {
            drawer.closeDrawer(painelLateral);
        }
    }

    public boolean menuAberto() {
        return drawer.isDrawerOpen(painelLateral);
    }

    // Fecha o menu se estiver aberto e informa se algo foi fechado.
    public boolean fecharSeAberto() {
        if (!menuAberto()) {
            return false;
        }
        fecharMenu();
        return true;
    }

    public void selecionarTela(int indice) {
        if (indice < 0 || indice >= telas.length) {
            return;
        }
        telaAtual = indice;
        for (int i = 0; i < telas.length; i++) {
            boolean ativa = (i == indice);
            telas[i].setVisibility(ativa ? View.VISIBLE : View.GONE);
            itens[i].setBackgroundColor(ativa ? COR_ITEM_SELECIONADO : COR_ITEM_NORMAL);
        }
        tituloTela.setText(titulos[indice]);
        fecharMenu();
    }

    public int getTelaAtual() {
        return telaAtual;
    }
}