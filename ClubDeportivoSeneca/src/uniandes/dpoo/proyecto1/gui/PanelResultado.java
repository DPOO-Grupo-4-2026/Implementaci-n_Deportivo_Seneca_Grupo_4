package uniandes.dpoo.proyecto1.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import uniandes.dpoo.proyecto1.excepciones.ReglaDominioException;

/**
 * La zona central donde cada opción muestra lo que consultó o lo que pasó. Arriba tiene una franja de
 * estado: verde cuando la operación salió bien y roja cuando el modelo la rechazó con una regla.
 */
public class PanelResultado extends JPanel
{
    private static final Color VERDE = new Color(220, 245, 225);
    private static final Color ROJO = new Color(250, 220, 220);

    private JLabel estado;
    private JTextArea texto;

    public PanelResultado()
    {
        setLayout(new BorderLayout());

        estado = new JLabel(" ");
        estado.setOpaque(true);
        estado.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        add(estado, BorderLayout.NORTH);

        texto = new JTextArea();
        texto.setEditable(false);
        texto.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        texto.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(new JScrollPane(texto), BorderLayout.CENTER);
    }

    public void limpiar()
    {
        texto.setText("");
        estado.setText(" ");
        estado.setBackground(getBackground());
    }

    public void titulo(String titulo)
    {
        texto.append(titulo.toUpperCase() + "\n");
        texto.append("=".repeat(Math.min(60, titulo.length())) + "\n");
    }

    public void subtitulo(String subtitulo)
    {
        texto.append("\n" + subtitulo + "\n");
        texto.append("-".repeat(Math.min(60, subtitulo.length())) + "\n");
    }

    public void linea(String linea)
    {
        texto.append(linea + "\n");
    }

    public void exito(String mensaje)
    {
        estado.setText("Listo: " + mensaje);
        estado.setBackground(VERDE);
        linea("");
        linea("[OK] " + mensaje);
    }

    /**
     * Muestra por qué el modelo no dejó hacer algo. El mensaje de la excepción ya trae el número de la regla.
     */
    public void rechazo(ReglaDominioException e)
    {
        estado.setText("No se pudo: " + e.getMessage());
        estado.setBackground(ROJO);
        linea("");
        linea("[NO SE PUDO] " + e.getMessage());
    }

    public void aviso(String mensaje)
    {
        linea("");
        linea(mensaje);
    }
}
