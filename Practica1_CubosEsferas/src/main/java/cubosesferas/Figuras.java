package cubosesferas;

import java.util.ArrayList;
import java.util.List;

/**
 * Construccion del cubo (a partir de sus 8 vertices) y de la esfera (representacion parametrica).
 */
public final class Figuras {

    private Figuras() { }

    /**
     * Cubo de lado l centrado en el origen.
     * Los 8 vertices se numeran asi (z = +l/2 es la cara frontal):
     *
     *        v3 -------- v2
     *       /|          /|
     *     v7 -------- v6 |
     *      | v0 ------|- v1
     *      |/         |/
     *     v4 -------- v5
     */
    public static Malla crearCubo(double l) {
        double h = l / 2;
        List<Punto3D> v = List.of(
                new Punto3D(-h, -h, -h), // v0
                new Punto3D( h, -h, -h), // v1
                new Punto3D( h,  h, -h), // v2
                new Punto3D(-h,  h, -h), // v3
                new Punto3D(-h, -h,  h), // v4
                new Punto3D( h, -h,  h), // v5
                new Punto3D( h,  h,  h), // v6
                new Punto3D(-h,  h,  h)  // v7
        );
        // 12 aristas: 4 de la cara trasera, 4 de la frontal y 4 que las unen
        List<Arista> a = List.of(
                new Arista(0, 1), new Arista(1, 2), new Arista(2, 3), new Arista(3, 0),
                new Arista(4, 5), new Arista(5, 6), new Arista(6, 7), new Arista(7, 4),
                new Arista(0, 4), new Arista(1, 5), new Arista(2, 6), new Arista(3, 7)
        );
        // 6 caras (planos)
        List<Cara> c = List.of(
                new Cara(4, 5, 6, 7), // frontal  (z = +h)
                new Cara(1, 0, 3, 2), // trasera  (z = -h)
                new Cara(5, 1, 2, 6), // derecha  (x = +h)
                new Cara(0, 4, 7, 3), // izquierda(x = -h)
                new Cara(7, 6, 2, 3), // superior (y = +h)
                new Cara(0, 1, 5, 4)  // inferior (y = -h)
        );
        return new Malla("CUBO (lado " + l + ")", v, a, c);
    }

    /**
     * Esfera de radio r con la representacion parametrica:
     *   x = r sen(phi) cos(theta),  y = r cos(phi),  z = r sen(phi) sen(theta)
     * con phi en [0, pi] (paralelos) y theta en [0, 2 pi) (meridianos).
     * Se conservan los vertices, las aristas y las caras (planos) generados.
     */
    public static Malla crearEsfera(double r, int meridianos, int paralelos) {
        List<Punto3D> v = new ArrayList<>();
        v.add(new Punto3D(0, r, 0)); // polo norte: indice 0
        for (int i = 1; i < paralelos; i++) {
            double phi = Math.PI * i / paralelos;
            for (int j = 0; j < meridianos; j++) {
                double theta = 2 * Math.PI * j / meridianos;
                v.add(new Punto3D(r * Math.sin(phi) * Math.cos(theta),
                                  r * Math.cos(phi),
                                  r * Math.sin(phi) * Math.sin(theta)));
            }
        }
        int sur = v.size();
        v.add(new Punto3D(0, -r, 0)); // polo sur: ultimo indice

        List<Cara> c = new ArrayList<>();
        // casquete norte: triangulos que comparten el polo norte
        for (int j = 0; j < meridianos; j++) c.add(new Cara(0, anillo(1, j, meridianos), anillo(1, j + 1, meridianos)));
        // bandas intermedias: cuadrilateros entre dos paralelos consecutivos
        for (int i = 1; i < paralelos - 1; i++) {
            for (int j = 0; j < meridianos; j++) {
                c.add(new Cara(anillo(i, j, meridianos), anillo(i + 1, j, meridianos),
                               anillo(i + 1, j + 1, meridianos), anillo(i, j + 1, meridianos)));
            }
        }
        // casquete sur: triangulos que comparten el polo sur
        for (int j = 0; j < meridianos; j++) c.add(new Cara(sur, anillo(paralelos - 1, j + 1, meridianos), anillo(paralelos - 1, j, meridianos)));

        return new Malla("ESFERA (r = " + r + ", " + meridianos + " x " + paralelos + ")",
                v, Malla.aristasDeCaras(c), c);
    }

    /** Indice del vertice j del anillo (paralelo) i. */
    private static int anillo(int i, int j, int meridianos) {
        return 1 + (i - 1) * meridianos + (j % meridianos);
    }
}
