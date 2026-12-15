# Pokemon TCG Pocket MP4

Juego de cartas por turnos para dos jugadores, hecho en Java con MVC. Se puede jugar con ventana o por consola. En este proyecto le agregamos que se pueda guardar la partida y seguirla después, cargar mazos desde archivos, manejar errores con excepciones propias y usar estructuras de datos que tengan sentido.

## Integrantes

- Karen Elizabeth Berg Garcia 2459506
- Jerson Stiven Gonzalez Ordoñez 2380397

## Estructura

```
src/
├── Main.java
├── modelo/
│   ├── cartas/        las cartas y el catálogo
│   ├── juego/         las reglas, el mazo, el jugador y las excepciones
│   └── persistencia/  lo que lee y escribe archivos
├── vista/             consola y ventana (Swing)
└── controlador/       ControladorJuego
datos/
├── mazos/             mazos de ejemplo
└── partidas/          una partida guardada de ejemplo
```

## Guardar y continuar una partida

- Para guardar, en el menú del turno se elige "Guardar partida". Se guarda en `datos/partidas/partida.txt`. Solo hay un espacio de guardado, así que si guardas otra vez se reemplaza la anterior.
- Para continuar, al abrir el programa, si hay una partida guardada, pregunta si quieres continuarla o empezar una nueva. Si la continúas, sigue desde el mismo turno y con el mismo tablero.
- Si quieres usar un mazo propio, pon un archivo `.txt` en `datos/mazos` y aparece solo en la lista al elegir mazo.

## Archivos de texto

Todo lo que tiene que ver con archivos está en `modelo/persistencia`. Las vistas no leen ni escriben archivos, solo muestran cosas y preguntan. El controlador es el que pide guardar o cargar.

### Mazo

La primera línea es el nombre del mazo y después va una carta por línea, con la cantidad:

```
Pikachu desde archivo
Pikachu;2
Raichu;2
Zapdos ex;2
Squirtle;2
Magikarp;2
Charmander;2
Poke Ball;2
Pocion;2
Investigacion del Profesor;2
Turbo Velocidad;2
```

Un mazo tiene que tener 20 cartas, máximo 2 copias de cada una y al menos 6 Pokémon básicos.

### Partida

Empieza con `POKEMON_TCG_PARTIDA v1`, luego el turno y quién juega, y después una parte para cada jugador. Cada dato va como `nombre=valor`:

```
POKEMON_TCG_PARTIDA v1
turno=15
actual=1
[JUGADOR1]
nombre=Entrenador 1
mazoNombre=Mazo Mewtwo
tiposEnergia=PSIQUICO,ELECTRICO,FUEGO
puntosPremio=0
energiaZona=
turnosJugados=8
soporteJugado=false
haRetirado=false
reduccionRetirada=0
mazo=Carta,Carta,...
mano=Carta,Carta,...
descarte=Carta,...
activo=Zapdos ex|100|ELECTRICO|0|
banco=Charmander|60|PSIQUICO,FUEGO|0|;Mewtwo ex|150|PSIQUICO,PSIQUICO|11|
[JUGADOR2]
...
```

Las listas de cartas van separadas por coma. Un Pokémon se escribe así: `nombre|vida|energías|turno en que se puso|evoluciones anteriores`. Los Pokémon del banco van separados por `;`.

Al cargar, el juego revisa que el archivo tenga sentido (que el turno no sea negativo, que no haya más de 20 cartas por jugador, que no falten datos, etc.). Si algo está mal, avisa en pantalla y no se cae.

## Excepciones propias

El modelo las lanza, el controlador las atrapa y la vista muestra el mensaje. No usamos `catch` vacíos ni `catch (Exception)`.

| Excepción | Cuándo se lanza | Qué pasa |
|---|---|---|
| `ReglaInvalidaException` | cuando alguien intenta una jugada que no se puede | el controlador la atrapa y la vista muestra el mensaje |
| `MazoInvalidoException` | cuando un mazo no cumple las reglas (cantidad de cartas, copias, básicos) | se muestra el error y se puede elegir otro mazo |
| `CartaDesconocidaException` | cuando un archivo trae una carta que no existe | se muestra el error |
| `ArchivoCorruptoException` | cuando un archivo está mal escrito o no tiene sentido | se muestra el error y se puede empezar una partida nueva |

Si el archivo no existe o no se puede leer, el controlador también lo atrapa y muestra un mensaje.

## Estructuras de datos

| Estructura | Dónde | Por qué |
|---|---|---|
| Cola (`ArrayDeque`) | el mazo (`Mazo`) | las cartas siempre se roban de arriba, en orden |
| Pila (`ArrayDeque`) | el descarte (`Jugador`) | la última carta descartada queda arriba, y esa es la que se ve |
| `HashMap` | validar el mazo y leer los archivos de partida | contar las copias de cada carta y buscar un dato por su nombre |
| `LinkedHashMap` | el catálogo de cartas y los mazos de archivo | buscar una carta por su nombre sin perder el orden |
| `HashSet` | la carta Poke Ball | no repetir nombres |
| `ArrayList` | la mano y el banco | son listas chiquitas y se accede por posición |
| `ArrayBlockingQueue` | la ventana (`VistaSwing`) | para que la ventana y el juego se pasen las respuestas sin enredarse |

No usamos `EnumSet` ni `EnumMap`. Los tipos de energía están en listas y las energías se quitan de una en una, sin contarlas por tipo, entonces no encontramos un lugar donde ayudaran de verdad.
