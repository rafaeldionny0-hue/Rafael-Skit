package com.skitstudio.demo.menureal.modelo;

// Habito com dias da semana (mascara), meta de frequencia e cor.
public class Habito {

    public static final int TODOS_OS_DIAS = 127;

    public long id;
    public String nome = "";
    public int diasSemana = TODOS_OS_DIAS;
    public int metaFrequencia = 1;
    public int cor;
    public boolean favorito;
    public boolean exemplo;
    public long criadoEm;
    public long atualizadoEm;

    public boolean valeNoDia(int diaDaSemana) {
        int bit = 1 << (diaDaSemana - 1);
        return (diasSemana & bit) != 0;
    }
}
