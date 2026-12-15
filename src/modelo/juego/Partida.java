package modelo.juego;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import modelo.cartas.Ataque;
import modelo.cartas.Carta;
import modelo.cartas.Entrenador;
import modelo.cartas.Pokemon;
import modelo.cartas.PokemonEvolucion;
import modelo.cartas.Tipo;

public class Partida {

    public static final int PUNTOS_PARA_GANAR = 3;
    public static final int CARTAS_INICIALES = 5;

    private final Jugador jugador1;
    private final Jugador jugador2;
    private final Random random = new Random();

    private Jugador actual;
    private Jugador rival;
    private int numeroTurno = 0;
    private Jugador ganador;
    private String motivoVictoria;

    public Partida(Jugador jugador1, Jugador jugador2) {
        this.jugador1 = jugador1;
        this.jugador2 = jugador2;
    }

    // ======================================================
    //  Consultas
    // ======================================================

    public Jugador getJugador1() {
        return jugador1;
    }

    public Jugador getJugador2() {
        return jugador2;
    }

    /** Jugador al que le toca jugar (o el primero en preparar su campo). */
    public Jugador getActual() {
        return actual;
    }

    public Jugador getRival() {
        return rival;
    }

    public int getNumeroTurno() {
        return numeroTurno;
    }

    public boolean hayGanador() {
        return ganador != null;
    }

    public Jugador getGanador() {
        return ganador;
    }

    public String getMotivoVictoria() {
        return motivoVictoria;
    }

    // ======================================================
    //  Preparacion
    // ======================================================

    /** Baraja y reparte la mano inicial de ambos. Devuelve los avisos de mulligan. */
    public List<String> repartirManosIniciales() {
        List<String> avisos = new ArrayList<>();
        repartirManoInicial(jugador1, avisos);
        repartirManoInicial(jugador2, avisos);
        return avisos;
    }

    /** Baraja, reparte 5 cartas y repite (mulligan) mientras no haya ningun Pokemon basico en la mano. */
    private void repartirManoInicial(Jugador jugador, List<String> avisos) {
        jugador.getMazo().barajar();
        jugador.robarCartas(CARTAS_INICIALES);

        while (jugador.getBasicosMano().isEmpty()) {
            avisos.add(jugador.getNombre() + " no tiene Pokemon basicos en su mano inicial: mulligan.");
            jugador.devolverManoAlMazo();
            jugador.getMazo().barajar();
            jugador.robarCartas(CARTAS_INICIALES);
        }
    }

    /** Para cargar partidas: fija el numero de turno y a quien le toca. */
    public void restaurarTurno(int numeroTurno, boolean actualEsJugador1) {
        this.numeroTurno = numeroTurno;
        this.actual = actualEsJugador1 ? jugador1 : jugador2;
        this.rival = actualEsJugador1 ? jugador2 : jugador1;
    }

    /** Sortea quien empieza y lo deja como jugador actual. */
    public Jugador sortearPrimerJugador() {
        if (random.nextBoolean()) {
            actual = jugador1;
            rival = jugador2;
        } else {
            actual = jugador2;
            rival = jugador1;
        }
        return actual;
    }

    /** Preparacion: el jugador pone un basico de su mano como Pokemon activo. */
    public void colocarActivoInicial(Jugador jugador, Pokemon pokemon) {
        exigir(errorBasicoEnMano(jugador, pokemon));
        jugador.quitarDeMano(pokemon);
        jugador.getCampo().colocarActivo(pokemon);
    }

    /** Preparacion: el jugador pone un basico de su mano en el banco. */
    public void colocarBancoInicial(Jugador jugador, Pokemon pokemon) {
        exigir(errorBasicoEnMano(jugador, pokemon));
        if (jugador.getCampo().bancoLleno()) {
            throw new ReglaInvalidaException("El banco esta lleno.");
        }
        jugador.quitarDeMano(pokemon);
        jugador.getCampo().agregarABanco(pokemon);
    }

    private String errorBasicoEnMano(Jugador jugador, Pokemon pokemon) {
        if (!jugador.getBasicosMano().contains(pokemon)) {
            return "Ese Pokemon basico no esta en la mano.";
        }
        return null;
    }

    // ======================================================
    //  Turnos
    // ======================================================

    /**
     * Empieza el turno del jugador actual: roba una carta y genera la energia de la zona.
     * Devuelve la carta robada, o null si no tenia cartas (en ese caso pierde la partida).
     */
    public Carta iniciarTurno() {
        numeroTurno++;
        actual.iniciarTurno();

        Carta robada = actual.robarCarta();
        if (robada == null) {
            terminarPartida(rival, actual.getNombre() + " no tiene cartas en el mazo para robar.");
            return null;
        }
        actual.generarEnergiaZona(random);
        return robada;
    }

    /** Cierra el turno y le pasa el control al otro jugador. */
    public void terminarTurno() {
        actual.terminarTurno();
        Jugador temporal = actual;
        actual = rival;
        rival = temporal;
    }

    private void terminarPartida(Jugador vencedor, String motivo) {
        ganador = vencedor;
        motivoVictoria = motivo;
    }

    // ======================================================
    //  Acciones: energia
    // ======================================================

    public String errorAdjuntarEnergia() {
        if (actual.getEnergiaZona() == null) {
            return "Ya usaste la energia de la zona en este turno.";
        }
        return null;
    }

    public String adjuntarEnergia(Pokemon destino) {
        exigir(errorAdjuntarEnergia());
        exigirEnJuego(destino);
        Tipo energia = actual.usarEnergiaZona();
        destino.adjuntarEnergia(energia);
        return "Adjuntas " + energia.getSimbolo() + " a " + destino.getNombre() + ".";
    }

    // ======================================================
    //  Acciones: entrenadores
    // ======================================================

    public String errorEntrenador(Entrenador carta) {
        if (!actual.getMano().contains(carta)) {
            return "Esa carta no esta en tu mano.";
        }
        if (carta.esSoporte() && actual.haJugadoSoporte()) {
            return "Solo puedes jugar un soporte por turno.";
        }
        if (!carta.puedeActivarse(actual)) {
            return "No puedes jugar " + carta.getNombre() + " ahora: no tendria ningun efecto.";
        }
        return null;
    }

    /** respuestas: una por cada pregunta de carta.getPreguntas(jugador), en el mismo orden. */
    public List<String> jugarEntrenador(Entrenador carta, List<Integer> respuestas) {
        exigir(errorEntrenador(carta));
        actual.quitarDeMano(carta);
        actual.descartar(carta);
        if (carta.esSoporte()) {
            actual.registrarSoporte();
        }
        List<String> mensajes = new ArrayList<>();
        mensajes.add(actual.getNombre() + " juega " + carta.getNombre() + ".");
        mensajes.add(carta.activar(actual, respuestas));
        return mensajes;
    }

    // ======================================================
    //  Acciones: banco
    // ======================================================

    public String errorColocarEnBanco() {
        if (actual.getCampo().bancoLleno()) {
            return "Tu banco esta lleno (maximo " + Campo.MAX_BANCO + " Pokemon).";
        }
        if (actual.getBasicosMano().isEmpty()) {
            return "No tienes Pokemones basicos en la mano.";
        }
        return null;
    }

    public String colocarEnBanco(Pokemon pokemon) {
        exigir(errorColocarEnBanco());
        exigir(errorBasicoEnMano(actual, pokemon));
        actual.quitarDeMano(pokemon);
        actual.getCampo().agregarABanco(pokemon);
        pokemon.guardarColocacion(numeroTurno);
        return pokemon.getNombre() + " pasa al banco.";
    }

    // ======================================================
    //  Acciones: evolucion
    // ======================================================

    /** Motivo general por el que no se puede evolucionar ahora (antes de elegir carta). */
    public String errorEvolucionGeneral() {
        if (actual.getEvolucionesMano().isEmpty()) {
            return "No tienes cartas de evolucion en mano";
        }
        if (actual.getTurnosJugados() <= 1) {
            return "No puedes evolucionar en tu primer turno";
        }
        return null;
    }

    /** Motivo por el que esa evolucion no se puede poner sobre ese objetivo (null si se puede). */
    public String errorEvolucion(PokemonEvolucion evolucion, Pokemon objetivo) {
        if (actual.getTurnosJugados() <= 1) {
            return "No puedes evolucionar en tu primer turno";
        }
        if (!actual.getMano().contains(evolucion)) {
            return evolucion.getNombre() + " no esta en tu mano";
        }
        if (!actual.getCampo().getTodos().contains(objetivo)) {
            return objetivo.getNombre() + " no esta en juego";
        }
        if (!evolucion.puedeEvolucionarDe(objetivo)) {
            return evolucion.getNombre() + " solo se coloca sobre " + evolucion.evolucionaDe()
                    + " (" + evolucion.getEtapaAnterior() + ")";
        }
        if (objetivo.getTurnoColocacion() == numeroTurno) {
            if (objetivo.esBasico()) {
                return objetivo.getNombre() + " entro en juego este turno";
            }
            return objetivo.getNombre() + " ya evoluciono este turno";
        }
        return null;
    }

    public String evolucionar(PokemonEvolucion evolucion, Pokemon objetivo) {
        exigir(errorEvolucion(evolucion, objetivo));
        actual.quitarDeMano(evolucion);
        evolucion.evolucionarSobre(objetivo);
        actual.getCampo().reemplazar(objetivo, evolucion);
        evolucion.guardarColocacion(numeroTurno);
        return objetivo.getNombre() + " evoluciona a " + evolucion.getNombre() + "!"
                + " (" + evolucion.getPsActuales() + "/" + evolucion.getPsMaximos() + "Ps, "
                + evolucion.cantidadEnergias() + " energias adjuntas)";
    }

    // ======================================================
    //  Acciones: retirada
    // ======================================================

    public String errorRetirada() {
        Campo campo = actual.getCampo();
        Pokemon activo = campo.getActivo();
        if (actual.haRetirado()) {
            return "Ya retiraste un Pokemon en este turno.";
        }
        if (campo.getBanco().isEmpty()) {
            return "No tienes Pokemon en el banco para reemplazar al activo.";
        }
        int costo = actual.getCostoRetiradaActual();
        if (activo.cantidadEnergias() < costo) {
            return activo.getNombre() + " necesita " + costo + " energia(s) para retirarse y solo tiene "
                    + activo.cantidadEnergias() + ".";
        }
        return null;
    }

    /** energiasADescartar: las energias con las que se paga el costo (tantas como el costo actual). */
    public String retirar(Pokemon reemplazo, List<Tipo> energiasADescartar) {
        exigir(errorRetirada());
        Campo campo = actual.getCampo();
        Pokemon activo = campo.getActivo();
        if (!campo.getBanco().contains(reemplazo)) {
            throw new ReglaInvalidaException(reemplazo.getNombre() + " no esta en el banco.");
        }
        if (energiasADescartar.size() != actual.getCostoRetiradaActual()) {
            throw new ReglaInvalidaException("Debes pagar exactamente " + actual.getCostoRetiradaActual()
                    + " energia(s) para retirar.");
        }
        // Se comprueba todo antes de tocar nada, para no dejar el Pokemon a medias
        List<Tipo> disponibles = new ArrayList<>(activo.getEnergias());
        for (Tipo energia : energiasADescartar) {
            if (!disponibles.remove(energia)) {
                throw new ReglaInvalidaException(activo.getNombre() + " no tiene esa energia para descartar.");
            }
        }
        for (Tipo energia : energiasADescartar) {
            activo.descartarEnergia(energia);
        }
        campo.intercambiar(reemplazo);
        actual.registrarRetirada();
        return activo.getNombre() + " se retira al banco y " + reemplazo.getNombre()
                + " es el nuevo activo.";
    }

    // ======================================================
    //  Acciones: combate
    // ======================================================

    /** Motivo por el que no se puede atacar ahora, sin importar el ataque. */
    public String errorAtacar() {
        if (numeroTurno == 1) {
            return "El primer jugador no puede atacar en su primer turno.";
        }
        return null;
    }

    /** Motivo por el que el activo no puede usar ese ataque (null si puede). */
    public String errorUsarAtaque(Ataque ataque) {
        Pokemon activo = actual.getCampo().getActivo();
        if (!activo.getAtaques().contains(ataque)) {
            return activo.getNombre() + " no tiene ese ataque.";
        }
        if (!activo.puedeUsar(ataque)) {
            return "No tienes las energias necesarias para " + ataque.getNombre() + ".";
        }
        return null;
    }

    /**
     * El activo del jugador actual ataca al activo del rival. Si lo derrota puede terminar
     * la partida; si no, el rival queda sin activo y hay que llamar a promoverActivo().
     */
    public List<String> atacar(Ataque ataque) {
        exigir(errorAtacar());
        exigir(errorUsarAtaque(ataque));

        List<String> mensajes = new ArrayList<>();
        Pokemon atacante = actual.getCampo().getActivo();
        Pokemon objetivo = rival.getCampo().getActivo();
        int dano = atacante.calcularDano(ataque, objetivo);

        mensajes.add(atacante.getNombre() + " usa " + ataque.getNombre() + " contra "
                + objetivo.getNombre() + ".");
        if (objetivo.esDebilA(atacante.getTipo())) {
            mensajes.add("!Es debil a " + atacante.getTipo() + "! +" + Pokemon.BONO_DEBILIDAD + " de dano.");
        }
        objetivo.recibirDano(dano);
        mensajes.add(objetivo.getNombre() + " recibe " + dano + " de dano ("
                + objetivo.getPsActuales() + "/" + objetivo.getPsMaximos() + " PS).");

        if (objetivo.estaDerrotado()) {
            resolverDerrota(mensajes);
        }
        return mensajes;
    }

    /** Todo lo que pasa cuando el Pokemon activo del rival llega a 0 PS. */
    private void resolverDerrota(List<String> mensajes) {
        Pokemon derrotado = rival.getCampo().quitarActivo();
        rival.descartar(derrotado);
        for (Pokemon previo : derrotado.getEtapasAnteriores()) {
            rival.descartar(previo);
        }

        int puntos = derrotado.getPuntosPremio();
        actual.sumarPuntosPremio(puntos);
        mensajes.add("!" + derrotado.getNombre() + " fue derrotado! " + actual.getNombre()
                + " gana " + puntos + " punto(s) de premio (" + actual.getPuntosPremio() + "/"
                + PUNTOS_PARA_GANAR + ").");

        if (actual.getPuntosPremio() >= PUNTOS_PARA_GANAR) {
            terminarPartida(actual, actual.getNombre() + " reunio " + PUNTOS_PARA_GANAR
                    + " puntos de premio.");
            return;
        }
        if (rival.getCampo().getBanco().isEmpty()) {
            terminarPartida(actual, rival.getNombre() + " se quedo sin Pokemon en juego.");
        }
    }

    /** True si el rival se quedo sin activo y debe elegir uno nuevo del banco. */
    public boolean requiereNuevoActivo() {
        return ganador == null && rival.getCampo().getActivo() == null;
    }

    /** El rival (defensor) elige cual de su banco pasa a ser el nuevo activo. */
    public String promoverActivo(Pokemon delBanco) {
        if (!requiereNuevoActivo()) {
            throw new ReglaInvalidaException("Ahora no hay que elegir un nuevo Pokemon activo.");
        }
        if (!rival.getCampo().getBanco().contains(delBanco)) {
            throw new ReglaInvalidaException(delBanco.getNombre() + " no esta en el banco.");
        }
        rival.getCampo().promover(delBanco);
        return delBanco.getNombre() + " es el nuevo Pokemon activo de " + rival.getNombre() + ".";
    }

    // ======================================================
    //  Ayudas
    // ======================================================

    private void exigir(String error) {
        if (error != null) {
            throw new ReglaInvalidaException(error);
        }
    }

    private void exigirEnJuego(Pokemon pokemon) {
        if (!actual.getCampo().getTodos().contains(pokemon)) {
            throw new ReglaInvalidaException(pokemon.getNombre() + " no esta en juego.");
        }
    }
}
