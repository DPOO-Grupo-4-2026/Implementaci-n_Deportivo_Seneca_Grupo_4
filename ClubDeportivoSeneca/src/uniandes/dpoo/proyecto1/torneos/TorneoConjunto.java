package uniandes.dpoo.proyecto1.torneos;

import uniandes.dpoo.proyecto1.usuarios.Empleado;
import uniandes.dpoo.proyecto1.excepciones.InscripcionRechazadaException;
import java.time.LocalDate;
import uniandes.dpoo.proyecto1.conjunto.Categoria;
import uniandes.dpoo.proyecto1.conjunto.DeporteConjunto;
import uniandes.dpoo.proyecto1.conjunto.Equipo;
import uniandes.dpoo.proyecto1.excepciones.ReglaDominioException;
import uniandes.dpoo.proyecto1.usuarios.PerfilJugador;

/**
 * Torneo de un deporte de conjunto (ej. mini-campeonato de fútbol Sub-15). Aquí se inscriben equipos completos
 * del club que sean del mismo deporte y categoría del torneo.
 */
public class TorneoConjunto extends Torneo
{
    private DeporteConjunto deporte;
    private Categoria categoria;

    public TorneoConjunto(String nombre, LocalDate fecha, int cupos, LocalDate fechaLimitePreferencial, Premiacion premiacion, DeporteConjunto deporte, Categoria categoria)
    {
        super(nombre, fecha, cupos, fechaLimitePreferencial, premiacion);
        this.deporte = deporte;
        this.categoria = categoria;
    }

    public DeporteConjunto getDeporte()
    {
        return deporte;
    }

    public Categoria getCategoria()
    {
        return categoria;
    }

    @Override
    public String describirCategoria()
    {
        return deporte.getNombre() + " " + categoria.getNombre();
    }

    /**
     * RF-S-15 - Inscribir mi equipo a un torneo
     *
     * Quien inscribe debe ser jugador del equipo. El equipo debe ser del deporte y la categoría del torneo, y
     * no puede tener empleados entre sus jugadores (los empleados solo juegan torneos individuales). Si todo
     * está bien y cada jugador tiene su perfil y usuario activos, sigue con las reglas generales de inscripción.
     *
     * Reglas: RN-35, RN-42, RN-44 (y las de inscribirParticipante)
     */
    public InscripcionTorneo inscribirEquipo(Equipo equipo, PerfilJugador solicitante, LocalDate hoy) throws ReglaDominioException
    {
        if (!equipo.getJugadores().contains(solicitante))
        {
            throw new InscripcionRechazadaException("RN-42", "Solo un jugador del equipo " + equipo.getNombre() + " puede inscribirlo");
        }
        if (!equipo.isActivo() || equipo.getDeporte() != deporte || equipo.getCategoria() != categoria)
        {
            throw new InscripcionRechazadaException("RN-42", "El equipo " + equipo.getNombre() + " no puede jugar un torneo de " + describirCategoria());
        }
        for (PerfilJugador jugador : equipo.getJugadores())
        {
            if (!jugador.isActivo() || !jugador.getUsuario().isActivo())
            {
                throw new InscripcionRechazadaException("RN-35", jugador.getNombre() + " no esta activo como jugador");
            }
            if (jugador.getUsuario() instanceof Empleado)
            {
                throw new InscripcionRechazadaException("RN-44", jugador.getNombre() + " es empleado: los empleados solo juegan torneos individuales");
            }
        }
        return inscribirParticipante(equipo, hoy);
    }
}
