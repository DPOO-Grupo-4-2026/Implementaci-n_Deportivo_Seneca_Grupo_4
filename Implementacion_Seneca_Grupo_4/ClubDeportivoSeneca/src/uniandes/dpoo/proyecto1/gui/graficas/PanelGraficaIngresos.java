package uniandes.dpoo.proyecto1.gui.graficas;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Map;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JTextField;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;
import uniandes.dpoo.proyecto1.administracion.Club;
import uniandes.dpoo.proyecto1.gui.Formato;

/**
 * Gráfica 2 (barras): ingresos de tienda, cafetería y mensualidades, sin impuestos, en 5 días seguidos.
 *
 * Filtros: el primer día de los 5 y el rubro (todos o uno solo). Por cada día se le pide al
 * GeneradorReportes el total sin impuestos de cada rubro, y cada rubro queda como una serie de barras.
 */
public class PanelGraficaIngresos extends PanelGrafica
{
    private static final int DIAS = 5;
    private static final DateTimeFormatter FORMATO_DIA = DateTimeFormatter.ofPattern("EEE dd/MM", Locale.forLanguageTag("es"));

    private JTextField campoInicio;
    private JComboBox<String> comboRubro;

    public PanelGraficaIngresos(Club club)
    {
        super(club, "Ingresos sin impuestos por rubro en 5 días (escriba la fecha y oprima Enter o Actualizar).");

        // Arranca mostrando los últimos 5 días con ventas
        campoInicio = new JTextField(reportes.fechaUltimaVenta().minusDays(DIAS - 1).toString(), 10);
        comboRubro = new JComboBox<String>(new String[] { "Todos", "Tienda", "Cafeteria", "Mensualidades" });

        agregarFiltro("Desde (AAAA-MM-DD):", campoInicio);
        agregarFiltro("Rubro:", comboRubro);
        actualizar();
    }

    @Override
    protected JComponent crearGrafica()
    {
        LocalDate inicio = leerFecha(campoInicio);
        if (inicio == null)
        {
            return mensaje("Escriba la fecha así: 2026-11-20");
        }
        String rubroEscogido = (String) comboRubro.getSelectedItem();

        DefaultCategoryDataset datos = new DefaultCategoryDataset();
        double total = 0;
        for (int i = 0; i < DIAS; i++)
        {
            LocalDate dia = inicio.plusDays(i);
            Map<String, Double> ingresos = reportes.ingresosSinImpuestosPorRubro(dia, dia);
            for (String rubro : ingresos.keySet())
            {
                if (rubroEscogido.equals("Todos") || rubroEscogido.equals(rubro))
                {
                    datos.addValue(ingresos.get(rubro), rubro, dia.format(FORMATO_DIA));
                    total = total + ingresos.get(rubro);
                }
            }
        }

        LocalDate fin = inicio.plusDays(DIAS - 1);
        String titulo = "Ingresos sin impuestos del " + inicio + " al " + fin + " (total " + Formato.pesos(total) + ")";
        JFreeChart grafica = ChartFactory.createBarChart(titulo, "Día", "Pesos", datos, PlotOrientation.VERTICAL, true, true, false);
        return panelDe(grafica);
    }
}
