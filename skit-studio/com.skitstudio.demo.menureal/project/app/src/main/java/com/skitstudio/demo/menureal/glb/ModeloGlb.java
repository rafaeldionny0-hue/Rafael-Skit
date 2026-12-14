package com.skitstudio.demo.menureal.glb;

import java.util.ArrayList;
import java.util.List;

// Contêiner do modelo GLB já decodificado: malhas, cores e métricas de enquadramento.
public class ModeloGlb {

    public static class Malha {
        public String nome;
        public float[] posicoes; // xyz, xyz, ...
        public int[] indices;    // triplas (a, b, c), já locais
        public int cor;          // ARGB
        public Malha() {}
    }

    public List<Malha> malhas = new ArrayList<>();
    public int totalTriangulos;
    public int totalVertices;
    public float[] min = {Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE};
    public float[] max = {-Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE};
    public float[] centro = {0f, 0f, 0f};
    public float raio = 1f;

    public void finalizar() {
        if (min[0] == Float.MAX_VALUE) {
            min = new float[]{-1f, -1f, -1f};
            max = new float[]{1f, 1f, 1f};
        }
        centro[0] = (min[0] + max[0]) * 0.5f;
        centro[1] = (min[1] + max[1]) * 0.5f;
        centro[2] = (min[2] + max[2]) * 0.5f;
        float dx = max[0] - min[0];
        float dy = max[1] - min[1];
        float dz = max[2] - min[2];
        raio = Math.max(dx, Math.max(dy, dz)) * 0.5f;
        if (raio <= 0.0001f) raio = 1f;
    }
}
