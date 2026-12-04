package cubosesferas;

import com.jogamp.opengl.GL2;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;

/**
 * Representacion de una figura 3D por sus tres conjuntos:
 * vertices (puntos), aristas (pares de vertices) y caras (poligonos).
 */
public final class Malla {
    public final String nombre;
    public final List<Punto3D> vertices;
    public final List<Arista> aristas;
    public final List<Cara> caras;

    public Malla(String nombre, List<Punto3D> vertices, List<Arista> aristas, List<Cara> caras) {
        this.nombre = nombre;
        this.vertices = Collections.unmodifiableList(new ArrayList<>(vertices));
        this.aristas = Collections.unmodifiableList(new ArrayList<>(aristas));
        List<Cara> orientadas = new ArrayList<>();
        for (Cara c : caras) orientadas.add(orientarHaciaAfuera(c));
        this.caras = Collections.unmodifiableList(orientadas);
    }

    /** Obtiene el conjunto de aristas a partir de las caras, sin repetir ninguna. */
    public static List<Arista> aristasDeCaras(List<Cara> caras) {
        LinkedHashSet<Arista> set = new LinkedHashSet<>();
        for (Cara c : caras) {
            int n = c.indices.length;
            for (int i = 0; i < n; i++) set.add(new Arista(c.indices[i], c.indices[(i + 1) % n]));
        }
        return new ArrayList<>(set);
    }

    public Punto3D centro() {
        double x = 0, y = 0, z = 0;
        for (Punto3D p : vertices) { x += p.x; y += p.y; z += p.z; }
        int n = vertices.size();
        return new Punto3D(x / n, y / n, z / n);
    }

    public Punto3D centroCara(Cara c) {
        double x = 0, y = 0, z = 0;
        for (int i : c.indices) { Punto3D p = vertices.get(i); x += p.x; y += p.y; z += p.z; }
        int n = c.indices.length;
        return new Punto3D(x / n, y / n, z / n);
    }

    /** Normal de la cara: producto cruz de dos de sus lados. */
    public Punto3D normal(Cara c) {
        Punto3D p0 = vertices.get(c.indices[0]);
        Punto3D p1 = vertices.get(c.indices[1]);
        Punto3D p2 = vertices.get(c.indices[2]);
        return p1.menos(p0).cruz(p2.menos(p0)).normalizado();
    }

    /** Ordena los vertices de la cara para que su normal apunte hacia afuera de la figura. */
    private Cara orientarHaciaAfuera(Cara c) {
        Punto3D afuera = centroCara(c).menos(centro());
        return normal(c).punto(afuera) < 0 ? c.invertida() : c;
    }

    /** Caracteristica de Euler: V - A + C (vale 2 en un poliedro cerrado sin huecos). */
    public int euler() {
        return vertices.size() - aristas.size() + caras.size();
    }

    // ------------------------------------------------------------------ dibujo con OpenGL

    public void dibujarCaras(GL2 gl, float[][] colores) {
        gl.glEnable(GL2.GL_LIGHTING);
        gl.glEnable(GL2.GL_POLYGON_OFFSET_FILL);
        gl.glPolygonOffset(1f, 1f); // las aristas se dibujan encima de las caras
        for (int k = 0; k < caras.size(); k++) {
            Cara c = caras.get(k);
            float[] col = colores[k % colores.length];
            gl.glColor3f(col[0], col[1], col[2]);
            Punto3D n = normal(c);
            gl.glNormal3d(n.x, n.y, n.z);
            gl.glBegin(GL2.GL_POLYGON);
            for (int i : c.indices) {
                Punto3D p = vertices.get(i);
                gl.glVertex3d(p.x, p.y, p.z);
            }
            gl.glEnd();
        }
        gl.glDisable(GL2.GL_POLYGON_OFFSET_FILL);
        gl.glDisable(GL2.GL_LIGHTING);
    }

    public void dibujarAristas(GL2 gl, float r, float g, float b) {
        gl.glColor3f(r, g, b);
        gl.glLineWidth(1.5f);
        gl.glBegin(GL2.GL_LINES);
        for (Arista a : aristas) {
            Punto3D p = vertices.get(a.a), q = vertices.get(a.b);
            gl.glVertex3d(p.x, p.y, p.z);
            gl.glVertex3d(q.x, q.y, q.z);
        }
        gl.glEnd();
    }

    public void dibujarVertices(GL2 gl, float r, float g, float b) {
        gl.glColor3f(r, g, b);
        gl.glPointSize(7f);
        gl.glBegin(GL2.GL_POINTS);
        for (Punto3D p : vertices) gl.glVertex3d(p.x, p.y, p.z);
        gl.glEnd();
    }

    /** Texto con los tres conjuntos de datos de la figura. */
    public String reporte(int maxFilas) {
        StringBuilder sb = new StringBuilder();
        sb.append(nombre).append('\n');
        sb.append(String.format("V = %d, A = %d, C = %d,  V - A + C = %d%n%n", vertices.size(), aristas.size(), caras.size(), euler()));
        sb.append("VERTICES\n");
        for (int i = 0; i < vertices.size() && i < maxFilas; i++) sb.append(String.format("  v%-3d %s%n", i, vertices.get(i)));
        if (vertices.size() > maxFilas) sb.append("  ... (").append(vertices.size() - maxFilas).append(" mas)\n");
        sb.append("\nARISTAS\n");
        for (int i = 0; i < aristas.size() && i < maxFilas; i++) sb.append(String.format("  a%-3d %s%n", i, aristas.get(i)));
        if (aristas.size() > maxFilas) sb.append("  ... (").append(aristas.size() - maxFilas).append(" mas)\n");
        sb.append("\nCARAS\n");
        for (int i = 0; i < caras.size() && i < maxFilas; i++) sb.append(String.format("  c%-3d %s%n", i, caras.get(i)));
        if (caras.size() > maxFilas) sb.append("  ... (").append(caras.size() - maxFilas).append(" mas)\n");
        return sb.toString();
    }
}
