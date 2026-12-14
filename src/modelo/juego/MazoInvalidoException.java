package modelo.juego;

public class MazoInvalidoException extends RuntimeException {
    public MazoInvalidoException(String message) {
        super(message);
    }
}