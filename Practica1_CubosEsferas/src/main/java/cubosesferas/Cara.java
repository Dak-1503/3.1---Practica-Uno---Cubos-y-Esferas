package cubosesferas;

import java.util.Arrays;

/**
 * Cara (plano) de la figura: poligono definido por los indices de sus vertices
 * en orden contrario a las manecillas del reloj vistos desde afuera.
 */
public class Cara {
    public final int[] indices;

    public Cara(int... indices) {
        this.indices = indices.clone();
    }

    /** Regresa la misma cara con el orden de sus vertices invertido. */
    public Cara invertida() {
        int n = indices.length;
        int[] r = new int[n];
        for (int i = 0; i < n; i++) r[i] = indices[n - 1 - i];
        return new Cara(r);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (int i : indices) sb.append(sb.length() == 0 ? "v" : ", v").append(i);
        return sb.toString();
    }
}
