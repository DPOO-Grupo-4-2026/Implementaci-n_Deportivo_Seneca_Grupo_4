package uniandes.dpoo.proyecto1.gui.graficas;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.labels.StandardPieSectionLabelGenerator;
import org.jfree.chart.plot.PiePlot;
import org.jfree.data.general.DefaultPieDataset;
import uniandes.dpoo.proyecto1.administracion.Club;
import uniandes.dpoo.proyecto1.conjunto.Equipo;

/**
 * Gráfica 1 (pastel): victorias, derrotas y empates de un equipo en la temporada.
 *
 * Filtros: el equipo y el tipo de partido (todos, solo internos o solo de competencia). El conteo lo hace
 * GeneradorReportes.contarResultadosDeEquipo; este panel solo pasa el mapa a un DefaultPieDataset de
 * JFreeChart y lo muestra.
 */
public class PanelGraficaResultados extends PanelGrafica
{
    private List<Equipo> equipos;
    private JComboBox<String> comboEquipo;
    private JComboBox<String> comboTipo;

    public PanelGraficaResultados(Club club)
    {
        super(club, "Distribución de resultados de un equipo a lo largo de la temporada.");

        equipos = new ArrayList<Equipo>(club.getEquipos());
        comboEquipo = new JComboBox<String>();
        for (Equipo equipo : equipos)
        {
            comboEquipo.addItem(equipo.getNombre());
        }
        comboTipo = new JComboBox<String>(new String[] { "Todos", "Internos", "Competencias" });

        agregarFiltro("Equipo:", comboEquipo);
        agregarFiltro("Tipo de partido:", comboTipo);
        actualizar();
    }

    @Override
    protected JComponent crearGrafica()
    {
        if (equipos.isEmpty())
        {
            return mensaje("El club no tiene equipos.");
        }
        Equipo equipo = equipos.get(comboEquipo.getSelectedIndex());
        String tipo = (String) comboTipo.getSelectedItem();
        Map<String, Integer> conteo = reportes.contarResultadosDeEquipo(equipo, tipo);

        int total = 0;
        DefaultPieDataset<String> datos = new DefaultPieDataset<String>();
        for (String resultado : conteo.keySet())
        {
            datos.setValue(resultado, conteo.get(resultado));
            total = total + conteo.get(resultado);
        }
        if (total == 0)
        {
            return mensaje(equipo.getNombre() + " no tiene partidos jugados con ese filtro.");
        }

        JFreeChart grafica = ChartFactory.createPieChart(equipo.getNombre() + " - " + total + " partidos (" + tipo.toLowerCase() + ")", datos,
                true, true, false);
        PiePlot<?> plot = (PiePlot<?>) grafica.getPlot();
        plot.setSectionPaint("Victorias", new Color(76, 175, 80));
        plot.setSectionPaint("Derrotas", new Color(229, 57, 53));
        plot.setSectionPaint("Empates", new Color(158, 158, 158));
        // {0} = nombre, {1} = cantidad, {2} = porcentaje
        plot.setLabelGenerator(new StandardPieSectionLabelGenerator("{0}: {1} ({2})"));
        return panelDe(grafica);
    }
}
