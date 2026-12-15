package modelo.cartas;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier; 


 // Catalogo de cartas disponibles en el juego. Se puede crear una carta a partir de su nombre
public class CatalogoCartas {

    private static final Map<String, Supplier<Carta>> FABRICAS = new LinkedHashMap<>();

    static {
        FABRICAS.put("Pikachu", CatalogoCartas::pikachu);
        FABRICAS.put("Charmander", CatalogoCartas::charmander);
        FABRICAS.put("Squirtle", CatalogoCartas::squirtle);
        FABRICAS.put("Jigglypuff", CatalogoCartas::jigglypuff);
        FABRICAS.put("Magikarp", CatalogoCartas::magikarp);
        FABRICAS.put("Snorlax", CatalogoCartas::snorlax);
        FABRICAS.put("Mewtwo ex", CatalogoCartas::mewtwoEx);
        FABRICAS.put("Zapdos ex", CatalogoCartas::zapdosEx);
        FABRICAS.put("Moltres ex", CatalogoCartas::moltresEx);
        FABRICAS.put("Articuno ex", CatalogoCartas::articunoEx);
        FABRICAS.put("Raichu", CatalogoCartas::raichu);
        FABRICAS.put("Charmeleon", CatalogoCartas::charmeleon);
        FABRICAS.put("Charizard", CatalogoCartas::charizard);
        FABRICAS.put("Wartortle", CatalogoCartas::wartortle);
        FABRICAS.put("Blastoise", CatalogoCartas::blastoise);
        FABRICAS.put("Wigglytuff", CatalogoCartas::wigglytuff);
        FABRICAS.put("Gyarados", CatalogoCartas::gyarados);
        FABRICAS.put("Investigacion del Profesor", InvestigacionProfesor::new);
        FABRICAS.put("Pocion", Pocion::new);
        FABRICAS.put("Poke Ball", PokeBall::new);
        FABRICAS.put("Turbo Velocidad", TurboVelocidad::new);
        FABRICAS.put("Misty", Misty::new);
    }

    // Crea una carta nueva a partir de su nombre. */
    public static Carta crear(String nombre) {
        Supplier<Carta> fabrica = FABRICAS.get(nombre);
            if (fabrica == null) {
                throw new CartaDesconocidaException("No existe la carta: " + nombre);
        }
        
    return fabrica.get();   
    
}

    public static List<String> nombres() {
        return new ArrayList<>(FABRICAS.keySet());
}

    // ---------- Pokemon basicos ----------

    public static Pokemon pikachu() {
        List<Ataque> ataques = new ArrayList<>();
        ataques.add(new Ataque("Mordisco", Tipo.ELECTRICO, 1, 20));
        return new PokemonBasico("Pikachu", Tipo.ELECTRICO, 60, 1, ataques);
    }

    public static Pokemon charmander() {
        List<Ataque> ataques = new ArrayList<>();
        ataques.add(new Ataque("Ascuas", Tipo.FUEGO, 1, 30));
        return new PokemonBasico("Charmander", Tipo.FUEGO, 60, 1, ataques);
    }

    public static Pokemon squirtle() {
        List<Ataque> ataques = new ArrayList<>();
        ataques.add(new Ataque("Placaje", Tipo.AGUA, 1, 20));
        return new PokemonBasico("Squirtle", Tipo.AGUA, 60, 1, ataques);
    }

    public static Pokemon jigglypuff() {
        List<Ataque> ataques = new ArrayList<>();
        ataques.add(new Ataque("Golpe", Tipo.INCOLORO, 1, 20));
        return new PokemonBasico("Jigglypuff", Tipo.INCOLORO, 70, 1, ataques);
    }

    public static Pokemon magikarp() {
        List<Ataque> ataques = new ArrayList<>();
        ataques.add(new Ataque("Chapoteo", Tipo.AGUA, 1, 10));
        return new PokemonBasico("Magikarp", Tipo.AGUA, 30, 1, ataques);
    }

    public static Pokemon snorlax() {
        List<Ataque> ataques = new ArrayList<>();
        ataques.add(new Ataque("Golpe Cuerpo", Tipo.INCOLORO, 3, 100));
        return new PokemonBasico("Snorlax", Tipo.INCOLORO, 150, 3, ataques);
    }

    // ---------- Pokemon-ex ----------

    public static Pokemon mewtwoEx() {
        List<Ataque> ataques = new ArrayList<>();
        ataques.add(new Ataque("Ataque Psiquico", Tipo.PSIQUICO, 2, 50));
        ataques.add(new Ataque("Psicorrayo", Tipo.PSIQUICO, 3, 150));
        return new PokemonEx("Mewtwo ex", Tipo.PSIQUICO, 150, 2, ataques);
    }

    public static Pokemon zapdosEx() {
        List<Ataque> ataques = new ArrayList<>();
        ataques.add(new Ataque("Picotazo", Tipo.INCOLORO, 1, 30));
        ataques.add(new Ataque("Tormenta Electrica", Tipo.ELECTRICO, 3, 100));
        return new PokemonEx("Zapdos ex", Tipo.ELECTRICO, 130, 2, ataques);
    }

    public static Pokemon moltresEx() {
        List<Ataque> ataques = new ArrayList<>();
        ataques.add(new Ataque("Aleteo", Tipo.INCOLORO, 1, 30));
        ataques.add(new Ataque("Danza Infernal", Tipo.FUEGO, 3, 70));
        return new PokemonEx("Moltres ex", Tipo.FUEGO, 130, 2, ataques);
    }

    public static Pokemon articunoEx() {
        List<Ataque> ataques = new ArrayList<>();
        ataques.add(new Ataque("Viento Helado", Tipo.AGUA, 1, 30));
        ataques.add(new Ataque("Ventisca", Tipo.AGUA, 3, 100));
        return new PokemonEx("Articuno ex", Tipo.AGUA, 130, 2, ataques);
    }

    public static Pokemon raichu(){
        List<Ataque> ataques = new ArrayList<>();
        ataques.add(new Ataque("Trueno", Tipo.ELECTRICO, 2, 60));
        return new PokemonFase1("Raichu", Tipo.ELECTRICO, 100, 1, ataques, "Pikachu");
    }

    public static Pokemon charmeleon(){
        List<Ataque> ataques = new ArrayList<>();
        ataques.add(new Ataque("Garra Ignea", Tipo.FUEGO, 2, 50));
        return new PokemonFase1("Charmeleon", Tipo.FUEGO, 90, 2, ataques, "Charmander");
    }

    public static Pokemon charizard(){
        List<Ataque> ataques = new ArrayList<>();
        ataques.add(new Ataque("Giro Fuego", Tipo.FUEGO, 4, 120));
        return new PokemonFase2("Charizard", Tipo.FUEGO, 150, 2, ataques, "Charmeleon");
    }

    public static Pokemon wartortle(){
        List<Ataque> ataques = new ArrayList<>();
        ataques.add(new Ataque("Salpicadura", Tipo.AGUA, 2, 40));
        return new PokemonFase1("Wartortle", Tipo.AGUA, 80, 1, ataques, "Squirtle");
    }

    public static Pokemon blastoise(){
        List<Ataque> ataques = new ArrayList<>();
        ataques.add(new Ataque("Hidrobomba", Tipo.AGUA, 3, 100));
        return new PokemonFase2("Blastoise", Tipo.AGUA, 150, 3, ataques, "Wartortle");
    }

    public static Pokemon wigglytuff(){
        List<Ataque> ataques = new ArrayList<>();
        ataques.add(new Ataque("Bofeton", Tipo.INCOLORO, 2, 50));
        return new PokemonFase1("Wigglytuff", Tipo.INCOLORO, 110, 2, ataques, "Jigglypuff");
    }

    public static Pokemon gyarados(){
        List<Ataque> ataques = new ArrayList<>();
        ataques.add(new Ataque("Hiperrayo", Tipo.AGUA, 4, 100));
        return new PokemonFase1("Gyarados", Tipo.AGUA, 150, 4, ataques, "Magikarp");
    }
}
