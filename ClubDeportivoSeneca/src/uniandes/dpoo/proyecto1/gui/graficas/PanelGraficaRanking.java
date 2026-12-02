package uniandes.dpoo.proyecto1.gui.graficas;

import java.awt.event.ActionEvent;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JTextField;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.LineAndShapeRenderer;
import org.jfree.data.category.DefaultCategoryDataset;
import uniandes.dpoo.proyecto1.administracion.Club;
import uniandes.dpoo.proyecto1.individuales.AjusteRanking;
import uniandes.dpoo.proyecto1.individuales.DisciplinaIndividual;
import uniandes.dpoo.proyecto1.individuales.InscripcionDisciplina;
import uniandes.dpoo.proyecto1.usuarios.PerfilJugador;

/**
 * Gráfica 3 (líneas): cómo cambió el puntaje de ranking de un jugador de disciplina individual, partido a
 * partido, durante varias semanas.
 *
 * Filtros: la disciplina, el jugador y el periodo. Cuando cambia la disciplina se vuelve a llenar la lista
 * de jugadores con los inscritos en ella.
 *
 * El administrador puede ver a cualquier jugador. El socio usa este mismo panel, pero creado con su propio
 * perfil: así solo se ve a sí mismo.
 */
public class PanelGraficaRanking extends PanelGrafica
{
    private PerfilJugador soloEste;

    private List<DisciplinaIndividual> disciplinas;
    private List<InscripcionDisciplina> inscripciones;
    private JComboBox<String> comboDisciplina;
    private JComboBox<String> comboJugador;
    private JTextField campoDesde;
    private JTextField campoHasta;

    /**
     * Para el administrador: todos los jugadores de todas las disciplinas.
     */
    public PanelGraficaRanking(Club club)
    {
        this(club, null);
    }

    /**
     * Si soloEste no es null, la lista de jugadores solo lo tiene a él (es la gráfica del socio).
     */
    public PanelGraficaRanking(Club club, PerfilJugador soloEste)
    {
        super(club, "Evolución del puntaje de ranking de un jugador, partido a partido.");
        this.soloEste = soloEste;

        // El socio solo ve las disciplinas en las que está inscrito
        disciplinas = new ArrayList<DisciplinaIndividual>();
        if (soloEste == null)
        {
            disciplinas.addAll(club.getDisciplinas());
        }
        else
        {
            for (InscripcionDisciplina inscripcion : soloEste.getInscripcionesDisciplina())
            {
                disciplinas.add(inscripcion.getDisciplina());
            }
        }
        inscripciones = new ArrayList<InscripcionDisciplina>();
        comboDisciplina = new JComboBox<String>();
        for (DisciplinaIndividual disciplina : disciplinas)
        {
            comboDisciplina.addItem(disciplina.getNombre());
        }
        comboJugador = new JComboBox<String>();
        campoDesde = new JTextField(LocalDate.now().minusMonths(6).toString(), 10);
        campoHasta = new JTextField(LocalDate.now().toString(), 10);

        agregarFiltro("Disciplina:", comboDisciplina);
        agregarFiltro("Jugador:", comboJugador);
        agregarFiltro("Desde:", campoDesde);
        agregarFiltro("Hasta:", campoHasta);
        llenarJugadores();
        actualizar();
    }

    /**
     * Pone en el combo de jugadores los inscritos en la disciplina escogida.
     */
    private void llenarJugadores()
    {
        llenandoFiltros = true;
        comboJugador.removeAllItems();
        inscripciones.clear();
        if (!disciplinas.isEmpty())
        {
            DisciplinaIndividual disciplina = disciplinas.get(comboDisciplina.getSelectedIndex());
            for (InscripcionDisciplina inscripcion : disciplina.getInscripciones())
            {
                if (soloEste == null || inscripcion.getJugador() == soloEste)
                {
                    inscripciones.add(inscripcion);
                    comboJugador.addItem(inscripcion.getJugador().getUsuario().getNombre());
                }
            }
        }
        llenandoFiltros = false;
    }

    @Override
    public void actionPerformed(ActionEvent e)
    {
        // Si cambió la disciplina, primero se actualiza la lista de jugadores
        if (e.getSource() == comboDisciplina && !llenandoFiltros)
        {
            llenarJugadores();
        }
        super.actionPerformed(e);
    }

    @Override
    protected JComponent crearGrafica()
    {
        if (inscripciones.isEmpty() || comboJugador.getSelectedIndex() < 0)
        {
            return mensaje("No hay jugadores inscritos en esta disciplina.");
        }
        LocalDate desde = leerFecha(campoDesde);
        LocalDate hasta = leerFecha(campoHasta);
        if (desde == null || hasta == null)
        {
            return mensaje("Escriba las fechas así: 2026-11-20");
        }
        InscripcionDisciplina inscripcion = inscripciones.get(comboJugador.getSelectedIndex());
        List<AjusteRanking> ajustes = reportes.evolucionDeRanking(inscripcion, desde, hasta);
        if (ajustes.isEmpty())
        {
            return mensaje("Este jugador no tiene partidos de práctica cerrados en ese periodo.");
        }

        String nombre = inscripcion.getJugador().getUsuario().getNombre();
        DefaultCategoryDataset datos = new DefaultCategoryDataset();
        // El primer punto es el puntaje antes del primer partido del periodo
        datos.addValue(ajustes.get(0).getPuntajeAntes(), nombre, "Inicio");
        for (AjusteRanking ajuste : ajustes)
        {
            // La etiqueta es el día; si ese día jugó dos veces, al segundo se le agrega el partido para no repetir
            String etiqueta = ajuste.getFecha().getDayOfMonth() + "/" + ajuste.getFecha().getMonthValue();
            if (datos.getColumnKeys().contains(etiqueta))
            {
                etiqueta = etiqueta + " " + ajuste.getPartido().getId();
            }
            datos.addValue(ajuste.getPuntajeDespues(), nombre, etiqueta);
        }

        JFreeChart grafica = ChartFactory.createLineChart("Ranking de " + nombre + " en " + inscripcion.getDisciplina().getNombre(), "Partido",
                "Puntaje", datos, PlotOrientation.VERTICAL, false, true, false);
        CategoryPlot plot = grafica.getCategoryPlot();
        ((NumberAxis) plot.getRangeAxis()).setAutoRangeIncludesZero(false);
        LineAndShapeRenderer renderer = (LineAndShapeRenderer) plot.getRenderer();
        renderer.setDefaultShapesVisible(true);
        return panelDe(grafica);
    }
}
