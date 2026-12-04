package uniandes.dpoo.proyecto1.gui;

import java.awt.Component;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import uniandes.dpoo.proyecto1.administracion.Club;
import uniandes.dpoo.proyecto1.conjunto.Equipo;
import uniandes.dpoo.proyecto1.conjunto.InscripcionEquipo;
import uniandes.dpoo.proyecto1.excepciones.ReglaDominioException;
import uniandes.dpoo.proyecto1.individuales.Modalidad;
import uniandes.dpoo.proyecto1.tienda.BonoDescuento;
import uniandes.dpoo.proyecto1.torneos.EstadoTorneo;
import uniandes.dpoo.proyecto1.torneos.InscripcionTorneo;
import uniandes.dpoo.proyecto1.torneos.Pareja;
import uniandes.dpoo.proyecto1.torneos.Torneo;
import uniandes.dpoo.proyecto1.torneos.TorneoConjunto;
import uniandes.dpoo.proyecto1.torneos.TorneoIndividual;
import uniandes.dpoo.proyecto1.usuarios.Empleado;
import uniandes.dpoo.proyecto1.usuarios.PerfilJugador;
import uniandes.dpoo.proyecto1.usuarios.Usuario;

/**
 * Las operaciones de torneos que comparten los usuarios que juegan: socios, empleados e invitados
 * (RF-S-15 a RF-S-18 y RF-E-13). Es el equivalente gráfico de OpcionesTorneos.menuJugador y menuEmpleado
 * de la consola, y evita repetir el mismo código en tres paneles.
 *
 * Quien usa esta clase le pasa el usuario; las reglas (cupos, fechas, turnos, tarifas, solo individuales para
 * empleados) las siguen aplicando Torneo, TorneoIndividual y TorneoConjunto. Aquí solo se piden datos y se
 * muestra el resultado.
 */
public class AccionesTorneos
{
    private Club club;
    private PanelResultado salida;
    private Component padre;
    private Usuario usuario;

    public AccionesTorneos(Club club, PanelResultado salida, Component padre, Usuario usuario)
    {
        this.club = club;
        this.salida = salida;
        this.padre = padre;
        this.usuario = usuario;
    }

    /**
     * Los empleados solo pueden jugar torneos individuales (RN-44).
     */
    private boolean soloIndividuales()
    {
        return usuario instanceof Empleado;
    }

    /**
     * Para jugar hace falta el perfil de jugador; si todavía no lo tiene, se le crea. Devuelve null si el
     * modelo no lo permite.
     */
    private PerfilJugador perfil()
    {
        if (usuario.getPerfilJugador() == null)
        {
            try
            {
                usuario.crearPerfilJugador();
            }
            catch (ReglaDominioException e)
            {
                salida.rechazo(e);
                return null;
            }
        }
        return usuario.getPerfilJugador();
    }

    /**
     * RF-S-17 - Consultar los torneos del club.
     */
    public void verTorneos()
    {
        salida.titulo("Torneos del club");
        if (club.getTorneos().isEmpty())
        {
            salida.linea("Todavía no hay torneos registrados.");
            return;
        }
        for (Torneo torneo : club.getTorneos())
        {
            salida.linea(torneo.getNombre() + " | " + torneo.getFecha() + " | " + Formato.bonito(torneo.getEstado())
                    + " | Inscripciones: " + torneo.getInscripciones().size());
        }
    }

    /**
     * Deja escoger un torneo. Si estado es null salen todos; si aplicarRestriccionEmpleado es true y el usuario es
     * empleado, solo salen los individuales (RN-44). Se aplica al inscribirse y al retirarse; el historial y la
     * lista general muestran todos los torneos.
     */
    private Torneo escogerTorneo(EstadoTorneo estado, String pregunta, boolean aplicarRestriccionEmpleado)
    {
        List<Torneo> opciones = new ArrayList<Torneo>();
        List<String> nombres = new ArrayList<String>();
        for (Torneo torneo : club.getTorneos())
        {
            if (estado != null && torneo.getEstado() != estado)
            {
                continue;
            }
            if (aplicarRestriccionEmpleado && soloIndividuales() && !(torneo instanceof TorneoIndividual))
            {
                continue;
            }
            opciones.add(torneo);
            nombres.add(torneo.getNombre() + " | " + torneo.getFecha() + " | " + Formato.bonito(torneo.getEstado()));
        }
        if (opciones.isEmpty())
        {
            salida.aviso("No hay torneos disponibles para esta opción.");
            return null;
        }
        int posicion = Dialogos.escoger(padre, pregunta, nombres);
        if (posicion < 0)
        {
            return null;
        }
        return opciones.get(posicion);
    }

    /**
     * RF-S-17 - Consultar el historial de un torneo.
     */
    public void verHistorial()
    {
        salida.titulo("Historial de torneos");
        Torneo torneo = escogerTorneo(null, "¿Qué torneo desea consultar?", false);
        if (torneo == null)
        {
            return;
        }
        salida.subtitulo(torneo.getNombre());
        salida.linea("Fecha: " + torneo.getFecha());
        salida.linea("Estado: " + Formato.bonito(torneo.getEstado()));
        salida.linea("Cupos preferenciales: " + torneo.contarCuposPreferenciales());
        salida.linea("Total recaudado: " + Formato.pesos(torneo.calcularTotalRecaudado()));
        salida.subtitulo("Participantes");
        if (torneo.getInscripciones().isEmpty())
        {
            salida.linea("Todavía no hay participantes inscritos.");
        }
        for (InscripcionTorneo inscripcion : torneo.getInscripciones())
        {
            String texto = inscripcion.getParticipante().getNombre() + " | Inscrito el " + inscripcion.getFecha();
            if (inscripcion.isPreferencial())
            {
                texto += " | Cupo preferencial";
            }
            salida.linea(texto);
        }
        if (torneo.getCampeon() != null)
        {
            salida.exito("Campeón: " + torneo.getCampeon().getNombre());
            salida.linea(torneo.getDescripcionPremio());
        }
    }

    /**
     * RF-S-15, RF-E-13 - Inscribirse en un torneo. Según el torneo se inscribe el jugador (sencillos), una
     * pareja (dobles, se pide el login del compañero) o un equipo del que sea miembro.
     */
    public void inscribirse()
    {
        salida.titulo("Inscribirme en un torneo");
        PerfilJugador perfil = perfil();
        if (perfil == null)
        {
            return;
        }
        Torneo torneo = escogerTorneo(EstadoTorneo.INSCRIPCIONES, "¿En qué torneo desea inscribirse?", true);
        if (torneo == null)
        {
            return;
        }
        try
        {
            InscripcionTorneo inscripcion;
            if (torneo instanceof TorneoConjunto)
            {
                List<Equipo> equipos = new ArrayList<Equipo>();
                List<String> nombres = new ArrayList<String>();
                for (InscripcionEquipo inscrito : perfil.consultarEquipos())
                {
                    equipos.add(inscrito.getEquipo());
                    nombres.add(inscrito.getEquipo().getNombre());
                }
                if (equipos.isEmpty())
                {
                    salida.aviso("No pertenece a ningún equipo activo que pueda inscribir.");
                    return;
                }
                int posicion = Dialogos.escoger(padre, "¿Qué equipo desea inscribir?", nombres);
                if (posicion < 0)
                {
                    return;
                }
                inscripcion = ((TorneoConjunto) torneo).inscribirEquipo(equipos.get(posicion), perfil, LocalDate.now());
            }
            else
            {
                TorneoIndividual individual = (TorneoIndividual) torneo;
                if (individual.getModalidad() == Modalidad.DOBLES)
                {
                    String login = Dialogos.texto(padre, "Ingrese el login de su pareja");
                    if (login == null)
                    {
                        return;
                    }
                    Usuario companero = club.buscarUsuario(login);
                    if (companero == null || companero.getPerfilJugador() == null)
                    {
                        salida.aviso("No existe un jugador con ese login o no tiene perfil de jugador.");
                        return;
                    }
                    inscripcion = individual.inscribirPareja(new Pareja(perfil, companero.getPerfilJugador()), LocalDate.now());
                }
                else
                {
                    inscripcion = individual.inscribirJugador(perfil, LocalDate.now());
                }
            }

            salida.exito("Quedó inscrito en " + torneo.getNombre() + ".");
            if (inscripcion.isPreferencial())
            {
                salida.linea("Obtuvo un cupo preferencial.");
            }
            if (inscripcion.getMontoPagado() > 0)
            {
                salida.linea("Valor de inscripción: " + Formato.pesos(inscripcion.getMontoPagado()) + " (se paga en la pasarela del club).");
            }
            else
            {
                salida.linea("La inscripción no tiene costo.");
            }
        }
        catch (ReglaDominioException e)
        {
            salida.rechazo(e);
        }
    }

    /**
     * RF-S-16 - Retirarse de un torneo mientras estén abiertas las inscripciones.
     */
    public void retirarse()
    {
        salida.titulo("Retirarme de un torneo");
        PerfilJugador perfil = perfil();
        if (perfil == null)
        {
            return;
        }
        Torneo torneo = escogerTorneo(EstadoTorneo.INSCRIPCIONES, "¿De qué torneo desea retirarse?", true);
        if (torneo == null)
        {
            return;
        }
        if (!Dialogos.confirmar(padre, "Si juega en pareja o en equipo, se retira todo el cupo. ¿Seguro?"))
        {
            return;
        }
        try
        {
            torneo.retirar(perfil);
            salida.exito("Se retiró del torneo " + torneo.getNombre() + ". El cupo quedó libre.");
        }
        catch (ReglaDominioException e)
        {
            salida.rechazo(e);
        }
    }

    /**
     * RF-S-18 - Consultar los bonos de descuento.
     */
    public void verBonos()
    {
        salida.titulo("Mis bonos de descuento");
        List<BonoDescuento> bonos = usuario.consultarBonosDisponibles();
        if (bonos.isEmpty())
        {
            salida.linea("No tiene bonos disponibles.");
            return;
        }
        for (BonoDescuento bono : bonos)
        {
            salida.linea(bono.getCodigo() + " | " + Math.round(bono.getPorcentaje() * 100) + "% | Ganado en " + bono.getNombreTorneo());
        }
        salida.linea("Se usan al pagar en la tienda o la cafetería (uno por compra, sin otro descuento).");
    }
}
