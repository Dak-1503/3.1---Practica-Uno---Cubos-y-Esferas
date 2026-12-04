package cubosesferas;

import com.jogamp.opengl.GLCapabilities;
import com.jogamp.opengl.GLProfile;
import com.jogamp.opengl.awt.GLCanvas;
import com.jogamp.opengl.util.FPSAnimator;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.BorderFactory;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;

/**
 * Practica 1 (Unidad 3): Dibujo de objetos en 3D.
 * Cubo construido a partir de sus 8 vertices y esfera con representacion parametrica;
 * ambos guardan sus vertices, aristas y caras en listas.
 */
public class VentanaPrincipal extends JFrame {

    private final Escena escena = new Escena();
    private final JTextArea datos = new JTextArea();
    private final JComboBox<String> figura = new JComboBox<>(new String[]{"Cubo", "Esfera"});
    private final JLabel resumen = new JLabel();

    public VentanaPrincipal() {
        super("Practica 1 - Cubos y Esferas (JOGL)");
        GLCanvas canvas = new GLCanvas(new GLCapabilities(GLProfile.get(GLProfile.GL2)));
        canvas.addGLEventListener(escena);
        canvas.addMouseListener(escena);
        canvas.addMouseMotionListener(escena);
        canvas.addMouseWheelListener(escena);
        canvas.setPreferredSize(new Dimension(760, 640));

        // --- controles
        JCheckBox cv = new JCheckBox("Vertices", true);
        JCheckBox ca = new JCheckBox("Aristas", true);
        JCheckBox cc = new JCheckBox("Caras (planos)", true);
        cv.addActionListener(e -> escena.verVertices = cv.isSelected());
        ca.addActionListener(e -> escena.verAristas = ca.isSelected());
        cc.addActionListener(e -> escena.verCaras = cc.isSelected());

        JSpinner meridianos = new JSpinner(new SpinnerNumberModel(16, 3, 64, 1));
        JSpinner paralelos = new JSpinner(new SpinnerNumberModel(10, 2, 64, 1));
        Runnable regenerar = () -> {
            escena.esfera = Figuras.crearEsfera(1.2, (Integer) meridianos.getValue(), (Integer) paralelos.getValue());
            actualizarDatos();
        };
        meridianos.addChangeListener(e -> regenerar.run());
        paralelos.addChangeListener(e -> regenerar.run());
        figura.addActionListener(e -> actualizarDatos());

        JPanel ver = new JPanel(new GridLayout(3, 1));
        ver.setBorder(BorderFactory.createTitledBorder("Mostrar"));
        ver.add(cv); ver.add(ca); ver.add(cc);

        JPanel esf = new JPanel(new GridLayout(2, 2, 4, 4));
        esf.setBorder(BorderFactory.createTitledBorder("Esfera (parametrica)"));
        esf.add(new JLabel("Meridianos:")); esf.add(meridianos);
        esf.add(new JLabel("Paralelos:")); esf.add(paralelos);

        JPanel sel = new JPanel(new BorderLayout(4, 4));
        sel.setBorder(BorderFactory.createTitledBorder("Estructuras de datos"));
        sel.add(figura, BorderLayout.NORTH);
        sel.add(resumen, BorderLayout.SOUTH);

        JPanel arriba = new JPanel();
        arriba.setLayout(new javax.swing.BoxLayout(arriba, javax.swing.BoxLayout.Y_AXIS));
        arriba.add(ver); arriba.add(esf); arriba.add(sel);

        datos.setEditable(false);
        datos.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JPanel derecha = new JPanel(new BorderLayout());
        derecha.add(arriba, BorderLayout.NORTH);
        derecha.add(new JScrollPane(datos), BorderLayout.CENTER);
        derecha.setPreferredSize(new Dimension(330, 640));

        add(canvas, BorderLayout.CENTER);
        add(derecha, BorderLayout.EAST);
        add(new JLabel("  Arrastra con el raton para girar la camara; usa la rueda para acercar o alejar."), BorderLayout.SOUTH);
        actualizarDatos();
        pack();
        setLocationRelativeTo(null);

        FPSAnimator animador = new FPSAnimator(canvas, 60);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                new Thread(() -> { animador.stop(); System.exit(0); }).start();
            }
        });
        animador.start();
    }

    private void actualizarDatos() {
        Malla m = figura.getSelectedIndex() == 0 ? escena.cubo : escena.esfera;
        datos.setText(m.reporte(200));
        datos.setCaretPosition(0);
        resumen.setText(String.format("V = %d   A = %d   C = %d   (V - A + C = %d)",
                m.vertices.size(), m.aristas.size(), m.caras.size(), m.euler()));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new VentanaPrincipal().setVisible(true));
    }
}
