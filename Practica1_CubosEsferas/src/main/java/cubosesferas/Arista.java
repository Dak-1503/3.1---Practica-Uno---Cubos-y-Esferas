package cubosesferas;

/**
 * Arista: segmento que une dos vertices, guardados por su indice en la lista de vertices.
 */
public class Arista {
    public final int a, b;

    public Arista(int a, int b) {
        // se guarda siempre con a < b para no repetir la misma arista al reves
        this.a = Math.min(a, b);
        this.b = Math.max(a, b);
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Arista && ((Arista) o).a == a && ((Arista) o).b == b;
    }

    @Override
    public int hashCode() {
        return 31 * a + b;
    }

    @Override
    public String toString() {
        return "v" + a + " - v" + b;
    }
}
