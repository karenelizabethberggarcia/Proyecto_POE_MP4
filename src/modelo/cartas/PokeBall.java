package modelo.cartas;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import modelo.juego.Jugador;

public class PokeBall extends Objeto {

    public PokeBall() {
        super("Poke Ball", "Busca en tu mazo 1 Pokemon basico y ponlo en tu mano.");
    }

    @Override
    public boolean puedeActivarse(Jugador jugador) {
        return !jugador.getMazo().getPokemonesBasicos().isEmpty();
    }

    @Override
    public List<Pregunta> getPreguntas(Jugador jugador) {
        List<String> opciones = new ArrayList<>();
        for (Pokemon p : candidatos(jugador)) {
            opciones.add(p.getResumen());
        }
        List<Pregunta> preguntas = new ArrayList<>();
        preguntas.add(new Pregunta("Poke Ball: ¿que Pokemon buscas en tu mazo?", opciones));
        return preguntas;
    }

    @Override
    public String activar(Jugador jugador, List<Integer> respuestas) {
        List<Pokemon> candidatos = candidatos(jugador);
        Pokemon elegido = candidatos.get(respuesta(respuestas, 0, candidatos.size()));

        jugador.getMazo().extraer(elegido);
        jugador.agregarAMano(elegido);
        jugador.getMazo().barajar();
        return jugador.getNombre() + " pone a " + elegido.getNombre()
                + " en su mano y baraja el mazo.";
    }

    /** Si hay copias repetidas en el mazo solo se ofrece una de cada nombre. */
    private List<Pokemon> candidatos(Jugador jugador) {
        List<Pokemon> candidatos = new ArrayList<>();
        Set<String> nombresVistos = new HashSet<>();
        for (Pokemon p : jugador.getMazo().getPokemonesBasicos()) {
            if (nombresVistos.add(p.getNombre())) {
                candidatos.add(p);
            }
        }
        return candidatos;
    }
}
