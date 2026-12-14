package com.skitstudio.demo.menureal.glb;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Parcelable;
import android.view.MotionEvent;
import android.view.View;

import java.util.ArrayList;
import java.util.List;

// Visualizador 3D em Canvas: rotação Y/X, projeção ortográfica, ordenação por profundidade e luz suave.
public class VisualizadorGlb extends View {

    private static class Tri {
        final float[] v = new float[9];
        int cor;
    }

    private final List<Tri> tris = new ArrayList<>();
    private ModeloGlb modelo;

    private float rotY = 0f;
    private float rotX = 0f;
    private float zoom = 1f;

    private float lastX = -1f, lastY = -1f;
    private float pinchDist = -1f;

    private final Paint pintura = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint contorno = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pinturaDica = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path caminho = new Path();

    private float[] rx = new float[0];
    private float[] ry = new float[0];
    private float[] rz = new float[0];
    private float[] sx = new float[0];
    private float[] sy = new float[0];
    private int[] ordem = new int[0];
    private float[] luzes = new float[0];

    public VisualizadorGlb(Context ctx) {
        super(ctx);
        pintura.setStyle(Paint.Style.FILL);
        contorno.setStyle(Paint.Style.STROKE);
        contorno.setStrokeWidth(1.1f);
        contorno.setColor(0x33000000);
        pinturaDica.setStyle(Paint.Style.FILL);
        pinturaDica.setColor(0xFF9FB0D0);
        pinturaDica.setTextAlign(Paint.Align.CENTER);
        pinturaDica.setTypeface(Typeface.DEFAULT_BOLD);
        setFocusable(true);
    }

    public void definirModelo(ModeloGlb m) {
        this.modelo = m;
        reconstruirTris();
        rotY = 0f;
        rotX = 0f;
        zoom = 1f;
        invalidate();
    }

    public void centralizar() {
        rotY = 0f;
        rotX = 0f;
        zoom = 1f;
        invalidate();
    }

    private void reconstruirTris() {
        tris.clear();
        if (modelo == null) return;
        for (ModeloGlb.Malha m : modelo.malhas) {
            int[] idx = m.indices;
            float[] pos = m.posicoes;
            for (int i = 0; i + 2 < idx.length; i += 3) {
                int a = idx[i], b = idx[i + 1], c = idx[i + 2];
                if (a * 3 + 2 >= pos.length || b * 3 + 2 >= pos.length || c * 3 + 2 >= pos.length) continue;
                Tri t = new Tri();
                t.v[0] = pos[a * 3]; t.v[1] = pos[a * 3 + 1]; t.v[2] = pos[a * 3 + 2];
                t.v[3] = pos[b * 3]; t.v[4] = pos[b * 3 + 1]; t.v[5] = pos[b * 3 + 2];
                t.v[6] = pos[c * 3]; t.v[7] = pos[c * 3 + 1]; t.v[8] = pos[c * 3 + 2];
                t.cor = m.cor;
                tris.add(t);
            }
        }
        garantirBuffers(tris.size());
    }

    private void garantirBuffers(int n) {
        if (rx.length < n * 3) {
            rx = new float[n * 3];
            ry = new float[n * 3];
            rz = new float[n * 3];
            sx = new float[n * 3];
            sy = new float[n * 3];
            ordem = new int[n];
            luzes = new float[n];
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        canvas.drawColor(0xFF070B14);

        if (modelo == null || tris.isEmpty()) {
            desenharDica(canvas);
            return;
        }

        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return;

        float tam = Math.min(w, h);
        float escala = ((tam * 0.40f) / modelo.raio) * zoom;
        float cx = w / 2f, cy = h / 2f;

        float cx0 = modelo.centro[0];
        float cy0 = modelo.centro[1];
        float cz0 = modelo.centro[2];

        float cosY = (float) Math.cos(rotY), sinY = (float) Math.sin(rotY);
        float cosX = (float) Math.cos(rotX), sinX = (float) Math.sin(rotX);

        int n = tris.size();
        garantirBuffers(n);

        final float lx = 0.35f, ly = 0.72f, lz = 0.60f;

        for (int i = 0; i < n; i++) {
            Tri t = tris.get(i);
            for (int j = 0; j < 3; j++) {
                float x = t.v[j * 3]     - cx0;
                float y = t.v[j * 3 + 1] - cy0;
                float z = t.v[j * 3 + 2] - cz0;

                float x1 =  x * cosY + z * sinY;
                float z1 = -x * sinY + z * cosY;
                float y2 = y * cosX - z1 * sinX;
                float z2 = y * sinX + z1 * cosX;

                int k = i * 3 + j;
                rx[k] = x1;
                ry[k] = y2;
                rz[k] = z2;
                sx[k] = cx + x1 * escala;
                sy[k] = cy - y2 * escala;
            }

            float ax = rx[i * 3 + 1] - rx[i * 3];
            float ay = ry[i * 3 + 1] - ry[i * 3];
            float az = rz[i * 3 + 1] - rz[i * 3];
            float bx = rx[i * 3 + 2] - rx[i * 3];
            float by = ry[i * 3 + 2] - ry[i * 3];
            float bz = rz[i * 3 + 2] - rz[i * 3];
            float nx = ay * bz - az * by;
            float ny = az * bx - ax * bz;
            float nz = ax * by - ay * bx;
            float len = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
            if (len < 1e-6f) len = 1f;
            float dot = (nx * lx + ny * ly + nz * lz) / len;
            float intensidade = 0.55f + 0.45f * Math.abs(dot);
            luzes[i] = intensidade;
            ordem[i] = i;
        }

        ordenarPorProfundidade(n);

        for (int k = 0; k < n; k++) {
            int i = ordem[k];
            Tri t = tris.get(i);
            int corBase = t.cor;
            int a = (corBase >> 24) & 0xFF;
            int r = (corBase >> 16) & 0xFF;
            int g = (corBase >> 8) & 0xFF;
            int b = corBase & 0xFF;
            float m = luzes[i];
            int rr = Math.min(255, (int) (r * m));
            int gg = Math.min(255, (int) (g * m));
            int bb = Math.min(255, (int) (b * m));
            pintura.setColor((a << 24) | (rr << 16) | (gg << 8) | bb);
            caminho.reset();
            caminho.moveTo(sx[i * 3], sy[i * 3]);
            caminho.lineTo(sx[i * 3 + 1], sy[i * 3 + 1]);
            caminho.lineTo(sx[i * 3 + 2], sy[i * 3 + 2]);
            caminho.close();
            canvas.drawPath(caminho, pintura);
            canvas.drawPath(caminho, contorno);
        }
    }

    private void ordenarPorProfundidade(int n) {
        for (int i = 1; i < n; i++) {
            int cur = ordem[i];
            float dcur = (rz[cur * 3] + rz[cur * 3 + 1] + rz[cur * 3 + 2]) / 3f;
            int j = i - 1;
            while (j >= 0) {
                int prev = ordem[j];
                float dprev = (rz[prev * 3] + rz[prev * 3 + 1] + rz[prev * 3 + 2]) / 3f;
                if (dprev <= dcur) break;
                ordem[j + 1] = prev;
                j--;
            }
            ordem[j + 1] = cur;
        }
    }

    private void desenharDica(Canvas canvas) {
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return;
        float tam = Math.max(20f, w * 0.055f);
        pinturaDica.setTextSize(tam);
        canvas.drawText("Visualizador 3D", w / 2f, h / 2f - tam * 0.5f, pinturaDica);
        pinturaDica.setTextSize(tam * 0.7f);
        canvas.drawText("Toque em \"Abrir GLB\"", w / 2f, h / 2f + tam * 1.2f, pinturaDica);
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                lastX = e.getX();
                lastY = e.getY();
                pinchDist = -1f;
                return true;
            case MotionEvent.ACTION_POINTER_DOWN:
                if (e.getPointerCount() >= 2) pinchDist = distanciaPinch(e);
                return true;
            case MotionEvent.ACTION_POINTER_UP:
                if (e.getPointerCount() >= 2) {
                    int idx = e.getActionIndex();
                    int outro = idx == 0 ? 1 : 0;
                    lastX = e.getX(outro);
                    lastY = e.getY(outro);
                    pinchDist = -1f;
                }
                return true;
            case MotionEvent.ACTION_MOVE:
                if (e.getPointerCount() >= 2 && pinchDist > 0f) {
                    float nd = distanciaPinch(e);
                    if (nd > 1f) {
                        zoom *= nd / pinchDist;
                        if (zoom < 0.2f) zoom = 0.2f;
                        if (zoom > 8f) zoom = 8f;
                        pinchDist = nd;
                        invalidate();
                    }
                    return true;
                }
                float x = e.getX();
                float y = e.getY();
                if (lastX >= 0f) {
                    float dx = x - lastX;
                    float dy = y - lastY;
                    rotY += dx * 0.008f;
                    rotX += dy * 0.008f;
                    if (rotX < -1.55f) rotX = -1.55f;
                    if (rotX >  1.55f) rotX =  1.55f;
                    invalidate();
                }
                lastX = x;
                lastY = y;
                return true;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                lastX = -1f;
                lastY = -1f;
                pinchDist = -1f;
                return true;
        }
        return super.onTouchEvent(e);
    }

    private float distanciaPinch(MotionEvent e) {
        float dx = e.getX(0) - e.getX(1);
        float dy = e.getY(0) - e.getY(1);
        return (float) Math.sqrt(dx * dx + dy * dy);
    }

    @Override
    protected Parcelable onSaveInstanceState() {
        Bundle b = new Bundle();
        b.putParcelable("super", super.onSaveInstanceState());
        b.putFloat("rotX", rotX);
        b.putFloat("rotY", rotY);
        b.putFloat("zoom", zoom);
        return b;
    }

    @Override
    protected void onRestoreInstanceState(Parcelable state) {
        if (state instanceof Bundle) {
            Bundle b = (Bundle) state;
            super.onRestoreInstanceState(b.getParcelable("super"));
            rotX = b.getFloat("rotX", 0f);
            rotY = b.getFloat("rotY", 0f);
            zoom = b.getFloat("zoom", 1f);
            invalidate();
        } else {
            super.onRestoreInstanceState(state);
        }
    }
}
