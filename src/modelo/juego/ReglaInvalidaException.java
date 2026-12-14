package modelo.juego;

/*
Se lanza cuando se intenta una accion que las reglas del juego no permiten.
El mensaje esta pensado para mostrarse tal cual al jugador.
*/
public class ReglaInvalidaException extends RuntimeException {

    public ReglaInvalidaException(String mensaje) {
        super(mensaje);
    }
}
