package modelo.persistencia;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import modelo.cartas.Carta;
import modelo.cartas.CartaDesconocidaException;
import modelo.cartas.CatalogoCartas;
import modelo.cartas.Pokemon;
import modelo.cartas.Tipo;
import modelo.juego.ArchivoCorruptoException;
import modelo.juego.Campo;
import modelo.juego.Jugador;
import modelo.juego.Mazo;
import modelo.juego.Partida;

public class RepositorioPartidas {

    public static final String ENCABEZADO = "POKEMON_TCG_PARTIDA v1";

    // ======================================================
    //  Guardar
    // ======================================================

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

    // ======================================================
    //  Cargar
    // ======================================================

    public static Partida cargar(Path ruta) throws IOException, ArchivoCorruptoException {
        List<String> lineas = Files.readAllLines(ruta);
        if (lineas.isEmpty() || !lineas.get(0).trim().equals(ENCABEZADO)) {
            throw new ArchivoCorruptoException("No es un archivo de partida valido (falta el encabezado " + ENCABEZADO + ").");
        }

        // Cada seccion se guarda en un mapa clave -> valor
        Map<String, String> general = new HashMap<>();
        Map<String, String> datos1 = new HashMap<>();
        Map<String, String> datos2 = new HashMap<>();
        Map<String, String> seccion = general;

        for (int i = 1; i < lineas.size(); i++) {
            String linea = lineas.get(i).trim();
            if (linea.isEmpty()) {
                continue;
            }
            if (linea.equals("[JUGADOR1]")) {
                seccion = datos1;
                continue;
            }
            if (linea.equals("[JUGADOR2]")) {
                seccion = datos2;
                continue;
            }
            int igual = linea.indexOf('=');
            if (igual < 0) {
                throw new ArchivoCorruptoException("Linea " + (i + 1) + ": se esperaba clave=valor.");
            }
            seccion.put(linea.substring(0, igual).trim(), linea.substring(igual + 1).trim());
        }

        int turno = entero(general, "turno");
        int actual = entero(general, "actual");
        if (actual != 1 && actual != 2) {
            throw new ArchivoCorruptoException("El dato 'actual' debe ser 1 o 2.");
        }

        Jugador jugador1 = leerJugador(datos1, "JUGADOR1");
        Jugador jugador2 = leerJugador(datos2, "JUGADOR2");
        Partida partida = new Partida(jugador1, jugador2);
        partida.restaurarTurno(turno, actual == 1);
        return partida;
    }

    private static Jugador leerJugador(Map<String, String> d, String titulo) throws ArchivoCorruptoException {
        if (d.isEmpty()) {
            throw new ArchivoCorruptoException("Falta la seccion [" + titulo + "].");
        }
        List<Tipo> tipos = listaTipos(texto(d, "tiposEnergia"));
        if (tipos.isEmpty()) {
            throw new ArchivoCorruptoException("[" + titulo + "] no tiene tipos de energia.");
        }
        Mazo mazo = Mazo.restaurar(texto(d, "mazoNombre"), listaCartas(texto(d, "mazo")), tipos);
        Jugador jugador = new Jugador(texto(d, "nombre"), mazo);

        String zona = texto(d, "energiaZona");
        jugador.restaurarEstado(
                entero(d, "puntosPremio"),
                zona.isEmpty() ? null : tipo(zona),
                entero(d, "turnosJugados"),
                booleano(d, "soporteJugado"),
                booleano(d, "haRetirado"),
                entero(d, "reduccionRetirada"),
                listaCartas(texto(d, "mano")),
                listaCartas(texto(d, "descarte")));

        String activo = texto(d, "activo");
        if (activo.isEmpty()) {
            throw new ArchivoCorruptoException("[" + titulo + "] no tiene Pokemon activo.");
        }
        jugador.getCampo().colocarActivo(leerPokemon(activo));
        for (String texto : dividir(texto(d, "banco"), ";")) {
            if (!jugador.getCampo().agregarABanco(leerPokemon(texto))) {
                throw new ArchivoCorruptoException("[" + titulo + "] tiene mas de " + Campo.MAX_BANCO + " Pokemon en el banco.");
            }
        }
        return jugador;
    }

    private static Pokemon leerPokemon(String texto) throws ArchivoCorruptoException {
        String[] partes = texto.split("\\|", -1);
        if (partes.length != 5) {
            throw new ArchivoCorruptoException("Pokemon mal escrito: " + texto);
        }
        Pokemon pokemon = crearPokemon(partes[0].trim());
        int ps = numero(partes[1], "PS de " + pokemon.getNombre());
        if (ps < 1 || ps > pokemon.getPsMaximos()) {
            throw new ArchivoCorruptoException("PS invalidos para " + pokemon.getNombre() + ": " + ps);
        }
        List<Pokemon> etapas = new ArrayList<>();
        for (String nombre : dividir(partes[4], ",")) {
            etapas.add(crearPokemon(nombre));
        }
        pokemon.restaurarEstado(ps, listaTipos(partes[2]), numero(partes[3], "turno de colocacion"), etapas);
        return pokemon;
    }

    private static Pokemon crearPokemon(String nombre) throws ArchivoCorruptoException {
        Carta carta = crearCarta(nombre);
        if (!(carta instanceof Pokemon)) {
            throw new ArchivoCorruptoException(nombre + " no es un Pokemon.");
        }
        return (Pokemon) carta;
    }

    private static Carta crearCarta(String nombre) throws ArchivoCorruptoException {
        try {
            return CatalogoCartas.crear(nombre.trim());
        } catch (CartaDesconocidaException e) {
            throw new ArchivoCorruptoException(e.getMessage());
        }
    }

    private static List<Carta> listaCartas(String texto) throws ArchivoCorruptoException {
        List<Carta> cartas = new ArrayList<>();
        for (String nombre : dividir(texto, ",")) {
            cartas.add(crearCarta(nombre));
        }
        return cartas;
    }

    private static List<Tipo> listaTipos(String texto) throws ArchivoCorruptoException {
        List<Tipo> tipos = new ArrayList<>();
        for (String nombre : dividir(texto, ",")) {
            tipos.add(tipo(nombre));
        }
        return tipos;
    }

    private static Tipo tipo(String nombre) throws ArchivoCorruptoException {
        try {
            return Tipo.valueOf(nombre.trim());
        } catch (IllegalArgumentException e) {
            throw new ArchivoCorruptoException("Tipo de energia desconocido: " + nombre);
        }
    }

    private static List<String> dividir(String texto, String separador) {
        if (texto.isEmpty()) {
            return new ArrayList<>();
        }
        return Arrays.asList(texto.split(separador));
    }

    private static String texto(Map<String, String> datos, String clave) throws ArchivoCorruptoException {
        String valor = datos.get(clave);
        if (valor == null) {
            throw new ArchivoCorruptoException("Falta el dato '" + clave + "'.");
        }
        return valor;
    }

    private static int entero(Map<String, String> datos, String clave) throws ArchivoCorruptoException {
        return numero(texto(datos, clave), clave);
    }

    private static int numero(String texto, String que) throws ArchivoCorruptoException {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new ArchivoCorruptoException("'" + que + "' debe ser un numero entero.");
        }
    }

    private static boolean booleano(Map<String, String> datos, String clave) throws ArchivoCorruptoException {
        String valor = texto(datos, clave);
        if (valor.equals("true")) {
            return true;
        }
        if (valor.equals("false")) {
            return false;
        }
        throw new ArchivoCorruptoException("'" + clave + "' debe ser true o false.");
    }
}