package uniandes.dpoo.proyecto1.usuarios;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import uniandes.dpoo.proyecto1.administracion.Turno;
import uniandes.dpoo.proyecto1.tienda.CodigoDescuento;

/**
 * Personal del club. Agrupa lo común de entrenadores y fisioterapeutas.
 */
public abstract class Empleado extends Usuario
{
    private CodigoDescuento codigoDescuento;
    private List<Turno> turnos;

    public Empleado(String login, String password, String nombre, LocalDate fechaNacimiento)
    {
        super(login, password, nombre, fechaNacimiento);
        this.turnos = new ArrayList<Turno>();
    }

    @Override
    public CodigoDescuento getCodigoDescuento()
    {
        return codigoDescuento;
    }

    public void setCodigoDescuento(CodigoDescuento codigoDescuento)
    {
        this.codigoDescuento = codigoDescuento;
    }

    public List<Turno> getTurnos()
    {
        return turnos;
    }

    public void agregarTurno(Turno turno)
    {
        turnos.add(turno);
    }

    /**
     * RF-E-13 - Inscribirme a un torneo individual / RF-A-09 - Aprobar cambios de turno
     *
     * Dice si el empleado tiene algún turno el día de la semana en que cae esa fecha. Lo pregunta el torneo
     * cuando el empleado se inscribe, y el club cuando aprueba un cambio de turno.
     *
     * Reglas: RN-44
     */
    public boolean estaDeTurno(LocalDate fecha)
    {
        DayOfWeek dia = fecha.getDayOfWeek();
        for (Turno turno : getTurnos())
        {
            if (turno.getDia() == dia)
            {
                return true;
            }
        }
        return false;
    }

    /**
     * RF-E-13 - Inscribirme a un torneo individual
     *
     * Un empleado solo está disponible para un torneo si no está de turno ese día.
     *
     * Reglas: RN-44
     */
    @Override
    public boolean estaDisponibleParaTorneo(LocalDate fecha)
    {
        return !estaDeTurno(fecha);
    }
}
