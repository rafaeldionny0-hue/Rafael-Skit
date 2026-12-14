package com.skitstudio.demo.menureal.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.TypedValue;
import android.view.View;

import java.util.ArrayList;
import java.util.List;

// Grafico de barras desenhado em Canvas com rotulos e escala automatica.
public class GraficoBarras extends View {

    private final List<String> rotulos = new ArrayList<>();
    private final List<Integer> valores = new ArrayList<>();
    private final Paint pBarra = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pTexto = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pEixo = new Paint(Paint.ANTI_ALIAS_FLAG);

    public GraficoBarras(Context c) {
        super(c);
        pBarra.setColor(0xFF3F51B5);
        pTexto.setColor(0xFF546E7A);
        pTexto.setTextAlign(Paint.Align.CENTER);
        pEixo.setColor(0xFFE0E0E0);
        pEixo.setStrokeWidth(dp(1));
    }

    public void setDados(List<String> r, List<Integer> v) {
        rotulos.clear();
        valores.clear();
        if (r != null) rotulos.addAll(r);
        if (v != null) valores.addAll(v);
        invalidate();
    }

    public void setCorBarra(int cor) {
        pBarra.setColor(cor);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas c) {
        super.onDraw(c);
        if (valores.isEmpty() || getWidth() == 0) {
            pTexto.setTextSize(sp(14));
            c.drawText("Sem dados para o período", getWidth() / 2f, getHeight() / 2f, pTexto);
            return;
        }
        int n = valores.size();
        int maxV = 1;
        for (int i = 0; i < n; i++) {
            int v = valores.get(i);
            if (v > maxV) maxV = v;
        }
        float padTop = dp(24);
        float padBot = dp(28);
        float padL = dp(8);
        float padR = dp(8);
        float w = getWidth() - padL - padR;
        float h = getHeight() - padTop - padBot;
        float base = getHeight() - padBot;
        float barra = w / n;
        float espaco = barra * 0.22f;
        for (int i = 0; i < n; i++) {
            float x = padL + i * barra + espaco / 2f;
            float bw = barra - espaco;
            float alt = h * valores.get(i) / maxV;
            c.drawRect(x, base - alt, x + bw, base, pBarra);
            pTexto.setTextSize(sp(9));
            c.drawText(String.valueOf(valores.get(i)), x + bw / 2f, base - alt - dp(4), pTexto);
            String rot = i < rotulos.size() ? rotulos.get(i) : "";
            if (rot.length() > 4) rot = rot.substring(0, 4);
            c.drawText(rot, x + bw / 2f, base + dp(14), pTexto);
        }
        c.drawLine(padL, base, padL + w, base, pEixo);
    }

    private float dp(float v) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics());
    }

    private float sp(float v) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, v, getResources().getDisplayMetrics());
    }
}