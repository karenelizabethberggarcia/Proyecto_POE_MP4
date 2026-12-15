package controlador;

import java.util.ArrayList;
import java.util.List;

import modelo.cartas.Ataque;
import modelo.cartas.Carta;
import modelo.cartas.Entrenador;
import modelo.cartas.Pokemon;
import modelo.cartas.Tipo;
import modelo.juego.Campo;
import modelo.juego.Jugador;
import modelo.juego.Partida;
import vista.DatosVista.AtaqueInfo;
import vista.DatosVista.CartaInfo;
import vista.DatosVista.EnergiaInfo;
import vista.DatosVista.JugadorInfo;
import vista.DatosVista.PokemonInfo;
import vista.DatosVista.TableroInfo;

/*
Traduce los objetos del modelo a los datos de solo lectura que consume la vista.
Vive en el controlador porque es el unico que conoce a la vez el modelo y la vista.
*/
final class ConstructorInfo {

    private ConstructorInfo() {
    }

    static TableroInfo tablero(int turno, Jugador actual, Jugador rival) {
        return new TableroInfo(turno, jugador(actual), jugador(rival));
    }

    private static JugadorInfo jugador(Jugador j) {
        Campo campo = j.getCampo();

        List<PokemonInfo> banco = new ArrayList<>();
        for (Pokemon p : campo.getBanco()) {
            banco.add(pokemon(p));
        }
        List<CartaInfo> mano = new ArrayList<>();
        for (Carta c : j.getMano()) {
            mano.add(carta(c));
        }
        PokemonInfo activo = campo.getActivo() == null ? null : pokemon(campo.getActivo());

        return new JugadorInfo(j.getNombre(), j.getPuntosPremio(), Partida.PUNTOS_PARA_GANAR,
                j.getMazo().cantidad(), activo, banco, Campo.MAX_BANCO, mano,
                j.getEnergiaZona() == null ? null : energia(j.getEnergiaZona()),
                j.cantidadDescarte(),
                j.getUltimaDescartada() == null ? null : j.getUltimaDescartada().getNombre());
    }

    private static PokemonInfo pokemon(Pokemon p) {
        List<EnergiaInfo> energias = new ArrayList<>();
        for (Tipo t : p.getEnergias()) {
            energias.add(energia(t));
        }
        List<AtaqueInfo> ataques = new ArrayList<>();
        for (Ataque a : p.getAtaques()) {
            ataques.add(new AtaqueInfo(a.getNombre(), a.getCantidadCosto(),
                    a.getTipoCosto().getSimbolo(), a.getDanoBase(), p.puedeUsar(a)));
        }
        return new PokemonInfo(p.getNombre(), p.getEtapa().getNombre(), p.getTipo().getNombre(),
                p.getPuntosPremio(), p.getPsActuales(), p.getPsMaximos(), p.getCostoRetirada(),
                p.getDescripcion(), energias, ataques);
    }

    private static CartaInfo carta(Carta c) {
        if (c instanceof Pokemon) {
            Pokemon p = (Pokemon) c;
            return new CartaInfo(p.getNombre(), p.getEtapa().getNombre() + " - " + p.getPsMaximos() + " PS",
                    p.getDescripcion(), p.getTipo().getNombre());
        }
        String subtitulo = "";
        if (c instanceof Entrenador) {
            subtitulo = ((Entrenador) c).esSoporte() ? "Soporte" : "Objeto";
        }
        return new CartaInfo(c.getNombre(), subtitulo, c.getDescripcion(), null);
    }

    private static EnergiaInfo energia(Tipo t) {
        return new EnergiaInfo(t.getNombre(), t.getSimbolo());
    }
}
