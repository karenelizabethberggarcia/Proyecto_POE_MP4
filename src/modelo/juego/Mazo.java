package modelo.juego;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import modelo.cartas.Carta;
import modelo.cartas.Pokemon;
import modelo.cartas.Tipo;

/**
 * Mazo de un jugador. Al crearlo se valida que cumpla las reglas del enunciado
 * (20 cartas, maximo 2 copias de cada una y al menos 6 Pokemon basicos).
 * Despues, durante la partida, va perdiendo cartas al robar.
 *
 * Estructura de datos: el mazo es una COLA (Deque). Siempre se roba la carta
 * del frente y las cartas que vuelven al mazo se ponen al fondo, que es justo
 * como funciona un mazo de cartas de verdad.
 */
public class Mazo {

    public static final int TAMANO = 20;
    public static final int MAX_COPIAS = 2;
    public static final int MIN_POKEMON = 6;
    private final String nombre;
    private final Deque<Carta> cartas;
    private final List<Tipo> tiposEnergia;

    public Mazo(String nombre, List<Carta> cartas) {
        List<String> errores = validar(cartas);
        if (!errores.isEmpty()) {
            throw new MazoInvalidoException("Mazo invalido (" + nombre + "): " + String.join(" ", errores));
        }
        this.nombre = nombre;
        this.cartas = new ArrayDeque<>(cartas);
        this.tiposEnergia = calcularTiposEnergia(cartas);
    }

    /** Cartas del mazo en orden (la primera es la que se roba), para solo leerlas. */
    public List<Carta> getCartas() {
        return Collections.unmodifiableList(new ArrayList<>(cartas));
    }

    private Mazo(String nombre, List<Carta> cartas, List<Tipo> tiposEnergia) {
        this.nombre = nombre;
        this.cartas = new ArrayDeque<>(cartas);
        this.tiposEnergia = new ArrayList<>(tiposEnergia);
    }

    public static Mazo restaurar(String nombre, List<Carta> cartas, List<Tipo> tiposEnergia) {
        return new Mazo(nombre, cartas, tiposEnergia);
    }

    /** Devuelve la lista de problemas del mazo; si esta vacia el mazo es valido. */
    public static List<String> validar(List<Carta> cartas) {
        List<String> errores = new ArrayList<>();

        if (cartas.size() != TAMANO) {
            errores.add("Debe tener exactamente " + TAMANO + " cartas y tiene " + cartas.size() + ".");
        }

        // Cuantas copias hay de cada carta (se cuenta por nombre)
        Map<String, Integer> copias = new HashMap<>();
        int pokemon = 0;
        for (Carta c : cartas) {
            String nombre = c.getNombre();
            if (copias.containsKey(nombre)) {
                copias.put(nombre, copias.get(nombre) + 1);
            } else {
                copias.put(nombre, 1);
            }
            if (c instanceof Pokemon && ((Pokemon) c).esBasico()) {
                pokemon++;
            }
        }
        for (String nombre : copias.keySet()) {
            if (copias.get(nombre) > MAX_COPIAS) {
                errores.add("Hay mas de " + MAX_COPIAS + " copias de " + nombre + ".");
            }
        }
        if (pokemon < MIN_POKEMON) {
            errores.add("Debe tener al menos " + MIN_POKEMON + " Pokemon basicos y tiene " + pokemon + ".");
        }
        return errores;
    }

    /**
     * La zona de energia genera los tipos que aparecen en los Pokemon del mazo.
     * Los incoloros no cuentan; si el mazo solo tuviera incoloros se usan todos los tipos.
     */
    private static List<Tipo> calcularTiposEnergia(List<Carta> cartas) {
        List<Tipo> tipos = new ArrayList<>();
        for (Carta c : cartas) {
            if (c instanceof Pokemon) {
                Tipo tipo = ((Pokemon) c).getTipo();
                if (tipo != Tipo.INCOLORO && !tipos.contains(tipo)) {
                    tipos.add(tipo);
                }
            }
        }
        if (tipos.isEmpty()) {
            tipos.add(Tipo.ELECTRICO);
            tipos.add(Tipo.FUEGO);
            tipos.add(Tipo.AGUA);
            tipos.add(Tipo.PSIQUICO);
        }
        return tipos;
    }

    public String getNombre() {
        return nombre;
    }

    public List<Tipo> getTiposEnergia() {
        return Collections.unmodifiableList(tiposEnergia);
    }

    /** Una cola no se puede barajar directamente: se pasa a lista, se baraja y se vuelve a llenar. */
    public void barajar() {
        List<Carta> temporal = new ArrayList<>(cartas);
        Collections.shuffle(temporal);
        cartas.clear();
        cartas.addAll(temporal);
    }

    /** Saca la carta del frente de la cola. Devuelve null si el mazo esta vacio. */
    public Carta robar() {
        return cartas.pollFirst();
    }

    public boolean estaVacio() {
        return cartas.isEmpty();
    }

    public int cantidad() {
        return cartas.size();
    }

    /** Las cartas que vuelven al mazo se ponen al fondo de la cola. */
    public void agregarTodas(List<Carta> nuevas) {
        cartas.addAll(nuevas);
    }

    /** Pokemon que quedan en el mazo (para la Poke Ball). */
    public List<Pokemon> getPokemonesBasicos() {
        List<Pokemon> resultado = new ArrayList<>();
        for (Carta c : cartas) {
            if (c instanceof Pokemon && ((Pokemon) c).esBasico()) {
                resultado.add((Pokemon) c);
            }
        }
        return resultado;
    }

    /** Saca una carta concreta del mazo. */
    public boolean extraer(Carta carta) {
        return cartas.remove(carta);
    }
}
