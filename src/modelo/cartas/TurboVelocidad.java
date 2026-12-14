package modelo.cartas;

import java.util.List;

import modelo.juego.Jugador;

public class TurboVelocidad extends Objeto {

    private static final int REDUCCION = 1;

    public TurboVelocidad() {
        super("Turbo Velocidad", "Reduce en 1 el costo de retirada del Pokemon activo este turno.");
    }

    @Override
    public boolean puedeActivarse(Jugador jugador) {
        return jugador.getCampo().getActivo() != null;
    }

    @Override
    public String activar(Jugador jugador, List<Integer> respuestas) {
        jugador.reducirCostoRetirada(REDUCCION);
        Pokemon activo = jugador.getCampo().getActivo();
        return "Este turno retirar a " + activo.getNombre() + " cuesta "
                + jugador.getCostoRetiradaActual() + " energia(s).";
    }
}
