package vista.swing;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;

import vista.DatosVista.JugadorInfo;
import vista.DatosVista.PokemonInfo;

/**
 * Campo de un jugador: encabezado con su nombre y puntos, el Pokemon activo
 * y los espacios del banco.
 */
public class PanelCampo extends JPanel {

    private final JLabel encabezado = new JLabel(" ");
    private final JPanel fila = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));

    public PanelCampo() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));

        encabezado.setFont(new Font("SansSerif", Font.BOLD, 14));
        add(encabezado, BorderLayout.NORTH);
        add(fila, BorderLayout.CENTER);
    }

    /** Redibuja el campo con el estado actual del jugador. */
    public void actualizar(String titulo, JugadorInfo jugador) {
        encabezado.setText(titulo + " - " + jugador.nombre()
                + "   |   Puntos de premio: " + jugador.puntosPremio()
                + "/" + jugador.puntosParaGanar()
                + "   |   Cartas en el mazo: " + jugador.cartasMazo()
                + "   |   Descarte: " + jugador.cartasDescarte()
                + (jugador.ultimaDescartada() == null ? "" : " (arriba: " + jugador.ultimaDescartada() + ")"));

        fila.removeAll();
        PokemonInfo activo = jugador.activo();
        fila.add(activo == null
                ? PanelPokemon.crearHueco("Sin Pokemon activo")
                : new PanelPokemon(activo, "ACTIVO"));

        List<PokemonInfo> banco = jugador.banco();
        for (int i = 0; i < jugador.maxBanco(); i++) {
            fila.add(i < banco.size()
                    ? new PanelPokemon(banco.get(i), "BANCO " + (i + 1))
                    : PanelPokemon.crearHueco("Banco vacio"));
        }
        revalidate();
        repaint();
    }

    public void ocultar(String texto){
        encabezado.setText(texto);
        fila.removeAll();
        revalidate();
        repaint();
    }
    
    /** Deja el campo en blanco (al empezar una partida nueva). */
    public void limpiar() {
        encabezado.setText(" ");
        fila.removeAll();
        revalidate();
        repaint();
    }
}
