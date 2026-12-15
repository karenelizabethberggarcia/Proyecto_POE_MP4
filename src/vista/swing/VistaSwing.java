package vista.swing;

import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.function.Supplier;
import javax.swing.JOptionPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

import vista.DatosVista.Configuracion;
import vista.DatosVista.TableroInfo;
import vista.VistaJuego;

//Vista grafica: implementa VistaJuego con la ventana de Swing.


public class VistaSwing implements VistaJuego {

    private static final String LINEA = "============================================================";

    private final VentanaPrincipal ventana;
    private final JTextArea areaRegistro;
    private String ultimaClave = "";

    // Aqui dejan los botones lo que eligio el jugador.
    private final BlockingQueue<Integer> respuesta = new ArrayBlockingQueue<>(1);
    private final BlockingQueue<Configuracion> configuracion = new ArrayBlockingQueue<>(1);
    private final BlockingQueue<Boolean> otraPartida = new ArrayBlockingQueue<>(1);

    public VistaSwing(VentanaPrincipal ventana, JTextArea areaRegistro) {
        this.ventana = ventana;
        this.areaRegistro = areaRegistro;
    }

    //------- Los botones de la ventana entregan aqui sus respuestas----------

    void configuracionElegida(Configuracion c) {
        configuracion.offer(c);
    }

    void otraPartidaElegida(boolean otra) {
        otraPartida.offer(otra);
    }

    //  ---------------- Metodos de la interfaz VistaJuego ---------------------

    @Override
    public boolean preguntarContinuarPartida() {
        String[] opciones = {"Nueva partida", "Continuar partida guardada"};
        int eleccion = enHiloGrafico(() -> JOptionPane.showOptionDialog(
                ventana, "Hay una partida guardada. ¿Que quieres hacer?", "Partida guardada",
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, opciones, opciones[1]));
        return eleccion == 1;
    }

    @Override
    public Configuracion pedirConfiguracion(List<String> nombresMazos, List<String> descripcionesMazos) {
        configuracion.clear();
        List<String> nombres = new ArrayList<>(nombresMazos);
        List<String> descripciones = new ArrayList<>(descripcionesMazos);
        enHiloGrafico(() -> {
            areaRegistro.setText("");
            ultimaClave = "";
            ventana.mostrarInicio(nombres, descripciones);
            return null;
        });
        return esperar(configuracion);
    }

    @Override
    public int elegirOpcion(String titulo, List<String> opciones) {
        respuesta.clear();
        List<String> copia = new ArrayList<>(opciones);
        // Los botones se crean en el hilo grafico...
        SwingUtilities.invokeLater(() -> ventana.getPanelTablero()
                .mostrarOpciones(titulo, copia, indice -> respuesta.offer(indice)));
        // ...y el hilo del controlador espera aqui hasta que el jugador pulse uno.
        return esperar(respuesta);
    }

    @Override
    public void mostrarMensaje(String mensaje) {
        agregarAlRegistro(mensaje);
    }

    @Override
    public void mostrarError(String mensaje) {
        enHiloGrafico(() -> {
            JOptionPane.showMessageDialog(ventana, mensaje, "Aviso", JOptionPane.ERROR_MESSAGE);
            return null;
        });
    }

    @Override
    public void esperarContinuar(String mensaje) {
        agregarAlRegistro("");
        agregarAlRegistro(mensaje);
        respuesta.clear();
        enHiloGrafico(() -> {
            ventana.mostrarTransicion(mensaje, () -> respuesta.offer(0));
            return null;
        });
        esperar(respuesta);
        enHiloGrafico(() -> {
            ventana.mostrarTablero();
            return null;
        });
    }

    @Override
    public void mostrarTablero(TableroInfo tablero) {
        String clave = tablero.turno() + ":" + tablero.actual().nombre();
        if (!clave.equals(ultimaClave)) {
            ultimaClave = clave;
            agregarAlRegistro(tablero.turno() == 0
                    ? "--- Preparacion: " + tablero.actual().nombre() + " ---"
                    : "--- Turno " + tablero.turno() + ": " + tablero.actual().nombre() + " ---");
        }
        // Se espera a que termine de dibujarse antes de seguir con la partida
        enHiloGrafico(() -> {
            ventana.getPanelTablero().actualizarVista(tablero);
            return null;
        });
    }

    @Override
    public void mostrarGanador(String nombreGanador, String motivo) {
        agregarAlRegistro("\n" + LINEA + "\n FIN DEL DUELO\n"
                + nombreGanador + " se convierte en el nuevo Maestro Pokemon!\n"
                + motivo + "\n" + LINEA);
        enHiloGrafico(() -> {
            ventana.mostrarFin(nombreGanador, motivo);
            return null;
        });
    }

    @Override
    public boolean preguntarOtraPartida() {
        otraPartida.clear();
        return esperar(otraPartida);
    }

    @Override
    public void cerrar() {
        System.exit(0);
    }

    // --------------- Apoyo con hilos ---------------------
    

    private <T> T esperar(BlockingQueue<T> cola) {
        try {
            return cola.take();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("La partida fue interrumpida.", e);
        }
    }

    private <T> T enHiloGrafico(Supplier<T> tarea) {
        if (SwingUtilities.isEventDispatchThread()) {
            return tarea.get();
        }
        Object[] resultado = new Object[1];
        try {
            SwingUtilities.invokeAndWait(() -> resultado[0] = tarea.get());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("La partida fue interrumpida.", e);
        } catch (InvocationTargetException e) {
            throw new IllegalStateException("Error en la ventana.", e.getCause());
        }
        @SuppressWarnings("unchecked")
        T valor = (T) resultado[0];
        return valor;
    }

    private void agregarAlRegistro(String texto) {
        SwingUtilities.invokeLater(() -> {
            areaRegistro.append(texto + "\n");
            areaRegistro.setCaretPosition(areaRegistro.getDocument().getLength());
        });
    }
}
