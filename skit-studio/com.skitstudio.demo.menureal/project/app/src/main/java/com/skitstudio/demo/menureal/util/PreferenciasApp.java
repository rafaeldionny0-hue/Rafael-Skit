package com.skitstudio.demo.menureal.util;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Calendar;

// Preferencias locais do Horizonte guardadas em SharedPreferences.
public class PreferenciasApp {

    public static final String TEMA_CLARO = "claro";
    public static final String TEMA_ESCURO = "escuro";
    public static final String TEMA_SISTEMA = "sistema";

    private static final String ARQUIVO = "horizonte_preferencias";
    private static final String CH_TEMA = "tema";
    private static final String CH_PALETA = "paleta";
    private static final String CH_TEXTO = "tamanho_texto";
    private static final String CH_PRIMEIRO_DIA = "primeiro_dia_semana";
    private static final String CH_HORA = "formato_hora";

    private final SharedPreferences prefs;

    public PreferenciasApp(Context contexto) {
        this.prefs = contexto.getApplicationContext().getSharedPreferences(ARQUIVO, Context.MODE_PRIVATE);
    }

    public String tema() {
        return prefs.getString(CH_TEMA, TEMA_SISTEMA);
    }

    public void definirTema(String tema) {
        prefs.edit().putString(CH_TEMA, tema).apply();
    }

    public boolean temaEscuro(String temaDoSistema) {
        String tema = tema();
        if (TEMA_ESCURO.equals(tema)) {
            return true;
        }
        if (TEMA_CLARO.equals(tema)) {
            return false;
        }
        return TEMA_ESCURO.equals(temaDoSistema);
    }

    public int paleta() {
        return prefs.getInt(CH_PALETA, 0);
    }

    public void definirPaleta(int paleta) {
        prefs.edit().putInt(CH_PALETA, Math.max(0, Math.min(3, paleta))).apply();
    }

    public int tamanhoTexto() {
        return prefs.getInt(CH_TEXTO, 1);
    }

    public void definirTamanhoTexto(int tamanho) {
        prefs.edit().putInt(CH_TEXTO, Math.max(0, Math.min(2, tamanho))).apply();
    }

    public float escalaTexto() {
        int tamanho = tamanhoTexto();
        if (tamanho == 0) {
            return 0.9f;
        }
        if (tamanho == 2) {
            return 1.15f;
        }
        return 1f;
    }

    public int primeiroDiaSemana() {
        return prefs.getInt(CH_PRIMEIRO_DIA, Calendar.SUNDAY);
    }

    public void definirPrimeiroDiaSemana(int dia) {
        prefs.edit().putInt(CH_PRIMEIRO_DIA, dia).apply();
    }

    public boolean hora24() {
        return prefs.getBoolean(CH_HORA, true);
    }

    public void definirHora24(boolean vinteQuatro) {
        prefs.edit().putBoolean(CH_HORA, vinteQuatro).apply();
    }

    public String formatarHora(long momento) {
        return hora24() ? Datas.horaMinuto(momento) : Datas.hora12(momento);
    }
}
