package uniandes.dpoo.proyecto1.gui.graficas;

import java.awt.BorderLayout;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import uniandes.dpoo.proyecto1.administracion.Club;

/**
 * Las cuatro gráficas del administrador, una por pestaña. Las tres primeras usan JFreeChart y la cuarta
 * está dibujada con Java2D.
 */
public class PanelGraficas extends JPanel
{
    public PanelGraficas(Club club)
    {
        setLayout(new BorderLayout());
        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("Resultados (pastel)", new PanelGraficaResultados(club));
        pestanas.addTab("Ingresos (barras)", new PanelGraficaIngresos(club));
        pestanas.addTab("Ranking (líneas)", new PanelGraficaRanking(club));
        pestanas.addTab("Ocupación (complementaria)", new PanelMapaOcupacion(club));
        add(pestanas, BorderLayout.CENTER);
    }
}
