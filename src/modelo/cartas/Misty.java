package modelo.cartas;

import java.util.ArrayList;
import java.util.List;

import modelo.juego.Jugador;

public class Misty extends Soporte {

    private static final int MAX_ENERGIAS = 3;

    public Misty() {
        super("Misty", "Adjunta hasta 3 energia A a uno de tus Pokemon de Agua.");
    }

    @Override
    public boolean puedeActivarse(Jugador jugador) {
        return !pokemonDeAgua(jugador).isEmpty();
    }

    @Override
    public List<Pregunta> getPreguntas(Jugador jugador) {
        List<String> destinos = new ArrayList<>();
        for (Pokemon p : pokemonDeAgua(jugador)) {
            destinos.add(p.getResumen());
        }
        List<String> cantidades = new ArrayList<>();
        for (int i = 1; i <= MAX_ENERGIAS; i++) {
            cantidades.add(i + " energia(s) " + Tipo.AGUA.getSimbolo());
        }
        List<Pregunta> preguntas = new ArrayList<>();
        preguntas.add(new Pregunta("Misty: ¿a que Pokemon de Agua le adjuntas energia?", destinos));
        preguntas.add(new Pregunta("¿Cuantas energias adjuntas? (hasta 3)", cantidades));
        return preguntas;
    }

    @Override
    public String activar(Jugador jugador, List<Integer> respuestas) {
        List<Pokemon> aguas = pokemonDeAgua(jugador);
        Pokemon destino = aguas.get(respuesta(respuestas, 0, aguas.size()));
        int cantidad = respuesta(respuestas, 1, MAX_ENERGIAS) + 1;

        for (int i = 0; i < cantidad; i++) {
            destino.adjuntarEnergia(Tipo.AGUA);
        }
        return "Misty adjunta " + cantidad + " energia(s) " + Tipo.AGUA.getSimbolo()
                + " a " + destino.getNombre() + ".";
    }

    private List<Pokemon> pokemonDeAgua(Jugador jugador) {
        List<Pokemon> resultado = new ArrayList<>();
        for (Pokemon p : jugador.getCampo().getTodos()) {
            if (p.getTipo() == Tipo.AGUA) {
                resultado.add(p);
            }
        }
        return resultado;
    }
}
