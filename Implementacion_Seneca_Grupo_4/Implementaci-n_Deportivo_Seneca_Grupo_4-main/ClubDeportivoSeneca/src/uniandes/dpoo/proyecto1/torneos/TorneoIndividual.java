package uniandes.dpoo.proyecto1.torneos;

import uniandes.dpoo.proyecto1.individuales.InscripcionDisciplina;
import uniandes.dpoo.proyecto1.excepciones.InscripcionRechazadaException;
import java.time.LocalDate;
import uniandes.dpoo.proyecto1.excepciones.ReglaDominioException;
import uniandes.dpoo.proyecto1.individuales.DisciplinaIndividual;
import uniandes.dpoo.proyecto1.individuales.Modalidad;
import uniandes.dpoo.proyecto1.individuales.Nivel;
import uniandes.dpoo.proyecto1.usuarios.PerfilJugador;

/**
 * Torneo de una disciplina individual (ej. cuadro de tenis nivel Intermedio). En sencillos se inscriben
 * jugadores; en dobles, parejas. Es el único tipo de torneo en el que pueden jugar los empleados.
 */
public class TorneoIndividual extends Torneo
{
    private DisciplinaIndividual disciplina;
    private Nivel nivel;
    private Modalidad modalidad;

    public TorneoIndividual(String nombre, LocalDate fecha, int cupos, LocalDate fechaLimitePreferencial, Premiacion premiacion, DisciplinaIndividual disciplina, Nivel nivel, Modalidad modalidad)
    {
        super(nombre, fecha, cupos, fechaLimitePreferencial, premiacion);
        this.disciplina = disciplina;
        this.nivel = nivel;
        this.modalidad = modalidad;
    }

    public DisciplinaIndividual getDisciplina()
    {
        return disciplina;
    }

    public Nivel getNivel()
    {
        return nivel;
    }

    public Modalidad getModalidad()
    {
        return modalidad;
    }

    @Override
    public String describirCategoria()
    {
        return disciplina.getNombre() + " " + nivel + " - " + modalidad;
    }

    /**
     * RF-S-15 / RF-E-13 - Inscribirme a un torneo individual
     *
     * Solo para torneos de sencillos. El usuario del jugador debe estar disponible el día del torneo
     * (usuario.estaDisponibleParaTorneo(fecha): un empleado de turno no lo está). Luego sigue con las reglas
     * generales de inscripción.
     *
     * Reglas: RN-35, RN-43, RN-44 (y las de inscribirParticipante)
     */
    public InscripcionTorneo inscribirJugador(PerfilJugador jugador, LocalDate hoy) throws ReglaDominioException
    {
        if (modalidad != Modalidad.SENCILLOS)
        {
            throw new InscripcionRechazadaException("RN-43", "El torneo " + getNombre() + " es de dobles: hay que inscribirse en pareja");
        }
        revisarJugador(jugador);
        return inscribirParticipante(jugador, hoy);
    }

    /**
     * RF-S-15 / RF-E-13 - Inscribir una pareja a un torneo de dobles
     *
     * Solo para torneos de dobles. Los dos deben estar disponibles el día del torneo
     * (usuario.estaDisponibleParaTorneo(fecha)). Luego sigue con las reglas generales de inscripción.
     *
     * Reglas: RN-35, RN-43, RN-44 (y las de inscribirParticipante)
     */
    public InscripcionTorneo inscribirPareja(Pareja pareja, LocalDate hoy) throws ReglaDominioException
    {
        if (modalidad != Modalidad.DOBLES)
        {
            throw new InscripcionRechazadaException("RN-43", "El torneo " + getNombre() + " es de sencillos: cada jugador se inscribe solo");
        }
        if (pareja.getJugador1() == pareja.getJugador2())
        {
            throw new InscripcionRechazadaException("RN-46", "Una pareja son dos jugadores distintos");
        }
        revisarJugador(pareja.getJugador1());
        revisarJugador(pareja.getJugador2());
        return inscribirParticipante(pareja, hoy);
    }

    /**
     * RF-S-15 / RF-E-13 - Inscribirse a un torneo individual
     *
     * Lo que se revisa de cada jugador, venga solo o en pareja: que su perfil y usuario estén activos,
     * que esté disponible el día del torneo (un
     * empleado de turno no lo está) y que, si está inscrito en la disciplina, sea del nivel del torneo.
     * Quien no está inscrito en la disciplina (por ejemplo un invitado) entra con el nivel del torneo.
     *
     * Reglas: RN-35, RN-43, RN-44
     */
    private void revisarJugador(PerfilJugador jugador) throws ReglaDominioException
    {
        if (!jugador.isActivo() || !jugador.getUsuario().isActivo())
        {
            throw new InscripcionRechazadaException("RN-35", jugador.getNombre() + " no esta activo como jugador");
        }
        if (!jugador.getUsuario().estaDisponibleParaTorneo(getFecha()))
        {
            throw new InscripcionRechazadaException("RN-44", jugador.getNombre() + " esta de turno el dia del torneo");
        }
        for (InscripcionDisciplina inscripcion : disciplina.getInscripciones())
        {
            if (inscripcion.getJugador() == jugador && inscripcion.getNivel() != nivel)
            {
                throw new InscripcionRechazadaException("RN-43", jugador.getNombre() + " es de nivel " + inscripcion.getNivel() + " y el torneo es de nivel " + nivel);
            }
        }
    }
}
