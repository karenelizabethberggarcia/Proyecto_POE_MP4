package vista;

import java.util.List;
import vista.DatosVista.Configuracion;
import vista.DatosVista.TableroInfo;

public interface VistaJuego {

    Configuracion pedirConfiguracion(List<String> nombresMazos, List<String> descripcionesMazos);

    void mostrarTablero(TableroInfo tablero);

    void mostrarMensaje(String mensaje);

    void mostrarError(String mensaje);

    int elegirOpcion(String titulo, List<String> opciones);

    void esperarContinuar(String mensaje);

    void mostrarGanador(String nombreGanador, String motivo);

    boolean preguntarOtraPartida();

    void cerrar();
}