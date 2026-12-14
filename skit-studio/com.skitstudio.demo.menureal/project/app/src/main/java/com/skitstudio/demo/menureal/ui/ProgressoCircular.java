package com.skitstudio.demo.menureal.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.TypedValue;
import android.view.View;

// Desenha um progresso percentual em anel com o valor no centro.
public class ProgressoCircular extends View {

    private int progresso; // 0..100
    private int corAnel = 0xFF00897B;
    private final Paint fundo = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint frente = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint rotulo = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF oval = new RectF();

    public ProgressoCircular(Context c) {
        super(c);
        fundo.setStyle(Paint.Style.STROKE);
        fundo.setStrokeWidth(dp(8));
        fundo.setColor(0xFFE0E0E0);
        frente.setStyle(Paint.Style.STROKE);
        frente.setStrokeWidth(dp(8));
        frente.setStrokeCap(Paint.Cap.ROUND);
        frente.setColor(corAnel);
        rotulo.setColor(0xFF212121);
        rotulo.setTextSize(sp(18));
        rotulo.setTextAlign(Paint.Align.CENTER);
        rotulo.setFakeBoldText(true);
    }

    public void setProgresso(int p) {
        progresso = Math.max(0, Math.min(100, p));
        invalidate();
    }

    public void setCorAnel(int c) {
        corAnel = c;
        frente.setColor(c);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas c) {
        super.onDraw(c);
        int tam = Math.min(getWidth(), getHeight());
        int raio = tam / 2 - (int) dp(6);
        int cx = getWidth() / 2;
        int cy = getHeight() / 2;
        c.drawCircle(cx, cy, raio, fundo);
        oval.set(cx - raio, cy - raio, cx + raio, cy + raio);
        float angulo = 360f * progresso / 100f;
        c.drawArc(oval, -90f, angulo, false, frente);
        Paint.FontMetrics fm = rotulo.getFontMetrics();
        float y = cy - (fm.ascent + fm.descent) / 2f;
        c.drawText(progresso + "%", cx, y, rotulo);
    }

    private float dp(float v) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics());
    }

    private float sp(float v) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, v, getResources().getDisplayMetrics());
    }
}