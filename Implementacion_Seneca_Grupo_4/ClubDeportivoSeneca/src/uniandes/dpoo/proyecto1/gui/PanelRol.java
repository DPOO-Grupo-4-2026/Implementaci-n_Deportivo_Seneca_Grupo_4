package uniandes.dpoo.proyecto1.gui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import uniandes.dpoo.proyecto1.administracion.Club;

/**
 * La pantalla de un usuario que ya inició sesión. Es igual para los tres roles:
 *
 * - Arriba (NORTH): quién está conectado y el botón para cerrar sesión.
 * - A la izquierda (WEST): los botones de las opciones, agrupados por secciones.
 * - En el centro (CENTER): un CardLayout que muestra el PanelResultado o, cuando hace falta, otro panel
 *   (por ejemplo, las gráficas del administrador).
 *
 * Cada rol hereda de esta clase, agrega sus botones con agregarOpcion y dice qué hace cada uno en
 * ejecutarOpcion. Este panel es el ActionListener de todos sus botones: es el patrón Observador de Swing,
 * donde el botón avisa y el panel decide qué hacer.
 */
public abstract class PanelRol extends JPanel implements ActionListener
{
    private static final String CERRAR_SESION = "CERRAR_SESION";
    private static final String TARJETA_RESULTADO = "RESULTADO";
    private static final String TARJETA_OTRA = "OTRA";

    protected VentanaPrincipal ventana;
    protected Club club;
    protected PanelResultado resultado;

    private JPanel panelOpciones;
    private JPanel centro;
    private CardLayout tarjetas;
    private JComponent otroPanel;

    public PanelRol(VentanaPrincipal ventana, Club club, String quien)
    {
        this.ventana = ventana;
        this.club = club;
        setLayout(new BorderLayout());

        // Encabezado
        JPanel encabezado = new JPanel(new BorderLayout());
        encabezado.setBackground(new Color(30, 60, 110));
        encabezado.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        JLabel titulo = new JLabel(club.getNombre() + "  |  " + quien);
        titulo.setForeground(Color.WHITE);
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 16f));
        encabezado.add(titulo, BorderLayout.CENTER);
        JButton cerrar = new JButton("Cerrar sesión");
        cerrar.setActionCommand(CERRAR_SESION);
        cerrar.addActionListener(this);
        encabezado.add(cerrar, BorderLayout.EAST);
        add(encabezado, BorderLayout.NORTH);

        // Opciones a la izquierda, una debajo de la otra
        panelOpciones = new JPanel();
        panelOpciones.setLayout(new BoxLayout(panelOpciones, BoxLayout.Y_AXIS));
        panelOpciones.setBorder(BorderFactory.createEmptyBorder(5, 8, 5, 8));
        JScrollPane scroll = new JScrollPane(panelOpciones, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setPreferredSize(new Dimension(330, 0));
        add(scroll, BorderLayout.WEST);

        // Centro con dos tarjetas
        tarjetas = new CardLayout();
        centro = new JPanel(tarjetas);
        resultado = new PanelResultado();
        centro.add(resultado, TARJETA_RESULTADO);
        add(centro, BorderLayout.CENTER);
    }

    /**
     * Un título pequeño para separar grupos de botones.
     */
    protected void agregarSeccion(String nombre)
    {
        JLabel etiqueta = new JLabel(nombre);
        etiqueta.setFont(etiqueta.getFont().deriveFont(Font.BOLD));
        etiqueta.setBorder(BorderFactory.createEmptyBorder(12, 2, 4, 2));
        panelOpciones.add(etiqueta);
    }

    /**
     * Agrega un botón. El comando es el texto con el que ejecutarOpcion reconoce cuál se oprimió.
     */
    protected void agregarOpcion(String texto, String comando)
    {
        JButton boton = new JButton(texto);
        boton.setActionCommand(comando);
        boton.addActionListener(this);
        boton.setAlignmentX(LEFT_ALIGNMENT);
        boton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        boton.setHorizontalAlignment(JButton.LEFT);
        panelOpciones.add(boton);
    }

    /**
     * Pone en el centro un panel distinto al de resultados, por ejemplo el de las gráficas.
     */
    protected void mostrarEnCentro(JComponent panel)
    {
        if (otroPanel != null)
        {
            centro.remove(otroPanel);
        }
        otroPanel = panel;
        centro.add(panel, TARJETA_OTRA);
        tarjetas.show(centro, TARJETA_OTRA);
    }

    @Override
    public void actionPerformed(ActionEvent e)
    {
        String comando = e.getActionCommand();
        if (comando.equals(CERRAR_SESION))
        {
            ventana.cerrarSesion();
        }
        else
        {
            // Antes de cada opción se limpia y se vuelve a mostrar la zona de resultados
            resultado.limpiar();
            tarjetas.show(centro, TARJETA_RESULTADO);
            ejecutarOpcion(comando);
        }
    }

    /**
     * Lo que hace cada botón del rol.
     */
    protected abstract void ejecutarOpcion(String comando);
}
