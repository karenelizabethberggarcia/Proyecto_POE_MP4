package modelo.juego;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import modelo.cartas.Carta;
import modelo.cartas.CartaDesconocidaException;
import modelo.cartas.CatalogoCartas;
import modelo.cartas.Pokemon;
import modelo.cartas.Tipo;

public class ArchivoCorruptoException extends RuntimeException {
    public ArchivoCorruptoException(String message) {
        super(message);
    }
}