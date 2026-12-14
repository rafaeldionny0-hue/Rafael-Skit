package com.skitstudio.demo.menureal.glb;

import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

// Leitor do formato GLB 2 binário little-endian usando ByteBuffer e org.json.
public final class LeitorGlb {

    private static final String TAG = "LeitorGlb";
    private static final int MAGIC_GLB = 0x46546C67; // "glTF"
    private static final int TIPO_JSON = 0x4E4F534A; // "JSON"
    private static final int TIPO_BIN  = 0x004E4942; // "BIN\0"
    private static final int COMP_FLOAT = 5126;
    private static final int COMP_UBYTE = 5121;
    private static final int COMP_USHORT = 5123;
    private static final int COMP_UINT = 5125;
    private static final long LIMITE_BYTES = 128L * 1024L * 1024L;
    private static final int LIMITE_TRIANGULOS = 40000;

    private LeitorGlb() {}

    public static ModeloGlb ler(InputStream is) throws Exception {
        if (is == null) throw new Exception("Fluxo vazio");
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buf = new byte[16384];
        long total = 0;
        int lidos;
        try {
            while ((lidos = is.read(buf)) != -1) {
                out.write(buf, 0, lidos);
                total += lidos;
                if (total > LIMITE_BYTES) throw new Exception("Arquivo maior que o limite");
            }
        } finally {
            try { is.close(); } catch (Exception ignored) {}
        }
        return ler(out.toByteArray());
    }

    public static ModeloGlb ler(byte[] dados) throws Exception {
        if (dados == null || dados.length < 20) throw new Exception("Arquivo vazio ou curto demais");
        ByteBuffer bb = ByteBuffer.wrap(dados).order(ByteOrder.LITTLE_ENDIAN);
        if (bb.getInt(0) != MAGIC_GLB) throw new Exception("Este arquivo não é um GLB válido");
        int versao = bb.getInt(4);
        if (versao != 2) throw new Exception("Versão GLB " + versao + " não suportada");
        long lengthDecl = bb.getInt(8) & 0xFFFFFFFFL;
        if (lengthDecl < 20 || lengthDecl > dados.length) throw new Exception("Tamanho declarado inválido");

        byte[] chunkJson = null;
        ByteBuffer chunkBin = null;

        long limite = Math.min(lengthDecl, dados.length);
        int pos = 12;
        while (pos + 8 <= limite) {
            int len = bb.getInt(pos);
            int tipo = bb.getInt(pos + 4);
            pos += 8;
            if (len < 0 || pos + (long) len > dados.length) throw new Exception("Chunk fora dos limites");
            if (tipo == TIPO_JSON) {
                chunkJson = new byte[len];
                System.arraycopy(dados, pos, chunkJson, 0, len);
            } else if (tipo == TIPO_BIN) {
                byte[] bin = new byte[len];
                System.arraycopy(dados, pos, bin, 0, len);
                chunkBin = ByteBuffer.wrap(bin).order(ByteOrder.LITTLE_ENDIAN);
            }
            pos += len;
        }
        if (chunkJson == null) throw new Exception("GLB sem chunk JSON");
        if (chunkBin == null) throw new Exception("GLB sem chunk BIN");

        JSONObject raiz;
        try {
            raiz = new JSONObject(new String(chunkJson, "UTF-8"));
        } catch (Exception e) {
            throw new Exception("JSON do GLB inválido: " + e.getMessage());
        }
        JSONArray acessores = raiz.optJSONArray("accessors");
        JSONArray views = raiz.optJSONArray("bufferViews");
        JSONArray meshes = raiz.optJSONArray("meshes");
        if (acessores == null || views == null || meshes == null) {
            throw new Exception("GLB sem accessors, bufferViews ou meshes");
        }

        ModeloGlb modelo = new ModeloGlb();

        int[] coresMat = new int[0];
        JSONArray materiais = raiz.optJSONArray("materials");
        if (materiais != null && materiais.length() > 0) {
            coresMat = new int[materiais.length()];
            for (int i = 0; i < materiais.length(); i++) {
                coresMat[i] = corDoMaterial(materiais.optJSONObject(i));
            }
        }

        int[] paleta = {0xFF7986CB, 0xFF4DB6AC, 0xFF81C784, 0xFFFFB74D, 0xFFE57373, 0xFFBA68C8};

        for (int mi = 0; mi < meshes.length(); mi++) {
            JSONObject mesh = meshes.optJSONObject(mi);
            if (mesh == null) continue;
            String nomeMesh = mesh.optString("name", "Malha " + (mi + 1));
            JSONArray primitivas = mesh.optJSONArray("primitives");
            if (primitivas == null) continue;
            for (int pi = 0; pi < primitivas.length(); pi++) {
                if (modelo.totalTriangulos >= LIMITE_TRIANGULOS) {
                    Log.w(TAG, "Limite de triângulos atingido");
                    break;
                }
                JSONObject prim = primitivas.optJSONObject(pi);
                if (prim == null) continue;
                try {
                    ModeloGlb.Malha m = lerPrimitiva(
                            prim, mi, pi, nomeMesh,
                            acessores, views, chunkBin, coresMat, paleta);
                    if (m != null && m.posicoes.length > 0 && m.indices.length >= 3) {
                        modelo.malhas.add(m);
                        modelo.totalTriangulos += m.indices.length / 3;
                        modelo.totalVertices += m.posicoes.length / 3;
                        atualizarBounds(modelo, m.posicoes);
                    }
                } catch (Exception ex) {
                    Log.w(TAG, "Primitiva " + mi + "/" + pi + " ignorada: " + ex.getMessage());
                }
            }
        }
        modelo.finalizar();
        if (modelo.malhas.isEmpty()) throw new Exception("Nenhuma malha válida encontrada no GLB");
        return modelo;
    }

    private static ModeloGlb.Malha lerPrimitiva(
            JSONObject prim, int mi, int pi, String nomeMesh,
            JSONArray acessores, JSONArray views, ByteBuffer bin,
            int[] coresMat, int[] paleta) throws Exception {

        JSONObject attrs = prim.optJSONObject("attributes");
        if (attrs == null) return null;
        int accPos = attrs.optInt("POSITION", -1);
        int accIdx = prim.optInt("indices", -1);
        if (accPos < 0 || accIdx < 0) return null;

        JSONObject aPos = acessores.optJSONObject(accPos);
        JSONObject aIdx = acessores.optJSONObject(accIdx);
        if (aPos == null || aIdx == null) return null;

        if (aPos.optInt("componentType", COMP_FLOAT) != COMP_FLOAT) return null;
        if (!"VEC3".equals(aPos.optString("type", "VEC3"))) return null;
        int countPos = aPos.optInt("count", 0);
        if (countPos <= 0) return null;
        int bvPosIdx = aPos.optInt("bufferView", -1);
        if (bvPosIdx < 0) return null;
        JSONObject bvPos = views.optJSONObject(bvPosIdx);
        if (bvPos == null) return null;
        if (bvPos.optInt("buffer", 0) != 0) throw new Exception("Buffer externo não suportado");

        int bvPosOff = bvPos.optInt("byteOffset", 0);
        int aPosOff = aPos.optInt("byteOffset", 0);
        int stridePos = bvPos.optInt("byteStride", 0);
        if (stridePos <= 0) stridePos = 12;
        long basePos = (long) bvPosOff + (long) aPosOff;

        float[] posicoes = new float[countPos * 3];
        for (int i = 0; i < countPos; i++) {
            long off = basePos + (long) i * stridePos;
            if (off + 12L > bin.capacity()) throw new Exception("POSITION fora do BIN");
            posicoes[i * 3]     = bin.getFloat((int) off);
            posicoes[i * 3 + 1] = bin.getFloat((int) off + 4);
            posicoes[i * 3 + 2] = bin.getFloat((int) off + 8);
        }

        if (!"SCALAR".equals(aIdx.optString("type", "SCALAR"))) return null;
        int compIdx = aIdx.optInt("componentType", COMP_UINT);
        int countIdx = aIdx.optInt("count", 0);
        if (countIdx < 3) return null;
        int bvIdxIdx = aIdx.optInt("bufferView", -1);
        if (bvIdxIdx < 0) return null;
        JSONObject bvIdx = views.optJSONObject(bvIdxIdx);
        if (bvIdx == null) return null;
        if (bvIdx.optInt("buffer", 0) != 0) throw new Exception("Buffer externo não suportado");

        int bvIdxOff = bvIdx.optInt("byteOffset", 0);
        int aIdxOff = aIdx.optInt("byteOffset", 0);
        long baseIdx = (long) bvIdxOff + (long) aIdxOff;

        int tamComp;
        if (compIdx == COMP_UBYTE) tamComp = 1;
        else if (compIdx == COMP_USHORT) tamComp = 2;
        else if (compIdx == COMP_UINT) tamComp = 4;
        else throw new Exception("Componente de índice não suportado: " + compIdx);

        long totalIdxBytes = (long) countIdx * tamComp;
        if (baseIdx + totalIdxBytes > bin.capacity()) throw new Exception("Índices fora do BIN");

        long[] brutos = new long[countIdx];
        long maxIdx = -1;
        for (int i = 0; i < countIdx; i++) {
            long off = baseIdx + (long) i * tamComp;
            long v;
            if (compIdx == COMP_UBYTE) {
                v = bin.get((int) off) & 0xFFL;
            } else if (compIdx == COMP_USHORT) {
                v = bin.getShort((int) off) & 0xFFFFL;
            } else {
                v = bin.getInt((int) off) & 0xFFFFFFFFL;
            }
            brutos[i] = v;
            if (v > maxIdx) maxIdx = v;
        }

        long deslocamento = 0L;
        if (maxIdx >= countPos) {
            deslocamento = aPosOff / (long) stridePos;
        }

        int[] indicesFinais = new int[countIdx];
        for (int i = 0; i < countIdx; i++) {
            long v = brutos[i] - deslocamento;
            if (v < 0L || v >= countPos) {
                throw new Exception("Índice " + brutos[i]
                        + " fora do intervalo após ajuste (base=" + countPos
                        + ", desloc=" + deslocamento + ")");
            }
            indicesFinais[i] = (int) v;
        }

        int cor;
        int matIdx = prim.optInt("material", -1);
        if (matIdx >= 0 && matIdx < coresMat.length) {
            cor = coresMat[matIdx];
        } else {
            cor = paleta[mi % paleta.length];
        }

        ModeloGlb.Malha m = new ModeloGlb.Malha();
        m.nome = nomeMesh;
        m.posicoes = posicoes;
        m.indices = indicesFinais;
        m.cor = cor;
        return m;
    }

    private static int corDoMaterial(JSONObject mat) {
        if (mat == null) return 0xFF90A4AE;
        try {
            JSONObject pbr = mat.optJSONObject("pbrMetallicRoughness");
            if (pbr == null) return 0xFF90A4AE;
            JSONArray c = pbr.optJSONArray("baseColorFactor");
            if (c == null || c.length() < 3) return 0xFF90A4AE;
            float r = (float) c.optDouble(0, 0.75);
            float g = (float) c.optDouble(1, 0.75);
            float b = (float) c.optDouble(2, 0.75);
            float a = (float) c.optDouble(3, 1.0);
            int ri = Math.min(255, Math.max(0, Math.round(r * 255f)));
            int gi = Math.min(255, Math.max(0, Math.round(g * 255f)));
            int bi = Math.min(255, Math.max(0, Math.round(b * 255f)));
            int ai = Math.min(255, Math.max(0, Math.round(a * 255f)));
            return (ai << 24) | (ri << 16) | (gi << 8) | bi;
        } catch (Exception e) {
            return 0xFF90A4AE;
        }
    }

    private static void atualizarBounds(ModeloGlb m, float[] pos) {
        float[] mn = m.min, mx = m.max;
        for (int i = 0; i + 2 < pos.length; i += 3) {
            float x = pos[i], y = pos[i + 1], z = pos[i + 2];
            if (x < mn[0]) mn[0] = x;
            if (y < mn[1]) mn[1] = y;
            if (z < mn[2]) mn[2] = z;
            if (x > mx[0]) mx[0] = x;
            if (y > mx[1]) mx[1] = y;
            if (z > mx[2]) mx[2] = z;
        }
    }
}
