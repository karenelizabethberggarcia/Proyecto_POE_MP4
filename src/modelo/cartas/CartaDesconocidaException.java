package modelo.cartas;

public class CartaDesconocidaException extends RuntimeException {

    public CartaDesconocidaException(String mensaje) {
        super(mensaje);
    }
}
