package modelo.cartas;

import java.util.List;

import modelo.juego.Jugador;

public abstract class Entrenador extends Carta implements Activable {

    private final String descripcion;

    protected Entrenador(String nombre, String descripcion) {
        super(nombre);
        this.descripcion = descripcion;
    }

    @Override
    public String getDescripcion() {
        return descripcion;
    }

    public abstract boolean esSoporte();

    @Override
    public List<Pregunta> getPreguntas(Jugador jugador) {
        return List.of();
    }

    protected static int respuesta(List<Integer> respuestas, int i, int max) {
        if (respuestas == null || i >= respuestas.size()) {
            throw new IllegalArgumentException("Falta la respuesta " + (i + 1));
        }
        int valor = respuestas.get(i);
        if (valor < 0 || valor >= max) {
            throw new IllegalArgumentException("Respuesta fuera de rango: " + valor);
        }
        return valor;
    }
}
