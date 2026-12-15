package vista;

import java.util.List;

public final class DatosVista {

    private DatosVista() {
    
    }

    public record Configuracion(String nombre1, String nombre2, int mazo1, int mazo2) {
    
    }

    public record EnergiaInfo(String tipo, String simbolo) {
    
    }

    public record AtaqueInfo(String nombre, int cantidadCosto, String simboloCosto, int dano, boolean usable) {
    
    }

    public record PokemonInfo(String nombre, String etapa, String tipo, int premio,
                            int ps, int psMaximos, int costoRetirada, String descripcion,
                            List<EnergiaInfo> energias, List<AtaqueInfo> ataques) {
    
    }

    public record CartaInfo(String nombre, String subtitulo, String descripcion, String tipo) {
    
    }

    public record JugadorInfo(String nombre, int puntosPremio, int puntosParaGanar, int cartasMazo,
                            PokemonInfo activo, List<PokemonInfo> banco, int maxBanco,
                            List<CartaInfo> mano, EnergiaInfo energiaZona,
                            int cartasDescarte, String ultimaDescartada) {
    
    }

    public record TableroInfo(int turno, JugadorInfo actual, JugadorInfo rival) {
    
    }

    
}