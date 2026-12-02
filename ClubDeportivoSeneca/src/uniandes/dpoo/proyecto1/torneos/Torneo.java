package uniandes.dpoo.proyecto1.torneos;

import uniandes.dpoo.proyecto1.excepciones.InscripcionRechazadaException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import uniandes.dpoo.proyecto1.excepciones.ReglaDominioException;
import uniandes.dpoo.proyecto1.usuarios.PerfilJugador;

/**
 * Un torneo interno del club. Sabe sus cupos, quiénes están inscritos y en qué estado está, y con eso decide
 * si alguien puede entrar o salir. Lo que depende de si es de conjunto o individual lo resuelven las
 * subclases; lo que depende de si es recreativo o competitivo lo resuelve su premiación; las rondas y los
 * encuentros los lleva su cuadro de eliminación.
 */
public abstract class Torneo
{
    public static final double PORCENTAJE_PREFERENCIAL = 0.20;

    private String nombre;
    private LocalDate fecha;
    private int cupos;
    private LocalDate fechaLimitePreferencial;
    private EstadoTorneo estado;
    private Premiacion premiacion;
    private List<Participante> preferentes;
    private List<InscripcionTorneo> inscripciones;
    private CuadroEliminacion cuadro;
    private String descripcionPremio;

    public Torneo(String nombre, LocalDate fecha, int cupos, LocalDate fechaLimitePreferencial, Premiacion premiacion)
    {
        this.nombre = nombre;
        this.fecha = fecha;
        this.cupos = cupos;
        this.fechaLimitePreferencial = fechaLimitePreferencial;
        this.premiacion = premiacion;
        this.estado = EstadoTorneo.INSCRIPCIONES;
        this.preferentes = new ArrayList<Participante>();
        this.inscripciones = new ArrayList<InscripcionTorneo>();
        this.cuadro = new CuadroEliminacion();
        this.descripcionPremio = null;
    }

    public String getNombre()
    {
        return nombre;
    }

    public LocalDate getFecha()
    {
        return fecha;
    }

    public int getCupos()
    {
        return cupos;
    }

    public LocalDate getFechaLimitePreferencial()
    {
        return fechaLimitePreferencial;
    }

    public EstadoTorneo getEstado()
    {
        return estado;
    }

    /**
     * Pone el estado sin revisar reglas. Solo la usa la persistencia al cargar; el resto del programa cambia
     * el estado con iniciar() y registrarResultado().
     */
    public void setEstado(EstadoTorneo estado)
    {
        this.estado = estado;
    }

    public Premiacion getPremiacion()
    {
        return premiacion;
    }

    public List<Participante> getPreferentes()
    {
        return Collections.unmodifiableList(preferentes);
    }

    /**
     * RF-A-13 - Crear un torneo
     *
     * El club, que conoce los rankings, le dice al torneo quiénes tienen derecho a los cupos preferenciales.
     * También la usa la persistencia al cargar.
     */
    public void setPreferentes(List<Participante> preferentes)
    {
        this.preferentes = new ArrayList<Participante>(preferentes);
    }

    public List<InscripcionTorneo> getInscripciones()
    {
        return Collections.unmodifiableList(inscripciones);
    }

    /**
     * Agrega una inscripción sin revisar reglas. Solo la usa la persistencia al cargar.
     */
    public void agregarInscripcion(InscripcionTorneo inscripcion)
    {
        inscripciones.add(inscripcion);
    }

    public CuadroEliminacion getCuadro()
    {
        return cuadro;
    }

    public String getDescripcionPremio()
    {
        return descripcionPremio;
    }

    /**
     * Pone la descripción del premio sin revisar reglas. Solo la usa la persistencia al cargar.
     */
    public void setDescripcionPremio(String descripcionPremio)
    {
        this.descripcionPremio = descripcionPremio;
    }

    /**
     * Texto corto con el deporte o disciplina y la categoría o nivel, para las listas de la consola.
     * Ej: "Fútbol Sub-15" o "Tenis Intermedio - Dobles".
     */
    public abstract String describirCategoria();

    // ------------------------------------------------------------------
    // Cupos
    // ------------------------------------------------------------------

    /**
     * RF-A-13 - Crear un torneo
     *
     * Cuántos cupos se reservan para los mejores de la categoría: el 20% redondeado hacia arriba.
     *
     * Reglas: RN-40
     */
    public int contarCuposPreferenciales()
    {
        return (int) Math.ceil(cupos * PORCENTAJE_PREFERENCIAL);
    }

    /**
     * RF-S-15 / RF-E-13 - Inscribirse a un torneo
     *
     * Dice si el participante tiene derecho a un cupo preferencial. Un jugador solo tiene derecho si está en
     * la lista de preferentes; una pareja, si alguno de los dos está; un equipo, si el equipo está.
     *
     * Reglas: RN-40
     */
    public boolean tieneDerechoPreferencial(Participante participante)
    {
        if (preferentes.contains(participante))
        {
            return true;
        }
        for (PerfilJugador jugador : participante.getJugadores())
        {
            if (preferentes.contains(jugador))
            {
                return true;
            }
        }
        return false;
    }

    /**
     * RF-S-15 / RF-S-17 - Inscribirse y consultar torneos
     *
     * Cuántos cupos quedan libres para este participante en la fecha dada. Antes de la fecha límite, quien no
     * tiene derecho preferencial solo ve los cupos regulares; desde la fecha límite todos los cupos libres son
     * regulares.
     *
     * Reglas: RN-40, RN-41
     */
    public int contarCuposDisponiblesPara(Participante participante, LocalDate hoy)
    {
        int libres = cupos - inscripciones.size();
        // Desde la fecha límite todos los cupos libres son regulares (RN-41)
        if (!hoy.isBefore(fechaLimitePreferencial) || tieneDerechoPreferencial(participante))
        {
            return libres;
        }
        // Antes de la fecha límite, quien no tiene derecho no puede usar los preferenciales que siguen libres
        int preferencialesLibres = contarCuposPreferenciales() - contarPreferencialesOcupados();
        return Math.max(0, libres - preferencialesLibres);
    }

    /**
     * Busca la inscripción de un participante. Devuelve null si no está inscrito.
     */
    public InscripcionTorneo buscarInscripcion(Participante participante)
    {
        for (InscripcionTorneo inscripcion : inscripciones)
        {
            if (inscripcion.getParticipante() == participante)
            {
                return inscripcion;
            }
        }
        return null;
    }

    /**
     * RF-S-16 - Retirarse de un torneo
     *
     * Busca la inscripción en la que juega este jugador, sea solo, en una pareja o en un equipo. Devuelve null
     * si no juega en el torneo.
     */
    public InscripcionTorneo buscarInscripcionDeJugador(PerfilJugador jugador)
    {
        for (InscripcionTorneo inscripcion : inscripciones)
        {
            for (PerfilJugador inscrito : inscripcion.getParticipante().getJugadores())
            {
                if (inscrito == jugador)
                {
                    return inscripcion;
                }
            }
        }
        return null;
    }

    // ------------------------------------------------------------------
    // Inscripción y retiro
    // ------------------------------------------------------------------

    /**
     * RF-S-15 / RF-E-13 - Inscribirse a un torneo
     *
     * Las reglas que valen para cualquier torneo. Las subclases revisan primero lo suyo (tipo de participante,
     * categoría, nivel, empleados) y luego llaman este método.
     * El torneo debe estar en inscripciones, ningún jugador puede quedar dos veces y debe haber cupo para
     * este participante. Si todo está bien, queda la inscripción con la tarifa que dice la premiación.
     *
     * Reglas: RN-39, RN-40, RN-41, RN-46
     */
    protected InscripcionTorneo inscribirParticipante(Participante participante, LocalDate hoy) throws ReglaDominioException
    {
        if (estado != EstadoTorneo.INSCRIPCIONES)
        {
            throw new InscripcionRechazadaException("RN-39", "El torneo " + nombre + " ya no recibe inscripciones");
        }
        for (PerfilJugador jugador : participante.getJugadores())
        {
            if (buscarInscripcionDeJugador(jugador) != null)
            {
                throw new InscripcionRechazadaException("RN-46", jugador.getNombre() + " ya esta inscrito en el torneo " + nombre);
            }
        }
        if (contarCuposDisponiblesPara(participante, hoy) <= 0)
        {
            throw new InscripcionRechazadaException("RN-40", "No hay cupos disponibles para " + participante.getNombre() + " en el torneo " + nombre);
        }

        // Toma un cupo preferencial solo si tiene derecho, todavía no llega la fecha límite y queda alguno libre
        boolean preferencial = tieneDerechoPreferencial(participante) && hoy.isBefore(fechaLimitePreferencial)
                && contarPreferencialesOcupados() < contarCuposPreferenciales();
        double monto = premiacion.calcularTarifa(participante);
        InscripcionTorneo inscripcion = new InscripcionTorneo(participante, hoy, preferencial, monto);
        inscripciones.add(inscripcion);
        return inscripcion;
    }

    /**
     * RF-S-16 - Retirarse de un torneo
     *
     * El jugador que pide salir saca del torneo al participante en el que juega (él solo, su pareja o su
     * equipo) y libera ese cupo. Solo se puede mientras el torneo esté en inscripciones. Si el jugador no está
     * en el torneo, se rechaza.
     *
     * Reglas: RN-39
     */
    public void retirar(PerfilJugador solicitante) throws ReglaDominioException
    {
        if (estado != EstadoTorneo.INSCRIPCIONES)
        {
            throw new InscripcionRechazadaException("RN-39", "Las inscripciones del torneo " + nombre + " ya estan cerradas");
        }
        InscripcionTorneo inscripcion = buscarInscripcionDeJugador(solicitante);
        if (inscripcion == null)
        {
            throw new InscripcionRechazadaException("RN-39", solicitante.getNombre() + " no esta inscrito en el torneo " + nombre);
        }
        inscripciones.remove(inscripcion);
    }

    /**
     * RF-A-15 / RF-S-17 - Premio y consulta
     *
     * Suma lo que han pagado los inscritos.
     */
    public double calcularTotalRecaudado()
    {
        double total = 0;
        for (InscripcionTorneo inscripcion : inscripciones)
        {
            total = total + inscripcion.getMontoPagado();
        }
        return total;
    }

    // ------------------------------------------------------------------
    // Desarrollo del torneo
    // ------------------------------------------------------------------

    /**
     * RF-A-14 - Iniciar un torneo
     *
     * Cierra las inscripciones y le pide al cuadro que arme la primera ronda con los inscritos en orden. El
     * torneo debe estar en inscripciones, tener al menos 2 inscritos y no se puede iniciar antes de su fecha.
     *
     * Reglas: RN-39, RN-50
     */
    public void iniciar(LocalDate hoy) throws ReglaDominioException
    {
        if (estado != EstadoTorneo.INSCRIPCIONES)
        {
            throw new ReglaDominioException("RN-39", "El torneo " + nombre + " ya inicio");
        }
        if (hoy.isBefore(fecha))
        {
            throw new ReglaDominioException("RN-50", "El torneo " + nombre + " empieza el " + fecha);
        }
        if (inscripciones.size() < 2)
        {
            throw new ReglaDominioException("RN-50", "Se necesitan al menos 2 inscritos para iniciar el torneo " + nombre);
        }
        List<Participante> participantes = new ArrayList<Participante>();
        for (InscripcionTorneo inscripcion : inscripciones)
        {
            participantes.add(inscripcion.getParticipante());
        }
        cuadro.armarPrimeraRonda(participantes);
        estado = EstadoTorneo.EN_CURSO;
    }

    /**
     * RF-A-15 - Registrar el resultado de un encuentro
     *
     * El torneo debe estar en curso. Le pasa el resultado al cuadro; si con eso el cuadro ya tiene campeón, se
     * le entrega el premio (y se guarda su descripción) y el torneo queda finalizado.
     *
     * Reglas: RN-47, RN-48, RN-49
     */
    public void registrarResultado(Encuentro encuentro, Participante ganador) throws ReglaDominioException
    {
        if (estado != EstadoTorneo.EN_CURSO)
        {
            throw new ReglaDominioException("RN-49", "El torneo " + nombre + " no esta en curso");
        }
        cuadro.registrarResultado(encuentro, ganador);
        Participante campeon = cuadro.getCampeon();
        if (campeon != null)
        {
            descripcionPremio = premiacion.entregarPremio(campeon, calcularTotalRecaudado(), nombre);
            estado = EstadoTorneo.FINALIZADO;
        }
    }

    /**
     * RF-S-17 - Consultar el historial de un torneo
     *
     * El campeón, o null si el torneo no ha terminado.
     */
    public Participante getCampeon()
    {
        return cuadro.getCampeon();
    }

    /**
     * Cuántos cupos preferenciales ya están ocupados.
     */
    private int contarPreferencialesOcupados()
    {
        int ocupados = 0;
        for (InscripcionTorneo inscripcion : inscripciones)
        {
            if (inscripcion.isPreferencial())
            {
                ocupados++;
            }
        }
        return ocupados;
    }
}
