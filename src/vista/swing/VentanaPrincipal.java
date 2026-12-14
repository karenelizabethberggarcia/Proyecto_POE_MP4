package vista.swing;

import java.awt.CardLayout;
import java.util.List;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JTextArea;

import vista.DatosVista.Configuracion;

/**
 * Ventana con las cuatro pantallas (inicio, transicion, tablero y fin).
 * No conoce el modelo ni el controlador: solo muestra paneles y le pasa a
 * VistaSwing lo que el jugador elige.
 */
public class VentanaPrincipal extends JFrame {

    // Contantes para evitar errores
    public static final String PANEL_INICIO = "INICIO";
    public static final String PANEL_TRANSICION = "TRANSICION";
    public static final String PANEL_TABLERO = "TABLERO";
    public static final String PANEL_FIN = "FIN";

    // Contenedores y Layouts
    private CardLayout cardLayout;
    private JPanel contenedor;

    // Estado y componentes de la ventana
    private JTextArea areaRegistro;
    private VistaSwing vista;

    // Paneles de cada pantalla
    private PanelInicio panelInicio;
    private PanelTransicion panelTransicion;
    private PanelTablero panelTablero;
    private PanelFin panelFin;

    public VentanaPrincipal() {
        // ventana
        setTitle("Pokemon TCG Pocket");
        setSize(1100, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // incializar componentes
        areaRegistro = new JTextArea();
        areaRegistro.setEditable(false);
        vista = new VistaSwing(this, areaRegistro);

        // layout y contenedor
        cardLayout = new CardLayout();
        contenedor = new JPanel(cardLayout);

        //instanciamos y registramos cada pantalla
        panelInicio = new PanelInicio(this);
        panelTransicion = new PanelTransicion(this);
        panelTablero = new PanelTablero(this, areaRegistro);
        panelFin = new PanelFin(this);

        contenedor.add(panelInicio, PANEL_INICIO);
        contenedor.add(panelTransicion, PANEL_TRANSICION);
        contenedor.add(panelTablero, PANEL_TABLERO);
        contenedor.add(panelFin, PANEL_FIN);

        add(contenedor);
    }

    // --- Cambio de pantalla (siempre en el hilo grafico) ---

    public void mostrarInicio(List<String> nombresMazos, List<String> descripcionesMazos) {
        panelTablero.reiniciar();
        panelInicio.cargarMazos(nombresMazos, descripcionesMazos);
        cardLayout.show(contenedor, PANEL_INICIO);
    }

    public void mostrarTransicion(String mensaje, Runnable alContinuar) {
        panelTablero.reiniciar();
        panelTransicion.mostrar(mensaje, alContinuar);
        cardLayout.show(contenedor, PANEL_TRANSICION);
    }

    public void mostrarTablero() {
        cardLayout.show(contenedor, PANEL_TABLERO);
    }

    public void mostrarFin(String nombreGanador, String motivo) {
        panelTablero.reiniciar();
        panelFin.mostrarResultados(nombreGanador, motivo);
        cardLayout.show(contenedor, PANEL_FIN);
    }

    // --- Lo que el jugador elige en los paneles se entrega a la vista ---

    public void enviarConfiguracion(Configuracion configuracion) {
        vista.configuracionElegida(configuracion);
    }

    public void responderOtraPartida(boolean otraPartida) {
        vista.otraPartidaElegida(otraPartida);
    }

    // --- Getters ---

    public VistaSwing getVista() {
        return vista;
    }

    public PanelTablero getPanelTablero() {
        return panelTablero;
    }
}
