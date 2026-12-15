# Pokemon TCG Pocket MP3

Juego de cartas por turnos para dos jugadores, hecho en Java con arquitectura MVC. Se puede jugar con una ventana grafica o por consola.

## Integrantes

- Karen Elizabeth Berg Garcia 2459506
- Jerson Stiven Gonzalez Ordoñez 2380397

## Estructura

```
src/
├── Main.java
├── modelo/        cartas y reglas del juego
├── vista/         consola (VistaConsola) y ventana (Swing)
└── controlador/   ControladorJuego
```

## Ejecutar

```
javac -encoding UTF-8 -d bin $(find src -name '*.java')
java -cp bin Main
```

Al iniciar, el programa pregunta si quieres jugar con ventana o por consola.
