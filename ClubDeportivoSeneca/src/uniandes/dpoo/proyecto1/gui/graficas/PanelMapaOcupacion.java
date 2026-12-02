package uniandes.dpoo.proyecto1.gui.graficas;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JTextField;
import uniandes.dpoo.proyecto1.administracion.Club;
import uniandes.dpoo.proyecto1.individuales.DisciplinaIndividual;

/**
 * Gráfica complementaria: ¿a qué horas se llena el club?
 *
 * Las gráficas base dicen cómo le va a un equipo, cuánto se vende y cómo sube un ranking, pero ninguna dice
 * cuándo se usan las instalaciones. Este mapa cruza día de la semana y hora, y sirve para decidir dónde
 * poner más turnos de personal (la regla de cobertura mínima RN-37) o dónde quedan horas libres para
 * ofrecer.
 *
 * Filtros: la disciplina (o todas) y el periodo.
 */
public class PanelMapaOcupacion extends PanelGrafica
{
    private List<DisciplinaIndividual> disciplinas;
    private JComboBox<String> comboDisciplina;
    private JTextField campoDesde;
    private JTextField campoHasta;

    public PanelMapaOcupacion(Club club)
    {
        super(club, "Ocupación por día y hora: reservas de canchas y sesiones de entrenamiento (dibujado con Java2D).");

        disciplinas = new ArrayList<DisciplinaIndividual>(club.getDisciplinas());
        comboDisciplina = new JComboBox<String>();
        comboDisciplina.addItem("Todas (con entrenamientos)");
        for (DisciplinaIndividual disciplina : disciplinas)
        {
            comboDisciplina.addItem(disciplina.getNombre());
        }
        campoDesde = new JTextField(LocalDate.now().minusWeeks(8).toString(), 10);
        campoHasta = new JTextField(LocalDate.now().plusWeeks(4).toString(), 10);

        agregarFiltro("Disciplina:", comboDisciplina);
        agregarFiltro("Desde:", campoDesde);
        agregarFiltro("Hasta:", campoHasta);
        actualizar();
    }

    @Override
    protected JComponent crearGrafica()
    {
        LocalDate desde = leerFecha(campoDesde);
        LocalDate hasta = leerFecha(campoHasta);
        if (desde == null || hasta == null)
        {
            return mensaje("Escriba las fechas así: 2026-11-20");
        }
        // La primera opción del combo es "Todas": en ese caso se manda null
        DisciplinaIndividual disciplina = null;
        if (comboDisciplina.getSelectedIndex() > 0)
        {
            disciplina = disciplinas.get(comboDisciplina.getSelectedIndex() - 1);
        }
        int[][] ocupacion = reportes.ocupacionPorDiaYHora(desde, hasta, disciplina);
        return new MapaOcupacion(ocupacion, club.getHoraApertura().getHour());
    }
}
