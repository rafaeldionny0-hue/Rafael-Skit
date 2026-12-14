package com.skitstudio.demo.menureal.util;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

// Datas e horas com Calendar (compativel com API 24), sem java.time.
public final class Datas {

    public static final long DIA_MS = 86400000L;
    private static final Locale BR = new Locale("pt", "BR");

    private Datas() {
    }

    public static long agora() {
        return System.currentTimeMillis();
    }

    public static Calendar calendario(long momento) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(momento);
        return c;
    }

    public static long inicioDoDia(long momento) {
        Calendar c = calendario(momento);
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTimeInMillis();
    }

    public static long fimDoDia(long momento) {
        return inicioDoDia(momento) + DIA_MS - 1L;
    }

    public static long somarDias(long momento, int dias) {
        Calendar c = calendario(momento);
        c.add(Calendar.DAY_OF_MONTH, dias);
        return c.getTimeInMillis();
    }

    public static long somarMeses(long momento, int meses) {
        Calendar c = calendario(momento);
        c.set(Calendar.DAY_OF_MONTH, 1);
        c.add(Calendar.MONTH, meses);
        return inicioDoDia(c.getTimeInMillis());
    }

    public static long comHorario(long dia, int hora, int minuto) {
        Calendar c = calendario(dia);
        c.set(Calendar.HOUR_OF_DAY, hora);
        c.set(Calendar.MINUTE, minuto);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTimeInMillis();
    }

    public static int hora(long momento) {
        return calendario(momento).get(Calendar.HOUR_OF_DAY);
    }

    public static int minuto(long momento) {
        return calendario(momento).get(Calendar.MINUTE);
    }

    public static int diaDoMes(long momento) {
        return calendario(momento).get(Calendar.DAY_OF_MONTH);
    }

    public static int mes(long momento) {
        return calendario(momento).get(Calendar.MONTH);
    }

    public static int ano(long momento) {
        return calendario(momento).get(Calendar.YEAR);
    }

    public static int diaDaSemana(long momento) {
        return calendario(momento).get(Calendar.DAY_OF_WEEK);
    }

    public static boolean mesmoDia(long a, long b) {
        return inicioDoDia(a) == inicioDoDia(b);
    }

    public static String chaveDia(long momento) {
        return formatar(momento, "yyyy-MM-dd", Locale.US);
    }

    public static long deChaveDia(String chave, long padrao) {
        if (chave == null || chave.length() < 10) {
            return padrao;
        }
        try {
            SimpleDateFormat f = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            f.setLenient(false);
            Date d = f.parse(chave);
            return d == null ? padrao : inicioDoDia(d.getTime());
        } catch (Exception e) {
            return padrao;
        }
    }

    public static String formatar(long momento, String padrao) {
        return formatar(momento, padrao, BR);
    }

    public static String formatar(long momento, String padrao, Locale locale) {
        return new SimpleDateFormat(padrao, locale).format(new Date(momento));
    }

    public static String doisDigitos(int valor) {
        return valor < 10 ? "0" + valor : String.valueOf(valor);
    }

    public static String diaCurto(long momento) {
        return formatar(momento, "dd/MM");
    }

    public static String dataCompleta(long momento) {
        return formatar(momento, "dd 'de' MMMM 'de' yyyy");
    }

    public static String mesAno(long momento) {
        String texto = formatar(momento, "MMMM 'de' yyyy");
        return texto.length() > 0 ? Character.toUpperCase(texto.charAt(0)) + texto.substring(1) : texto;
    }

    public static String horaMinuto(long momento) {
        return doisDigitos(hora(momento)) + ":" + doisDigitos(minuto(momento));
    }

    public static String hora12(long momento) {
        int h = hora(momento);
        int m = minuto(momento);
        String sufixo = h < 12 ? "AM" : "PM";
        int h12 = h % 12;
        if (h12 == 0) {
            h12 = 12;
        }
        return doisDigitos(h12) + ":" + doisDigitos(m) + " " + sufixo;
    }

    public static long primeiroDiaDoMes(long momento) {
        Calendar c = calendario(momento);
        c.set(Calendar.DAY_OF_MONTH, 1);
        return inicioDoDia(c.getTimeInMillis());
    }

    public static int diasNoMes(int ano, int mes) {
        Calendar c = Calendar.getInstance();
        c.set(ano, mes, 1, 0, 0, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getActualMaximum(Calendar.DAY_OF_MONTH);
    }

    public static long inicioDaSemana(long momento, int primeiroDiaSemana) {
        Calendar c = calendario(inicioDoDia(momento));
        int dia = c.get(Calendar.DAY_OF_WEEK);
        int diferenca = (dia - primeiroDiaSemana + 7) % 7;
        c.add(Calendar.DAY_OF_MONTH, -diferenca);
        return c.getTimeInMillis();
    }

    public static String saudacao(int hora) {
        if (hora < 12) {
            return "Bom dia";
        }
        if (hora < 18) {
            return "Boa tarde";
        }
        return "Boa noite";
    }

    public static String nomeDiaSemana(int diaSemana) {
        switch (diaSemana) {
            case Calendar.SUNDAY:
                return "Domingo";
            case Calendar.MONDAY:
                return "Segunda";
            case Calendar.TUESDAY:
                return "Terça";
            case Calendar.WEDNESDAY:
                return "Quarta";
            case Calendar.THURSDAY:
                return "Quinta";
            case Calendar.FRIDAY:
                return "Sexta";
            default:
                return "Sábado";
        }
    }

    public static String rotuloRelativo(long momento) {
        long hoje = inicioDoDia(agora());
        long alvo = inicioDoDia(momento);
        if (alvo == hoje) {
            return "Hoje";
        }
        if (alvo == inicioDoDia(somarDias(hoje, 1))) {
            return "Amanhã";
        }
        if (alvo == inicioDoDia(somarDias(hoje, -1))) {
            return "Ontem";
        }
        return formatar(momento, "dd/MM");
    }
}
