package vista.consola;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

import vista.DatosVista.Configuracion;
import vista.DatosVista.EnergiaInfo;
import vista.DatosVista.JugadorInfo;
import vista.DatosVista.PokemonInfo;
import vista.DatosVista.TableroInfo;
import vista.VistaJuego;

// Vista por consola 
public class VistaConsola implements VistaJuego {

    private static final String LINEA = "============================================================";
    private static final int ANCHO_BARRA = 10;

    private final Scanner entrada;
    private final PrintStream salida;

    public VistaConsola(Scanner entrada, PrintStream salida) {
        this.entrada = entrada;
        this.salida = salida;
    }

    // ------------------- Configuracion inicial ---------------------

    @Override
    public Configuracion pedirConfiguracion(List<String> nombresMazos, List<String> descripcionesMazos) {
        salida.println(LINEA);
        salida.println("  POKEMON TCG POCKET");
        salida.println(LINEA);

        String nombre1 = pedirNombre("Entrenador 1");
        String nombre2 = pedirNombre("Entrenador 2");

        List<String> opciones = new ArrayList<>();
        for (int i = 0; i < nombresMazos.size(); i++) {
            opciones.add(nombresMazos.get(i) + " - " + descripcionesMazos.get(i));
        }
        int mazo1 = elegirOpcion(nombre1 + ", elige tu mazo:", opciones);
        int mazo2 = elegirOpcion(nombre2 + ", elige tu mazo:", opciones);
        return new Configuracion(nombre1, nombre2, mazo1, mazo2);
    }

    private String pedirNombre(String nombrePorDefecto) {
        salida.print("Nombre del entrenador (ENTER para \"" + nombrePorDefecto + "\"): ");
        salida.flush();
        String texto = leerLinea().trim();
        return texto.isEmpty() ? nombrePorDefecto : texto;
    }

    // ----------------- Interaccion durante la partida ---------------------

    @Override
    public int elegirOpcion(String titulo, List<String> opciones) {
        while (true) {
            salida.println(LINEA);
            salida.println(titulo);
            for (int i = 0; i < opciones.size(); i++) {
                salida.println((i + 1) + ". " + opciones.get(i));
            }
            salida.println(LINEA);
            salida.print("Opcion: ");
            salida.flush();

            String texto = leerLinea().trim();
            try {
                int numero = Integer.parseInt(texto);
                if (numero >= 1 && numero <= opciones.size()) {
                    return numero - 1;
                }
            } catch (NumberFormatException e) {
                // cae al mensaje de abajo
            }
            salida.println("Opcion no valida, escribe un numero entre 1 y " + opciones.size() + ".");
        }
    }

    @Override
    public void mostrarMensaje(String mensaje) {
        salida.println(mensaje);
    }

    @Override
    public void mostrarError(String mensaje) {
        salida.println("[!] " + mensaje);
    }

    @Override
    public void esperarContinuar(String mensaje) {
        salida.println();
        salida.print(mensaje + " Presiona ENTER para continuar...");
        salida.flush();
        leerLinea();
    }

    @Override
    public void mostrarGanador(String nombreGanador, String motivo) {
        salida.println();
        salida.println(LINEA);
        salida.println(" !FIN DEL DUELO!");
        salida.println("!" + nombreGanador + " se convierte en el nuevo Maestro Pokemon!");
        salida.println(motivo);
        salida.println(LINEA);
    }

    @Override
    public boolean preguntarOtraPartida() {
        List<String> opciones = List.of("Si, otra partida", "No, salir");
        return elegirOpcion("Quieren jugar otra partida?", opciones) == 0;
    }

    @Override
    public boolean preguntarContinuarPartida() {
        List<String> opciones = List.of("Nueva partida", "Continuar partida guardada");
        return elegirOpcion("Hay una partida guardada. ¿Que quieres hacer?", opciones) == 1;
    }

    @Override
    public void cerrar() {
        salida.println("Hasta la proxima!");
    }

    //  ------------------ Dibujo del tablero ---------------------

    @Override
    public void mostrarTablero(TableroInfo tablero) {
        JugadorInfo actual = tablero.actual();
        JugadorInfo rival = tablero.rival();
        boolean preparacion = tablero.turno() == 0;

        salida.println();
        salida.println(LINEA);
        salida.println(preparacion
                ? "PREPARACION - " + actual.nombre() + " arma su campo"
                : "TURNO " + tablero.turno() + " - " + actual.nombre());
        salida.println(LINEA);

        if (preparacion) {
            // El rival no debe ver lo que se coloca en secreto
            salida.println("RIVAL (" + rival.nombre() + "): su campo no se muestra durante la preparacion");
        } else {
            imprimirCampo("RIVAL (" + rival.nombre() + ")", rival);
            salida.println("Puntos de premio rival: " + rival.puntosPremio() + "/" + rival.puntosParaGanar());
        }
        salida.println();

        imprimirCampo("TU CAMPO (" + actual.nombre() + ")", actual);
        salida.println("Puntos de premio propios: " + actual.puntosPremio() + "/" + actual.puntosParaGanar());
        salida.println();

        EnergiaInfo zona = actual.energiaZona();
        if (preparacion) {
            salida.println("Zona de energia: aun no hay (la recibes desde tu primer turno)");
        } else if (zona == null) {
            salida.println("Zona de energia: vacia (ya usaste la de este turno)");
        } else {
            salida.println("Zona de energia: " + zona.simbolo() + " (disponible)");
        }

        salida.println("Mazo: " + actual.cartasMazo() + " cartas   |   Descarte: " + actual.cartasDescarte()
                + (actual.ultimaDescartada() == null ? "" : " (arriba: " + actual.ultimaDescartada() + ")"));
        salida.println("Tu mano (" + actual.mano().size() + " cartas):");
        for (int i = 0; i < actual.mano().size(); i++) {
            salida.println((i + 1) + ". " + actual.mano().get(i).nombre());
        }
    }

    private void imprimirCampo(String titulo, JugadorInfo jugador) {
        PokemonInfo activo = jugador.activo();
        if (activo == null) {
            salida.println(titulo + "  (sin Pokemon activo)");
        } else {
            salida.println(titulo + "  PS: " + barraDeVida(activo) + " " + activo.ps() + "/" + activo.psMaximos());
            salida.println("[Activo] " + activo.nombre() + "   Energia adjunta: " + energiasComoTexto(activo));
        }

        if (jugador.banco().isEmpty()) {
            salida.println("[Banco] (vacio)");
        } else {
            List<String> textos = new ArrayList<>();
            for (PokemonInfo p : jugador.banco()) {
                textos.add(p.nombre() + " (" + p.ps() + " PS)");
            }
            salida.println("[Banco] " + String.join("   ", textos));
        }
    }

    private String barraDeVida(PokemonInfo pokemon) {
        int llenos = (int) Math.ceil((double) pokemon.ps() * ANCHO_BARRA / pokemon.psMaximos());
        return "#".repeat(llenos) + ".".repeat(ANCHO_BARRA - llenos);
    }

    private String energiasComoTexto(PokemonInfo pokemon) {
        if (pokemon.energias().isEmpty()) {
            return "ninguna";
        }
        StringBuilder texto = new StringBuilder();
        for (EnergiaInfo e : pokemon.energias()) {
            texto.append(e.simbolo());
        }
        return texto.toString();
    }

    //  -------------- Lectura segura ---------------------

    /** Si se cierra la entrada (Ctrl+D / Ctrl+Z) termina el programa en vez de ciclar. */
    private String leerLinea() {
        try {
            return entrada.nextLine();
        } catch (NoSuchElementException e) {
            salida.println();
            salida.println("Se cerro la entrada de datos, el duelo se cancela.");
            System.exit(0);
            return "";
        }
    }
}