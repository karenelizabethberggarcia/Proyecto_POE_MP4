import java.awt.GraphicsEnvironment;
import java.io.PrintStream;
import java.lang.reflect.InvocationTargetException;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

import controlador.ControladorJuego;
import vista.consola.VistaConsola;
import vista.swing.VentanaPrincipal;


public class Main {

    private static final String VENTANA = "ventana";
    private static final String CONSOLA = "consola";

    public static void main(String[] args) {
        String modo = args.length > 0 ? args[0].toLowerCase() : preguntarModo();

        if (modo.equals(CONSOLA)) {
            jugarPorConsola();
        } else {
            SwingUtilities.invokeLater(Main::abrirVentana);
        }
    }

    /** Muestra una ventanita para elegir la vista. Sin pantalla disponible, usa la consola. */
    private static String preguntarModo() {
        if (GraphicsEnvironment.isHeadless()) {
            return CONSOLA;
        }
        int[] eleccion = {-1};
        try {
            SwingUtilities.invokeAndWait(() -> eleccion[0] = JOptionPane.showOptionDialog(
                    null,
                    "Como quieres jugar?",
                    "Pokemon TCG Pocket",
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    new String[] {"Ventana", "Consola"},
                    "Ventana"));
        } catch (InterruptedException | InvocationTargetException e) {
            return VENTANA;
        }
        if (eleccion[0] == -1) {   // cerro la ventanita sin elegir
            System.exit(0);
        }
        return eleccion[0] == 1 ? CONSOLA : VENTANA;
    }

    private static void jugarPorConsola() {
        VistaConsola vista = new VistaConsola(
                new Scanner(System.in, StandardCharsets.UTF_8),
                new PrintStream(System.out, true, StandardCharsets.UTF_8));
        new ControladorJuego(vista).iniciar();
    }

    private static void abrirVentana() {
        VentanaPrincipal ventana = new VentanaPrincipal();
        ventana.setVisible(true);

        // El controlador espera respuestas del jugador, asi que corre en su propio
        // hilo para no congelar la ventana.
        ControladorJuego controlador = new ControladorJuego(ventana.getVista());
        Thread hilo = new Thread(controlador::iniciar, "hilo-partida");
        hilo.setDaemon(true);
        hilo.start();
    }
}