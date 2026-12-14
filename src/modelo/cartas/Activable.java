package modelo.cartas;

import java.util.List;
import modelo.juego.Jugador;

/**
 * Cartas con un efecto que se activa durante el turno (las de entrenador).
 */
public interface Activable {

    /** Indica si ahora mismo el efecto tendria algun objetivo valido. */
    boolean puedeActivarse(Jugador jugador);

    List<Pregunta> getPreguntas(Jugador jugador);

    /** Aplica el efecto de la carta. Se llama despues de sacarla de la mano. */
    String activar(Jugador jugador, List<Integer> respuestas);
}
