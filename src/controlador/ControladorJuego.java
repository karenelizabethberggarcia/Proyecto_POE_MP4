package controlador;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import modelo.cartas.Ataque;
import modelo.cartas.Carta;
import modelo.cartas.CartaDesconocidaException;
import modelo.cartas.Entrenador;
import modelo.cartas.Pokemon;
import modelo.cartas.PokemonEvolucion;
import modelo.cartas.Pregunta;
import modelo.cartas.Tipo;
import modelo.juego.ArchivoCorruptoException;
import modelo.juego.Campo;
import modelo.juego.Jugador;
import modelo.juego.Mazo;
import modelo.juego.MazoInvalidoException;
import modelo.juego.MazosPredefinidos;
import modelo.juego.Partida;
import modelo.juego.ReglaInvalidaException;
import modelo.persistencia.RepositorioMazos;
import modelo.persistencia.RepositorioPartidas;
import vista.DatosVista.Configuracion;
import vista.VistaJuego;
import modelo.cartas.CartaDesconocidaException;

/*
Controlador.
- Pide a la vista lo que el usuario quiere hacer (solo conoce la interfaz VistaJuego).
- Valida la accion con las consultas del modelo y, si es valida, se la pasa al modelo.
- Despues le pide a la vista que se redibuje con el nuevo estado.
Es el unico que modifica el modelo y funciona igual con cualquier vista.
*/
public class ControladorJuego {

    private static final Path RUTA_PARTIDA = Path.of("datos", "partidas", "partida.txt");
    private static final Path CARPETA_MAZOS = Path.of("datos", "mazos");

    private static final String[] OPCIONES_TURNO = {
        "Adjuntar energia de zona",
        "Jugar carta de entrenador",
        "Colocar Pokemon en banco",
        "Evolucionar Pokemon",
        "Retirar Pokemon activo",
        "Atacar",
        "Pasar turno",
        "Guardar partida"
    };

    private final VistaJuego vista;
    private final List<String> menuTurno = new ArrayList<>();
    private final List<Path> mazosArchivo = new ArrayList<>();
    private final List<String> nombresMazos = new ArrayList<>();
    private final List<String> descripcionesMazos = new ArrayList<>();
    private Partida partida;

    public ControladorJuego(VistaJuego vista) {
        this.vista = vista;
        for (String opcion : OPCIONES_TURNO) {
            menuTurno.add(opcion);
        }
    }

    // ======================================================
    //  Flujo general
    // ======================================================

    /** Bucle principal del programa: configurar o continuar, jugar un duelo y repetir si quieren. */
    public void iniciar() {
        try {
            while (true) {
                try {
                    if (Files.exists(RUTA_PARTIDA) && quiereContinuar()) {
                        cargarYContinuar();
                    } else {
                        jugarPartida(pedirConfiguracionValida());
                    }
                } catch (MazoInvalidoException | CartaDesconocidaException | ArchivoCorruptoException e) {
                    vista.mostrarError(e.getMessage());
                    continue;
                } catch (NoSuchFileException e) {
                    vista.mostrarError("No se encontro el archivo: " + e.getMessage());
                    continue;
                } catch (IOException e) {
                    vista.mostrarError("No se pudo leer el archivo: " + e.getMessage());
                    continue;
                }
                if (!vista.preguntarOtraPartida()) {
                    break;
                }
            }
        } finally {
            vista.cerrar();
        }
    }

    private boolean quiereContinuar() {
    return vista.preguntarContinuarPartida();
    }

    private void cargarYContinuar() throws IOException, ArchivoCorruptoException {
        partida = RepositorioPartidas.cargar(RUTA_PARTIDA);
        vista.esperarContinuar("Partida cargada. Continua el turno de " + partida.getActual().getNombre() + ".");
        menuDelTurno();      // retoma el turno donde se guardo
        jugarHastaElFinal(); // y sigue como siempre
    }

    private void jugarHastaElFinal() {
        while (!partida.hayGanador()) {
            jugarTurno();
        }
        vista.mostrarGanador(partida.getGanador().getNombre(), partida.getMotivoVictoria());
    }

    private void guardarPartida() {
        try {
            RepositorioPartidas.guardar(partida, RUTA_PARTIDA);
            vista.mostrarMensaje("Partida guardada en " + RUTA_PARTIDA + ".");
        } catch (IOException e) {
            vista.mostrarError("No se pudo guardar la partida: " + e.getMessage());
        }
    }

    // ======================================================
    //  Configuracion y mazos
    // ======================================================

    /** Arma la lista de mazos: los predefinidos y los que haya en datos/mazos. */
    private void cargarOpcionesMazos() {
        mazosArchivo.clear();
        nombresMazos.clear();
        descripcionesMazos.clear();

        for (int i = 0; i < MazosPredefinidos.cantidad(); i++) {
            nombresMazos.add(MazosPredefinidos.getNombre(i));
            descripcionesMazos.add(MazosPredefinidos.getDescripcion(i));
        }

        if (!Files.isDirectory(CARPETA_MAZOS)) {
            return;
        }
        try (DirectoryStream<Path> archivos = Files.newDirectoryStream(CARPETA_MAZOS, "*.txt")) {
            for (Path ruta : archivos) {
                try {
                    Mazo mazo = RepositorioMazos.cargar(ruta);
                    mazosArchivo.add(ruta);
                    nombresMazos.add(mazo.getNombre());
                    descripcionesMazos.add("Cargado desde " + ruta.getFileName());
                } catch (IOException | ArchivoCorruptoException | MazoInvalidoException e) {
                    vista.mostrarError("No se pudo cargar " + ruta.getFileName() + ": " + e.getMessage());
                }
            }
        } catch (IOException e) {
            vista.mostrarError("No se pudo leer la carpeta de mazos: " + e.getMessage());
        }
    }

    private Configuracion pedirConfiguracionValida() {
        cargarOpcionesMazos();
            System.out.println("MAZOS DISPONIBLES: " + nombresMazos);
        while (true) {
            Configuracion c = vista.pedirConfiguracion(
                    new ArrayList<>(nombresMazos), new ArrayList<>(descripcionesMazos));
            String error = errorConfiguracion(c);
            if (error == null) {
                return c;
            }
            vista.mostrarError(error);
        }
    }

    private String errorConfiguracion(Configuracion c) {
        if (c.nombre1() == null || c.nombre1().trim().isEmpty()
                || c.nombre2() == null || c.nombre2().trim().isEmpty()) {
            return "Cada entrenador debe tener un nombre.";
        }
        if (c.mazo1() < 0 || c.mazo1() >= nombresMazos.size()
                || c.mazo2() < 0 || c.mazo2() >= nombresMazos.size()) {
            return "Hay que elegir un mazo valido para cada entrenador.";
        }
        return null;
    }

    /** Crea el mazo elegido: uno predefinido o uno leido de archivo. */
    private Mazo crearMazo(int indice) throws IOException, ArchivoCorruptoException {
        if (indice < MazosPredefinidos.cantidad()) {
            return MazosPredefinidos.crear(indice);
        }
        return RepositorioMazos.cargar(mazosArchivo.get(indice - MazosPredefinidos.cantidad()));
    }

    private void jugarPartida(Configuracion c) throws IOException, ArchivoCorruptoException {
        Jugador jugador1 = new Jugador(c.nombre1().trim(), crearMazo(c.mazo1()));
        Jugador jugador2 = new Jugador(c.nombre2().trim(), crearMazo(c.mazo2()));
        partida = new Partida(jugador1, jugador2);

        mostrarMensajes(partida.repartirManosIniciales());
        Jugador primero = partida.sortearPrimerJugador();
        vista.mostrarMensaje("Se lanza una moneda... !" + primero.getNombre() + " empieza el duelo!");

        prepararCampo(partida.getActual(), partida.getRival());
        prepararCampo(partida.getRival(), partida.getActual());

        jugarHastaElFinal();
    }

    // ======================================================
    //  Preparacion
    // ======================================================

    /** El jugador elige su Pokemon activo y, si quiere, hasta 2 en el banco. */
    private void prepararCampo(Jugador jugador, Jugador otro) {
        vista.esperarContinuar("Preparacion del campo de " + jugador.getNombre() + ".");
        vista.mostrarMensaje("Tu mano: " + nombresDeCartas(jugador.getMano()));
        mostrarTablero(0, jugador, otro);

        List<Pokemon> disponibles = jugador.getBasicosMano();
        int eleccion = vista.elegirOpcion(jugador.getNombre() + ", elige tu Pokemon activo:",
                resumenes(disponibles));
        partida.colocarActivoInicial(jugador, disponibles.get(eleccion));
        mostrarTablero(0, jugador, otro);

        while (!jugador.getCampo().bancoLleno()) {
            List<Pokemon> restantes = jugador.getBasicosMano();
            if (restantes.isEmpty()) {
                break;
            }
            List<String> opciones = resumenes(restantes);
            opciones.add("No colocar mas Pokemon");
            int opcion = vista.elegirOpcion("¿Quieres poner un Pokemon en el banco?", opciones);
            if (opcion == restantes.size()) {
                break;
            }
            partida.colocarBancoInicial(jugador, restantes.get(opcion));
            mostrarTablero(0, jugador, otro);
        }
    }

    // ======================================================
    //  Turnos
    // ======================================================

    private void jugarTurno() {
        Jugador actual = partida.getActual();
        vista.esperarContinuar("Comienza el turno de " + actual.getNombre() + ".");

        Carta robada = partida.iniciarTurno();
        if (robada == null) {
            return; // se quedo sin cartas: el modelo ya declaro al ganador
        }
        vista.mostrarMensaje("Robaste: " + robada.getNombre());
        menuDelTurno();
    }

    /** Menu de acciones del turno. Tambien es donde se retoma una partida cargada. */
    private void menuDelTurno() {
        boolean turnoTerminado = false;

        while (!turnoTerminado && !partida.hayGanador()) {
            mostrarTablero();
            int opcion = vista.elegirOpcion("¿Que deseas hacer?", menuTurno);
            try {
                switch (opcion) {
                    case 0:
                        adjuntarEnergia();
                        break;
                    case 1:
                        jugarEntrenador();
                        break;
                    case 2:
                        colocarEnBanco();
                        break;
                    case 3:
                        evolucionar();
                        break;
                    case 4:
                        retirarActivo();
                        break;
                    case 5:
                        turnoTerminado = atacar();
                        break;
                    case 6:
                        turnoTerminado = true;
                        break;
                    case 7:
                        guardarPartida();
                        break;
                    default:
                        vista.mostrarMensaje("Opcion no valida.");
                }
            } catch (ReglaInvalidaException e) {
                // Red de seguridad: las acciones ya se validan antes, pero el modelo tiene la ultima palabra
                vista.mostrarMensaje(e.getMessage());
            }
        }
        partida.terminarTurno();
    }

    private void adjuntarEnergia() {
        if (!permitido(partida.errorAdjuntarEnergia())) {
            return;
        }
        Jugador jugador = partida.getActual();
        List<Pokemon> enJuego = jugador.getCampo().getTodos();
        List<String> opciones = new ArrayList<>();
        for (Pokemon p : enJuego) {
            String lugar = (p == jugador.getCampo().getActivo()) ? "[Activo] " : "[Banco] ";
            opciones.add(lugar + p.getResumen());
        }
        opciones.add("Cancelar");

        String titulo = "¿A que Pokemon le adjuntas la energia " + jugador.getEnergiaZona().getSimbolo() + "?";
        int eleccion = vista.elegirOpcion(titulo, opciones);
        if (eleccion == enJuego.size()) {
            return;
        }
        vista.mostrarMensaje(partida.adjuntarEnergia(enJuego.get(eleccion)));
    }

    private void jugarEntrenador() {
        Jugador jugador = partida.getActual();
        List<Entrenador> entrenadores = jugador.getEntrenadoresEnMano();
        if (entrenadores.isEmpty()) {
            vista.mostrarMensaje("No tienes cartas de entrenador en la mano.");
            return;
        }

        List<String> opciones = new ArrayList<>();
        for (Entrenador e : entrenadores) {
            String clase = e.esSoporte() ? "Soporte" : "Objeto";
            opciones.add(e.getNombre() + " [" + clase + "] - " + e.getDescripcion());
        }
        opciones.add("Cancelar");

        int eleccion = vista.elegirOpcion("¿Que carta de entrenador juegas?", opciones);
        if (eleccion == entrenadores.size()) {
            return;
        }
        Entrenador carta = entrenadores.get(eleccion);
        if (!permitido(partida.errorEntrenador(carta))) {
            return;
        }

        // Las decisiones que necesita la carta se piden por la vista y luego se pasan al modelo
        List<Integer> respuestas = new ArrayList<>();
        for (Pregunta pregunta : carta.getPreguntas(jugador)) {
            respuestas.add(vista.elegirOpcion(pregunta.titulo(), pregunta.opciones()));
        }
        mostrarMensajes(partida.jugarEntrenador(carta, respuestas));
    }

    private void colocarEnBanco() {
        if (!permitido(partida.errorColocarEnBanco())) {
            return;
        }
        List<Pokemon> enMano = partida.getActual().getBasicosMano();
        List<String> opciones = resumenes(enMano);
        opciones.add("Cancelar");
        int eleccion = vista.elegirOpcion("¿Que Pokemon colocas en el banco?", opciones);
        if (eleccion == enMano.size()) {
            return;
        }
        vista.mostrarMensaje(partida.colocarEnBanco(enMano.get(eleccion)));
    }

    private void evolucionar() {
        if (!permitido(partida.errorEvolucionGeneral())) {
            return;
        }
        Jugador jugador = partida.getActual();

        List<PokemonEvolucion> evoluciones = jugador.getEvolucionesMano();
        List<String> opcionesCarta = new ArrayList<>();
        for (PokemonEvolucion e : evoluciones) {
            opcionesCarta.add(e.getResumen() + " (" + e.getEtapa() + " evoluciona de " + e.evolucionaDe() + ")");
        }
        opcionesCarta.add("Cancelar");
        int eleccionCarta = vista.elegirOpcion("¿Que carta de evolucion juegas?", opcionesCarta);
        if (eleccionCarta == evoluciones.size()) {
            return;
        }
        PokemonEvolucion evolucion = evoluciones.get(eleccionCarta);

        List<Pokemon> enJuego = jugador.getCampo().getTodos();
        List<String> opcionesObjetivo = new ArrayList<>();
        for (Pokemon p : enJuego) {
            String lugar = (p == jugador.getCampo().getActivo()) ? "[Activo] " : "[Banco] ";
            String motivo = partida.errorEvolucion(evolucion, p);
            opcionesObjetivo.add(lugar + p.getResumen() + (motivo == null ? "" : " [No disponible]"));
        }
        opcionesObjetivo.add("Cancelar");
        int eleccionObjetivo = vista.elegirOpcion("¿Sobre que Pokemon colocas a "
                + evolucion.getNombre() + "?", opcionesObjetivo);
        if (eleccionObjetivo == enJuego.size()) {
            return;
        }
        Pokemon objetivo = enJuego.get(eleccionObjetivo);
        if (!permitido(partida.errorEvolucion(evolucion, objetivo))) {
            return;
        }
        vista.mostrarMensaje(partida.evolucionar(evolucion, objetivo));
    }

    private void retirarActivo() {
        if (!permitido(partida.errorRetirada())) {
            return;
        }
        Jugador jugador = partida.getActual();
        Campo campo = jugador.getCampo();
        Pokemon activo = campo.getActivo();
        int costo = jugador.getCostoRetiradaActual();

        List<Pokemon> banco = campo.getBanco();
        List<String> opciones = resumenes(banco);
        opciones.add("Cancelar");
        String titulo = "Retirar a " + activo.getNombre() + " cuesta " + costo + " energia(s). ¿Quien pasa al frente?";
        int eleccion = vista.elegirOpcion(titulo, opciones);
        if (eleccion == banco.size()) {
            return;
        }
        Pokemon reemplazo = banco.get(eleccion);

        List<Tipo> descartes = elegirEnergiasADescartar(activo, costo);
        vista.mostrarMensaje(partida.retirar(reemplazo, descartes));
    }

    /** El jugador elige que energias descartar para pagar un costo. */
    private List<Tipo> elegirEnergiasADescartar(Pokemon pokemon, int cantidad) {
        List<Tipo> restantes = new ArrayList<>(pokemon.getEnergias());
        List<Tipo> elegidas = new ArrayList<>();
        for (int i = 0; i < cantidad; i++) {
            List<Tipo> distintas = new ArrayList<>();
            for (Tipo e : restantes) {
                if (!distintas.contains(e)) {
                    distintas.add(e);
                }
            }
            Tipo aDescartar = distintas.get(0);
            if (distintas.size() > 1) {
                List<String> opciones = new ArrayList<>();
                for (Tipo t : distintas) {
                    opciones.add(t.getSimbolo() + " " + t.getNombre());
                }
                int eleccion = vista.elegirOpcion(
                        "¿Que energia descartas? (" + (i + 1) + " de " + cantidad + ")", opciones);
                aDescartar = distintas.get(eleccion);
            }
            restantes.remove(aDescartar);
            elegidas.add(aDescartar);
        }
        return elegidas;
    }

    // ------------------ Combate ------------------

    /** Devuelve true si el ataque se hizo (y por lo tanto el turno termina). */
    private boolean atacar() {
        if (!permitido(partida.errorAtacar())) {
            return false;
        }
        Pokemon atacante = partida.getActual().getCampo().getActivo();
        List<Ataque> ataques = atacante.getAtaques();
        List<String> opciones = new ArrayList<>();
        for (Ataque a : ataques) {
            String estado = atacante.puedeUsar(a) ? "" : "  [energia insuficiente]";
            opciones.add(a + estado);
        }
        opciones.add("Cancelar");

        int eleccion = vista.elegirOpcion("¿Con que ataque?", opciones);
        if (eleccion == ataques.size()) {
            return false;
        }
        Ataque ataque = ataques.get(eleccion);
        if (!permitido(partida.errorUsarAtaque(ataque))) {
            return false;
        }

        mostrarMensajes(partida.atacar(ataque));
        if (partida.requiereNuevoActivo()) {
            elegirNuevoActivo();
        }
        return true;
    }

    /** El defensor elige quien reemplaza a su Pokemon activo derrotado. */
    private void elegirNuevoActivo() {
        Jugador defensor = partida.getRival();
        mostrarTablero();
        List<Pokemon> banco = defensor.getCampo().getBanco();
        int eleccion = vista.elegirOpcion(
                defensor.getNombre() + ", elige el nuevo Pokemon activo:", resumenes(banco));
        vista.mostrarMensaje(partida.promoverActivo(banco.get(eleccion)));
    }

    // ----------------- Ayudas -----------------

    /** Si hay un motivo de rechazo lo muestra y devuelve false; si no hay, devuelve true. */
    private boolean permitido(String motivoDeRechazo) {
        if (motivoDeRechazo == null) {
            return true;
        }
        vista.mostrarMensaje(motivoDeRechazo);
        return false;
    }

    private void mostrarTablero() {
        mostrarTablero(partida.getNumeroTurno(), partida.getActual(), partida.getRival());
    }

    private void mostrarTablero(int turno, Jugador actual, Jugador rival) {
        vista.mostrarTablero(ConstructorInfo.tablero(turno, actual, rival));
    }

    private void mostrarMensajes(List<String> mensajes) {
        for (String mensaje : mensajes) {
            vista.mostrarMensaje(mensaje);
        }
    }

    private List<String> resumenes(List<Pokemon> pokemon) {
        List<String> textos = new ArrayList<>();
        for (Pokemon p : pokemon) {
            textos.add(p.getResumen());
        }
        return textos;
    }

    private String nombresDeCartas(List<Carta> cartas) {
        List<String> nombres = new ArrayList<>();
        for (Carta c : cartas) {
            nombres.add(c.getNombre());
        }
        return String.join(", ", nombres);
    }
}