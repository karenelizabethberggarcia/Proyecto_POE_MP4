package modelo.cartas;

import java.util.List;

import modelo.juego.Jugador;

public class InvestigacionProfesor extends Soporte {

    private static final int CARTAS_A_ROBAR = 2;

    public InvestigacionProfesor() {
        super("Investigacion del Profesor", "Descarta tu mano actual y roba 2 cartas del mazo.");
    }

    @Override
    public boolean puedeActivarse(Jugador jugador) {
        return true;
    }

    @Override
    public String activar(Jugador jugador, List<Integer> respuestas) {
        int descartadas = jugador.getMano().size();
        jugador.descartarMano();
        int robadas = jugador.robarCartas(CARTAS_A_ROBAR);
        return jugador.getNombre() + " descarta " + descartadas
                + " carta(s) de su mano y roba " + robadas + ".";
    }
}
