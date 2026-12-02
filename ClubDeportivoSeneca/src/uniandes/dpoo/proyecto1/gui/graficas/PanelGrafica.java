package uniandes.dpoo.proyecto1.gui.graficas;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.CategoryPlot;
import uniandes.dpoo.proyecto1.administracion.Club;
import uniandes.dpoo.proyecto1.administracion.GeneradorReportes;

/**
 * Lo que tienen en común todas las gráficas: una barra de filtros arriba, un botón "Actualizar" y la zona
 * donde se dibuja la gráfica.
 *
 * Cada gráfica concreta hereda de esta clase, agrega sus filtros con agregarFiltro y dice cómo se arma la
 * gráfica en crearGrafica. Cuando cambia un filtro (o se oprime "Actualizar"), este panel se entera porque
 * es el ActionListener de todos los filtros, y vuelve a pedir la gráfica con los datos actuales del club.
 * Así la gráfica nunca es una imagen fija: se calcula cada vez desde el modelo.
 */
public abstract class PanelGrafica extends JPanel implements ActionListener
{
    protected Club club;
    protected GeneradorReportes reportes;

    private JPanel panelFiltros;
    private JPanel zonaGrafica;

    /**
     * Mientras se llenan los combos por código se pone en true, para que esos cambios no redibujen la
     * gráfica a medias.
     */
    protected boolean llenandoFiltros;

    public PanelGrafica(Club club, String explicacion)
    {
        this.club = club;
        this.reportes = new GeneradorReportes(club);
        setLayout(new BorderLayout());

        JPanel arriba = new JPanel(new BorderLayout());
        arriba.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        arriba.add(new JLabel(explicacion), BorderLayout.NORTH);
        panelFiltros = new JPanel(new FlowLayout(FlowLayout.LEFT));
        arriba.add(panelFiltros, BorderLayout.CENTER);
        JButton actualizar = new JButton("Actualizar");
        actualizar.addActionListener(this);
        arriba.add(actualizar, BorderLayout.EAST);
        add(arriba, BorderLayout.NORTH);

        zonaGrafica = new JPanel(new BorderLayout());
        add(zonaGrafica, BorderLayout.CENTER);
    }

    protected void agregarFiltro(String etiqueta, JComboBox<String> combo)
    {
        panelFiltros.add(new JLabel(etiqueta));
        panelFiltros.add(combo);
        combo.addActionListener(this);
    }

    protected void agregarFiltro(String etiqueta, JTextField campo)
    {
        panelFiltros.add(new JLabel(etiqueta));
        panelFiltros.add(campo);
        campo.addActionListener(this); // Enter en el campo también actualiza
    }

    @Override
    public void actionPerformed(ActionEvent e)
    {
        if (!llenandoFiltros)
        {
            actualizar();
        }
    }

    /**
     * Borra la gráfica que había y pone una nueva, calculada con los filtros de este momento.
     */
    public void actualizar()
    {
        zonaGrafica.removeAll();
        zonaGrafica.add(crearGrafica(), BorderLayout.CENTER);
        zonaGrafica.revalidate();
        zonaGrafica.repaint();
    }

    /**
     * Cada gráfica arma aquí su componente a partir de los filtros y de los datos del club.
     */
    protected abstract JComponent crearGrafica();

    /**
     * Mete una gráfica de JFreeChart en un ChartPanel (que es un JPanel) con fondo blanco y líneas guía
     * grises. Las tres gráficas de JFreeChart pasan por aquí para verse iguales.
     */
    protected ChartPanel panelDe(JFreeChart grafica)
    {
        grafica.setBackgroundPaint(Color.WHITE);
        grafica.getPlot().setBackgroundPaint(Color.WHITE);
        if (grafica.getPlot() instanceof CategoryPlot)
        {
            CategoryPlot plot = (CategoryPlot) grafica.getPlot();
            plot.setRangeGridlinePaint(Color.LIGHT_GRAY);
        }
        return new ChartPanel(grafica);
    }

    /**
     * Un texto centrado para cuando los filtros no dejan nada que graficar.
     */
    protected JComponent mensaje(String texto)
    {
        return new JLabel(texto, JLabel.CENTER);
    }

    /**
     * Lee una fecha de un campo de texto. Devuelve null si está mal escrita.
     */
    protected LocalDate leerFecha(JTextField campo)
    {
        try
        {
            return LocalDate.parse(campo.getText().trim());
        }
        catch (DateTimeParseException e)
        {
            return null;
        }
    }
}
