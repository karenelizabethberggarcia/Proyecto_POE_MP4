package vista.swing;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import java.util.ArrayList;
import java.util.List;

import vista.DatosVista.Configuracion;

/**
 * Pantalla inicial: cada entrenador escribe su nombre y elige su mazo.
 */
public class PanelInicio extends JPanel {

    private final VentanaPrincipal ventana;

    private final JTextField campoNombre1 = new JTextField("Entrenador 1");
    private final JTextField campoNombre2 = new JTextField("Entrenador 2");
    private final JComboBox<String> comboMazo1 = new JComboBox<>();
    private final JComboBox<String> comboMazo2 = new JComboBox<>();
    private final JLabel descripcionMazo1 = new JLabel(" ");
    private final JLabel descripcionMazo2 = new JLabel(" ");
    private List<String> descripciones = new ArrayList<>();

    public PanelInicio(VentanaPrincipal ventana) {
        this.ventana = ventana;

        setLayout(new BorderLayout(0, 25));
        setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        add(crearTitulo(), BorderLayout.NORTH);
        add(crearFormulario(), BorderLayout.CENTER);
        add(crearBotonJugar(), BorderLayout.SOUTH);

        comboMazo1.addActionListener(e -> mostrarDescripcion(comboMazo1, descripcionMazo1));
        comboMazo2.addActionListener(e -> mostrarDescripcion(comboMazo2, descripcionMazo2));
    }

    /** Llena los combos con los mazos que entrega el controlador (solo la primera vez). */
    public void cargarMazos(List<String> nombres, List<String> descripciones) {
        this.descripciones = new ArrayList<>(descripciones);
        if (comboMazo1.getItemCount() == 0) {
            for (String nombre : nombres) {
                comboMazo1.addItem(nombre);
                comboMazo2.addItem(nombre);
            }
            // para que no empiecen los dos con el mismo mazo
            if (nombres.size() > 1) {
                comboMazo2.setSelectedIndex(1);
            }
        }
        mostrarDescripcion(comboMazo1, descripcionMazo1);
        mostrarDescripcion(comboMazo2, descripcionMazo2);
    }

    // ---------- Construccion de la pantalla ----------

    private JPanel crearTitulo() {
        JPanel panel = new JPanel(new GridLayout(2, 1, 0, 5));

        JLabel titulo = new JLabel("POKEMON TCG POCKET", SwingConstants.CENTER);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 34));

        JLabel subtitulo = new JLabel(
                "Gana el primero que consiga los puntos de premio necesarios.",
                SwingConstants.CENTER);
        subtitulo.setFont(new Font("SansSerif", Font.PLAIN, 16));

        panel.add(titulo);
        panel.add(subtitulo);
        return panel;
    }

    private JPanel crearFormulario() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 30, 0));
        panel.add(crearPanelJugador("Entrenador 1", campoNombre1, comboMazo1, descripcionMazo1));
        panel.add(crearPanelJugador("Entrenador 2", campoNombre2, comboMazo2, descripcionMazo2));

        // Al ponerlo arriba (NORTH) los campos no se estiran para llenar toda la ventana
        JPanel contenedor = new JPanel(new BorderLayout());
        contenedor.add(panel, BorderLayout.NORTH);
        return contenedor;
    }

    private JPanel crearPanelJugador(String titulo, JTextField campoNombre,
            JComboBox<String> comboMazo, JLabel descripcion) {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(titulo),
                BorderFactory.createEmptyBorder(10, 15, 10, 15)));

        JPanel campos = new JPanel(new GridLayout(0, 1, 0, 8));
        campos.add(new JLabel("Nombre:"));
        campos.add(campoNombre);
        campos.add(new JLabel("Mazo:"));
        campos.add(comboMazo);
        panel.add(campos, BorderLayout.NORTH);

        // Espacio reservado para que la descripcion (2 lineas) no se corte
        descripcion.setVerticalAlignment(SwingConstants.TOP);
        descripcion.setPreferredSize(new Dimension(100, 45));
        panel.add(descripcion, BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearBotonJugar() {
        JButton boton = new JButton("Comenzar duelo");
        boton.setFont(new Font("SansSerif", Font.BOLD, 20));
        boton.addActionListener(e -> comenzar());

        JPanel panel = new JPanel();
        panel.add(boton);
        return panel;
    }

    // ---------- Comportamiento ----------

    /** Muestra la descripcion del mazo elegido. */
    private void mostrarDescripcion(JComboBox<String> combo, JLabel descripcion) {
        int indice = combo.getSelectedIndex();
        if (indice >= 0 && indice < descripciones.size()) {
            // <html> permite que el texto largo se divida en varias lineas
            descripcion.setText("<html>" + descripciones.get(indice) + "</html>");
        }
    }

    private void comenzar() {
        // El controlador valida los datos y avisa si hay algun error.
        ventana.enviarConfiguracion(new Configuracion(
                campoNombre1.getText().trim(), campoNombre2.getText().trim(),
                comboMazo1.getSelectedIndex(), comboMazo2.getSelectedIndex()));
    }
}
