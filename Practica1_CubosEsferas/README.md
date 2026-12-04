# Práctica 1 (Unidad 3): Cubos y Esferas

Dibujo de objetos en 3D con JOGL (OpenGL para Java).

- **Cubo** construido a partir de sus 8 vértices, con sus 12 aristas y 6 caras guardadas en listas.
- **Esfera** con representación paramétrica (meridianos y paralelos configurables), que conserva
  los vértices, las aristas y las caras (planos) generados.

## Cómo ejecutar

1. Abrir esta carpeta en IntelliJ IDEA (`File > Open`) y aceptar "Load Maven Project".
2. Ejecutar `cubosesferas.VentanaPrincipal`.

Requisitos: JDK 17 o superior y tarjeta gráfica con OpenGL 2.0 o superior.

## Clases

| Clase | Función |
|-------|---------|
| `Punto3D` | Vértice (x, y, z) y operaciones de vectores |
| `Arista` | Par de índices de vértices |
| `Cara` | Lista de índices de vértices de un plano |
| `Malla` | Conjuntos de vértices, aristas y caras; dibujo con OpenGL |
| `Figuras` | Construcción del cubo y de la esfera paramétrica |
| `Escena` | Cámara, ejes y dibujo de las figuras |
| `VentanaPrincipal` | Ventana, controles y tabla de datos |

## Controles

- Casillas para mostrar u ocultar vértices, aristas y caras.
- Meridianos y paralelos de la esfera.
- Lista para ver los datos (vértices, aristas y caras) del cubo o de la esfera.
- Arrastrar con el ratón: girar la cámara. Rueda: acercar o alejar.
