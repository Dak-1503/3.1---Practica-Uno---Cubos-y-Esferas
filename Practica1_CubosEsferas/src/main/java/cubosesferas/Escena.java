package cubosesferas;

import com.jogamp.opengl.GL;
import com.jogamp.opengl.GL2;
import com.jogamp.opengl.GLAutoDrawable;
import com.jogamp.opengl.GLEventListener;
import com.jogamp.opengl.glu.GLU;
import com.jogamp.opengl.util.gl2.GLUT;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;

/**
 * Dibuja el cubo y la esfera con OpenGL. La camara gira alrededor del origen
 * arrastrando el raton y se acerca o aleja con la rueda.
 */
public class Escena extends MouseAdapter implements GLEventListener {

    private static final float[][] COLORES_CUBO = {
            {0.90f, 0.30f, 0.30f}, {0.30f, 0.75f, 0.35f}, {0.30f, 0.50f, 0.95f},
            {0.95f, 0.80f, 0.25f}, {0.75f, 0.40f, 0.90f}, {0.25f, 0.80f, 0.85f}};
    private static final float[][] COLOR_ESFERA = {{0.35f, 0.60f, 0.95f}};

    private final GLU glu = new GLU();
    private final GLUT glut = new GLUT();

    volatile Malla cubo = Figuras.crearCubo(2.0);
    volatile Malla esfera = Figuras.crearEsfera(1.2, 16, 10);
    volatile boolean verVertices = true, verAristas = true, verCaras = true;

    private double yaw = 35, pitch = 25, distancia = 9;
    private int ultimoX, ultimoY;

    @Override
    public void init(GLAutoDrawable d) {
        GL2 gl = d.getGL().getGL2();
        gl.glClearColor(0.10f, 0.11f, 0.13f, 1f);
        gl.glEnable(GL.GL_DEPTH_TEST);
        gl.glEnable(GL2.GL_COLOR_MATERIAL);
        gl.glColorMaterial(GL.GL_FRONT_AND_BACK, GL2.GL_AMBIENT_AND_DIFFUSE);
        gl.glEnable(GL2.GL_LIGHT0);
        gl.glLightModeli(GL2.GL_LIGHT_MODEL_TWO_SIDE, 1);
        gl.glLightfv(GL2.GL_LIGHT0, GL2.GL_AMBIENT, new float[]{0.35f, 0.35f, 0.35f, 1f}, 0);
        gl.glLightfv(GL2.GL_LIGHT0, GL2.GL_DIFFUSE, new float[]{0.85f, 0.85f, 0.85f, 1f}, 0);
        gl.glEnable(GL2.GL_POINT_SMOOTH);
        gl.glEnable(GL2.GL_LINE_SMOOTH);
    }

    @Override
    public void reshape(GLAutoDrawable d, int x, int y, int w, int h) {
        GL2 gl = d.getGL().getGL2();
        gl.glMatrixMode(GL2.GL_PROJECTION);
        gl.glLoadIdentity();
        glu.gluPerspective(45, (double) w / Math.max(h, 1), 0.1, 100);
        gl.glMatrixMode(GL2.GL_MODELVIEW);
    }

    @Override
    public void display(GLAutoDrawable d) {
        GL2 gl = d.getGL().getGL2();
        gl.glClear(GL.GL_COLOR_BUFFER_BIT | GL.GL_DEPTH_BUFFER_BIT);
        gl.glLoadIdentity();
        // luz fija respecto a la camara (arriba a la izquierda)
        gl.glLightfv(GL2.GL_LIGHT0, GL2.GL_POSITION, new float[]{-0.4f, 0.6f, 1f, 0f}, 0);

        double ry = Math.toRadians(yaw), rp = Math.toRadians(pitch);
        double ex = distancia * Math.cos(rp) * Math.sin(ry);
        double ey = distancia * Math.sin(rp);
        double ez = distancia * Math.cos(rp) * Math.cos(ry);
        glu.gluLookAt(ex, ey, ez, 0, 0, 0, 0, 1, 0);

        dibujarEjes(gl, 3.2f);

        gl.glPushMatrix();
        gl.glTranslated(-1.8, 0, 0);
        dibujarMalla(gl, cubo, COLORES_CUBO);
        gl.glPopMatrix();

        gl.glPushMatrix();
        gl.glTranslated(1.8, 0, 0);
        dibujarMalla(gl, esfera, COLOR_ESFERA);
        gl.glPopMatrix();
    }

    private void dibujarMalla(GL2 gl, Malla m, float[][] colores) {
        if (verCaras) m.dibujarCaras(gl, colores);
        if (verAristas) m.dibujarAristas(gl, 0.95f, 0.95f, 0.95f);
        if (verVertices) m.dibujarVertices(gl, 1f, 0.85f, 0.1f);
    }

    private void dibujarEjes(GL2 gl, float l) {
        gl.glLineWidth(2f);
        gl.glBegin(GL.GL_LINES);
        gl.glColor3f(0.9f, 0.25f, 0.25f); gl.glVertex3f(-l, 0, 0); gl.glVertex3f(l, 0, 0);
        gl.glColor3f(0.3f, 0.85f, 0.3f);  gl.glVertex3f(0, -l, 0); gl.glVertex3f(0, l, 0);
        gl.glColor3f(0.35f, 0.55f, 1f);   gl.glVertex3f(0, 0, -l); gl.glVertex3f(0, 0, l);
        gl.glEnd();
        etiqueta(gl, "X", l + 0.15f, 0, 0, 0.9f, 0.25f, 0.25f);
        etiqueta(gl, "Y", 0, l + 0.15f, 0, 0.3f, 0.85f, 0.3f);
        etiqueta(gl, "Z", 0, 0, l + 0.15f, 0.35f, 0.55f, 1f);
    }

    private void etiqueta(GL2 gl, String t, float x, float y, float z, float r, float g, float b) {
        gl.glColor3f(r, g, b);
        gl.glRasterPos3f(x, y, z);
        glut.glutBitmapString(GLUT.BITMAP_HELVETICA_18, t);
    }

    @Override
    public void dispose(GLAutoDrawable d) { }

    // ------------------------------------------------------------------ raton
    @Override
    public void mousePressed(MouseEvent e) {
        ultimoX = e.getX();
        ultimoY = e.getY();
    }

    @Override
    public void mouseDragged(MouseEvent e) {
        yaw -= (e.getX() - ultimoX) * 0.5;
        pitch = Math.max(-85, Math.min(85, pitch + (e.getY() - ultimoY) * 0.5));
        ultimoX = e.getX();
        ultimoY = e.getY();
    }

    @Override
    public void mouseWheelMoved(MouseWheelEvent e) {
        distancia = Math.max(3, Math.min(30, distancia + e.getWheelRotation() * 0.5));
    }
}
