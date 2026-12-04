package cubosesferas;

/**
 * Vertice de una figura: un punto en el espacio (x, y, z).
 */
public class Punto3D {
    public final double x, y, z;

    public Punto3D(double x, double y, double z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public Punto3D menos(Punto3D o) {
        return new Punto3D(x - o.x, y - o.y, z - o.z);
    }

    public Punto3D cruz(Punto3D o) {
        return new Punto3D(y * o.z - z * o.y, z * o.x - x * o.z, x * o.y - y * o.x);
    }

    public double punto(Punto3D o) {
        return x * o.x + y * o.y + z * o.z;
    }

    public Punto3D normalizado() {
        double l = Math.sqrt(x * x + y * y + z * z);
        return l == 0 ? this : new Punto3D(x / l, y / l, z / l);
    }

    @Override
    public String toString() {
        return String.format("(%6.3f, %6.3f, %6.3f)", limpio(x), limpio(y), limpio(z));
    }

    /** Evita mostrar -0.000 por errores de redondeo muy pequenos. */
    private static double limpio(double v) {
        return Math.abs(v) < 5e-4 ? 0.0 : v;
    }
}
