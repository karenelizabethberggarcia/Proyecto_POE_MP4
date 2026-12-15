package modelo.persistencia;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import modelo.cartas.CartaDesconocidaException;
import modelo.cartas.CatalogoCartas;
import modelo.juego.ArchivoCorruptoException;
import modelo.juego.Campo;
import modelo.juego.Jugador;
import modelo.juego.Mazo;
import modelo.juego.Partida;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import modelo.cartas.Carta;
import modelo.cartas.CartaDesconocidaException;
import modelo.cartas.CatalogoCartas;
import modelo.juego.ArchivoCorruptoException;
import modelo.juego.Mazo;

public class RepositorioMazos {

    public static void guardar(Mazo mazo, Path ruta) throws IOException {
        // Cuenta cuántas copias hay de cada carta, conservando el orden
        Map<String, Integer> copias = new LinkedHashMap<>();
        for (Carta c : mazo.getCartas()) {
            copias.merge(c.getNombre(), 1, Integer::sum);
        }

        List<String> lineas = new ArrayList<>();
        lineas.add(mazo.getNombre());
        for (Map.Entry<String, Integer> e : copias.entrySet()) {
            lineas.add(e.getKey() + ";" + e.getValue());
        }
        Files.write(ruta, lineas);
    }

    public static Mazo cargar(Path ruta) throws IOException, ArchivoCorruptoException {
        List<String> lineas = Files.readAllLines(ruta);
        if (lineas.isEmpty()) {
            throw new ArchivoCorruptoException("El archivo esta vacio.");
        }

        String nombre = lineas.get(0).trim();
        List<Carta> cartas = new ArrayList<>();

        for (int i = 1; i < lineas.size(); i++) {
            String linea = lineas.get(i).trim();
            if (linea.isEmpty()) {
                continue;
            }
            String[] partes = linea.split(";");
            if (partes.length != 2) {
                throw new ArchivoCorruptoException("Linea " + (i + 1) + ": formato incorrecto, se esperaba nombre;cantidad.");
            }
            int cantidad;
            try {
                cantidad = Integer.parseInt(partes[1].trim());
            } catch (NumberFormatException e) {
                throw new ArchivoCorruptoException("Linea " + (i + 1) + ": la cantidad no es un numero.");
            }
            if (cantidad <= 0) {
                throw new ArchivoCorruptoException("Linea " + (i + 1) + ": la cantidad debe ser mayor que 0.");
            }
            try {
                for (int k = 0; k < cantidad; k++) {
                    cartas.add(CatalogoCartas.crear(partes[0].trim()));
                }
            } catch (CartaDesconocidaException e) {
                throw new ArchivoCorruptoException("Linea " + (i + 1) + ": " + e.getMessage());
            }
        }
        return new Mazo(nombre, cartas);
    }

}