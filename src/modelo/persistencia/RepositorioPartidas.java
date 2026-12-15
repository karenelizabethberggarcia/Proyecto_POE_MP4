package modelo.persistencia;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import modelo.cartas.Carta;
import modelo.cartas.Pokemon;
import modelo.cartas.Tipo;
import modelo.juego.Jugador;
import modelo.juego.Partida;

public class RepositorioPartidas {

    public static final String ENCABEZADO = "POKEMON_TCG_PARTIDA v1";

    public static void guardar(Partida partida, Path ruta) throws IOException {
        List<String> lineas = new ArrayList<>();
        lineas.add(ENCABEZADO);
        lineas.add("turno=" + partida.getNumeroTurno());
        lineas.add("actual=" + (partida.getActual() == partida.getJugador1() ? 1 : 2));
        escribirJugador(lineas, "[JUGADOR1]", partida.getJugador1());
        escribirJugador(lineas, "[JUGADOR2]", partida.getJugador2());

        Path carpeta = ruta.getParent();
        if (carpeta != null) {
            Files.createDirectories(carpeta);
        }
        Files.write(ruta, lineas);
    }

    private static void escribirJugador(List<String> lineas, String titulo, Jugador j) {
        lineas.add(titulo);
        lineas.add("nombre=" + j.getNombre());
        lineas.add("mazoNombre=" + j.getMazo().getNombre());
        lineas.add("tiposEnergia=" + tipos(j.getMazo().getTiposEnergia()));
        lineas.add("puntosPremio=" + j.getPuntosPremio());
        lineas.add("energiaZona=" + (j.getEnergiaZona() == null ? "" : j.getEnergiaZona().name()));
        lineas.add("turnosJugados=" + j.getTurnosJugados());
        lineas.add("soporteJugado=" + j.haJugadoSoporte());
        lineas.add("haRetirado=" + j.haRetirado());
        lineas.add("reduccionRetirada=" + j.getReduccionRetirada());
        lineas.add("mazo=" + cartas(j.getMazo().getCartas()));
        lineas.add("mano=" + cartas(j.getMano()));
        lineas.add("descarte=" + cartas(j.getDescarte()));
        lineas.add("activo=" + pokemon(j.getCampo().getActivo()));
        lineas.add("banco=" + banco(j.getCampo().getBanco()));
    }

    private static String cartas(List<Carta> lista) {
        List<String> nombres = new ArrayList<>();
        for (Carta c : lista) {
            nombres.add(c.getNombre());
        }
        return String.join(",", nombres);
    }

    private static String tipos(List<Tipo> lista) {
        List<String> nombres = new ArrayList<>();
        for (Tipo t : lista) {
            nombres.add(t.name());
        }
        return String.join(",", nombres);
    }

    private static String pokemon(Pokemon p) {
        if (p == null) {
            return "";
        }
        List<String> etapas = new ArrayList<>();
        for (Pokemon anterior : p.getEtapasAnteriores()) {
            etapas.add(anterior.getNombre());
        }
        return p.getNombre() + "|" + p.getPsActuales() + "|" + tipos(p.getEnergias())
                + "|" + p.getTurnoColocacion() + "|" + String.join(",", etapas);
    }

    private static String banco(List<Pokemon> lista) {
        List<String> partes = new ArrayList<>();
        for (Pokemon p : lista) {
            partes.add(pokemon(p));
        }
        return String.join(";", partes);
    }
}