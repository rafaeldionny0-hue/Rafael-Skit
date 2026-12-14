package com.skitstudio.demo.menureal.util;

import java.util.List;
import java.util.Locale;

// Texto: normalizacao sem acentos para busca, limites e juncoes.
public final class TextoUtil {

    private static final String COM_ACENTO = "áàâãäÁÀÂÃÄéèêëÉÈÊËíìîïÍÌÎÏóòôõöÓÒÔÕÖúùûüÚÙÛÜçÇñÑ";
    private static final String SEM_ACENTO = "aaaaaAAAAAeeeeEEEEiiiiIIIIoooooOOOOOuuuuUUUUcCnN";

    private TextoUtil() {
    }

    public static String normalizar(String texto) {
        if (texto == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder(texto.length());
        for (int i = 0; i < texto.length(); i++) {
            char ch = texto.charAt(i);
            int pos = COM_ACENTO.indexOf(ch);
            sb.append(pos >= 0 ? SEM_ACENTO.charAt(pos) : ch);
        }
        return sb.toString().toLowerCase(Locale.ROOT).trim();
    }

    public static boolean vazio(String texto) {
        return texto == null || texto.trim().length() == 0;
    }

    public static String seguro(String texto) {
        return texto == null ? "" : texto;
    }

    public static String limitar(String texto, int maximo) {
        String s = seguro(texto);
        if (s.length() <= maximo) {
            return s;
        }
        if (maximo <= 1) {
            return s.substring(0, maximo);
        }
        return s.substring(0, maximo - 1) + "…";
    }

    public static String juntar(List<String> itens, String separador) {
        if (itens == null || itens.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < itens.size(); i++) {
            if (i > 0) {
                sb.append(separador);
            }
            sb.append(seguro(itens.get(i)));
        }
        return sb.toString();
    }
}
