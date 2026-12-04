package uniandes.dpoo.proyecto1.gui.empleado;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import uniandes.dpoo.proyecto1.administracion.Club;
import uniandes.dpoo.proyecto1.administracion.SolicitudCambioTurno;
import uniandes.dpoo.proyecto1.administracion.Turno;
import uniandes.dpoo.proyecto1.conjunto.Equipo;
import uniandes.dpoo.proyecto1.conjunto.EstadisticaBaloncesto;
import uniandes.dpoo.proyecto1.conjunto.EstadisticaFutbol;
import uniandes.dpoo.proyecto1.conjunto.EstadisticaPartido;
import uniandes.dpoo.proyecto1.conjunto.EstadisticaVoleibol;
import uniandes.dpoo.proyecto1.conjunto.InscripcionEquipo;
import uniandes.dpoo.proyecto1.conjunto.PartidoInterno;
import uniandes.dpoo.proyecto1.entrenamiento.EstadoAsistencia;
import uniandes.dpoo.proyecto1.entrenamiento.RegistroAsistencia;
import uniandes.dpoo.proyecto1.entrenamiento.SesionEntrenamiento;
import uniandes.dpoo.proyecto1.excepciones.ReglaDominioException;
import uniandes.dpoo.proyecto1.gui.AccionesComunes;
import uniandes.dpoo.proyecto1.gui.AccionesTorneos;
import uniandes.dpoo.proyecto1.gui.Dialogos;
import uniandes.dpoo.proyecto1.gui.Formato;
import uniandes.dpoo.proyecto1.gui.PanelRol;
import uniandes.dpoo.proyecto1.gui.VentanaPrincipal;
import uniandes.dpoo.proyecto1.individuales.DisciplinaIndividual;
import uniandes.dpoo.proyecto1.individuales.InscripcionDisciplina;
import uniandes.dpoo.proyecto1.individuales.Instalacion;
import uniandes.dpoo.proyecto1.tienda.SugerenciaProducto;
import uniandes.dpoo.proyecto1.usuarios.Empleado;
import uniandes.dpoo.proyecto1.usuarios.Entrenador;
import uniandes.dpoo.proyecto1.usuarios.PerfilJugador;
import uniandes.dpoo.proyecto1.usuarios.Usuario;

/**
 * La pantalla del empleado (entrenador o fisioterapeuta): registrar los partidos internos con sus
 * estadísticas y tarjetas, revisar quién está habilitado, pedir cambios de turno, sugerir productos y
 * comprar con su código de descuento. También pueden jugar torneos individuales. El entrenador, además, arma sesiones de entrenamiento y registra la
 * asistencia; por eso esos dos botones solo aparecen si quien entró es entrenador.
 */
public class PanelEmpleado extends PanelRol
{
    private Empleado empleado;
    private AccionesComunes comunes;
    private AccionesTorneos torneos;

    public PanelEmpleado(VentanaPrincipal ventana, Club club, Empleado empleado)
    {
        super(ventana, club, empleado.getRol() + ": " + empleado.getNombre());
        this.empleado = empleado;
        this.comunes = new AccionesComunes(club, resultado, this);
        this.torneos = new AccionesTorneos(club, resultado, this, empleado);

        agregarSeccion("Partidos internos");
        agregarOpcion("Programar un partido interno (RF-E-05)", "PROGRAMAR");
        agregarOpcion("Registrar estadísticas (RF-E-05)", "ESTADISTICAS");
        agregarOpcion("Cerrar partido y aplicar tarjetas (RF-E-06)", "CERRAR");
        agregarOpcion("Revisar habilitados de un equipo (RF-E-07)", "HABILITADOS");
        if (esEntrenador())
        {
            agregarSeccion("Entrenamientos");
            agregarOpcion("Crear sesión y convocar (RF-E-02)", "SESION");
            agregarOpcion("Registrar asistencia y nota (RF-E-03, 04)", "ASISTENCIA");
        }
        agregarOpcion("Consultar asistencia de un jugador (RF-E-09)", "CONSULTAR_ASISTENCIA");
        agregarSeccion("Torneos individuales");
        agregarOpcion("Ver torneos (RF-S-17)", "VER_TORNEOS");
        agregarOpcion("Ver historial de un torneo (RF-S-17)", "HISTORIAL_TORNEO");
        agregarOpcion("Inscribirme en un torneo individual (RF-E-13)", "INSCRIBIR_TORNEO");
        agregarOpcion("Retirarme de un torneo (RF-S-16)", "RETIRAR_TORNEO");
        agregarOpcion("Mis bonos de descuento (RF-S-18)", "BONOS_TORNEO");
        agregarSeccion("Mi trabajo");
        agregarOpcion("Mis turnos y pedir un cambio (RF-E-10)", "TURNOS");
        agregarOpcion("Sugerir un producto o snack (RF-E-11)", "SUGERIR");
        agregarSeccion("Compras con mi código (RF-E-12)");
        agregarOpcion("Comprar en la tienda", "TIENDA");
        agregarOpcion("Comprar en la cafetería", "CAFETERIA");

        resultado.titulo("Bienvenido, " + empleado.getNombre());
        resultado.linea("Escoja una opción a la izquierda.");
    }

    private boolean esEntrenador()
    {
        return empleado.getRol().equals("Entrenador");
    }

    @Override
    protected void ejecutarOpcion(String comando)
    {
        switch (comando)
        {
            case "PROGRAMAR": comunes.programarPartidoInterno(); break;
            case "ESTADISTICAS": registrarEstadisticas(); break;
            case "CERRAR": cerrarPartido(); break;
            case "HABILITADOS": revisarHabilitados(); break;
            case "SESION": crearSesion(); break;
            case "ASISTENCIA": registrarAsistencia(); break;
            case "CONSULTAR_ASISTENCIA": comunes.consultarAsistencia(); break;
            case "VER_TORNEOS": torneos.verTorneos(); break;
            case "HISTORIAL_TORNEO": torneos.verHistorial(); break;
            case "INSCRIBIR_TORNEO": torneos.inscribirse(); break;
            case "RETIRAR_TORNEO": torneos.retirarse(); break;
            case "BONOS_TORNEO": torneos.verBonos(); break;
            case "TURNOS": turnos(); break;
            case "SUGERIR": sugerirProducto(); break;
            case "TIENDA": mostrarCodigo(); comunes.comprarEnTienda(empleado); break;
            case "CAFETERIA": mostrarCodigo(); comunes.comprarEnCafeteria(empleado); break;
        }
    }

    // ------------------------------------------------------------------
    // Partidos
    // ------------------------------------------------------------------

    private PartidoInterno escogerPartidoPorJugar(String pregunta)
    {
        List<PartidoInterno> porJugar = new ArrayList<PartidoInterno>();
        List<String> nombres = new ArrayList<String>();
        for (PartidoInterno partido : club.getPartidos())
        {
            if (!partido.isJugado())
            {
                porJugar.add(partido);
                nombres.add(Formato.partido(partido));
            }
        }
        int posicion = Dialogos.escoger(this, pregunta, nombres);
        if (posicion < 0)
        {
            return null;
        }
        return porJugar.get(posicion);
    }

    /**
     * RF-E-05 - Registrar el partido y sus estadísticas
     *
     * Se escoge un jugador de cualquiera de los dos equipos y se escriben sus números. Cada deporte tiene su
     * clase de estadística; como aquí se crea el objeto a partir de lo que escribe la persona, hay que decidir
     * cuál crear según el deporte del partido. El partido revisa que el jugador pueda jugar (RN-12) y que no
     * tenga ya estadística (RN-10).
     */
    private void registrarEstadisticas()
    {
        resultado.titulo("Registrar estadísticas");
        PartidoInterno partido = escogerPartidoPorJugar("¿De qué partido?");
        if (partido == null)
        {
            return;
        }
        List<PerfilJugador> jugadores = new ArrayList<PerfilJugador>();
        List<String> nombres = new ArrayList<String>();
        agregarJugadores(partido.getLocal(), jugadores, nombres);
        agregarJugadores(partido.getVisitante(), jugadores, nombres);
        int posicion = Dialogos.escoger(this, "¿Qué jugador?", nombres);
        if (posicion < 0)
        {
            return;
        }
        PerfilJugador jugador = jugadores.get(posicion);

        String deporte = partido.getLocal().getDeporte().getNombre();
        EstadisticaPartido estadistica;
        if (deporte.equals("Futbol"))
        {
            Integer goles = Dialogos.entero(this, "Goles", 0, 30);
            Integer asistencias = Dialogos.entero(this, "Asistencias", 0, 30);
            Integer amarillas = Dialogos.entero(this, "Tarjetas amarillas", 0, 2);
            Integer rojas = Dialogos.entero(this, "Tarjetas rojas", 0, 1);
            if (goles == null || asistencias == null || amarillas == null || rojas == null)
            {
                return;
            }
            estadistica = new EstadisticaFutbol(jugador, partido, goles, asistencias, amarillas, rojas);
        }
        else if (deporte.equals("Baloncesto"))
        {
            Integer puntos = Dialogos.entero(this, "Puntos", 0, 200);
            Integer rebotes = Dialogos.entero(this, "Rebotes", 0, 100);
            if (puntos == null || rebotes == null)
            {
                return;
            }
            estadistica = new EstadisticaBaloncesto(jugador, partido, puntos, rebotes);
        }
        else
        {
            Integer aces = Dialogos.entero(this, "Aces", 0, 100);
            Integer bloqueos = Dialogos.entero(this, "Bloqueos", 0, 100);
            if (aces == null || bloqueos == null)
            {
                return;
            }
            estadistica = new EstadisticaVoleibol(jugador, partido, aces, bloqueos);
        }

        try
        {
            partido.registrarEstadistica(estadistica);
            resultado.exito("Estadística registrada: " + jugador.getUsuario().getNombre() + ", " + estadistica.describir());
        }
        catch (ReglaDominioException e)
        {
            resultado.rechazo(e);
        }
    }

    private void agregarJugadores(Equipo equipo, List<PerfilJugador> jugadores, List<String> nombres)
    {
        for (InscripcionEquipo inscripcion : equipo.getInscripciones())
        {
            String estado = "";
            if (!inscripcion.estaHabilitado())
            {
                estado = " [NO habilitado]";
            }
            jugadores.add(inscripcion.getJugador());
            nombres.add(inscripcion.getJugador().getUsuario().getNombre() + " - " + equipo.getNombre() + " #"
                    + inscripcion.getNumeroCamiseta() + estado);
        }
    }

    /**
     * RF-E-06 - Registrar tarjetas y suspensiones
     *
     * Al cerrar el partido, primero los sancionados de los dos equipos cumplen un partido y después las
     * tarjetas de hoy se vuelven sanciones. Al final se muestra quién quedó sin poder jugar.
     */
    private void cerrarPartido()
    {
        resultado.titulo("Cerrar un partido");
        PartidoInterno partido = escogerPartidoPorJugar("¿Qué partido terminó?");
        if (partido == null)
        {
            return;
        }
        Integer local = Dialogos.entero(this, "Goles o puntos de " + partido.getLocal().getNombre(), 0, 300);
        Integer visitante = Dialogos.entero(this, "Goles o puntos de " + partido.getVisitante().getNombre(), 0, 300);
        if (local == null || visitante == null)
        {
            return;
        }
        try
        {
            partido.cerrar(local, visitante);
            mostrarNoHabilitados(partido.getLocal());
            mostrarNoHabilitados(partido.getVisitante());
            resultado.exito("Partido cerrado: " + Formato.partido(partido));
        }
        catch (ReglaDominioException e)
        {
            resultado.rechazo(e);
        }
    }

    private void mostrarNoHabilitados(Equipo equipo)
    {
        List<InscripcionEquipo> noHabilitados = equipo.consultarNoHabilitados();
        if (noHabilitados.isEmpty())
        {
            resultado.linea(equipo.getNombre() + ": todos habilitados.");
        }
        for (InscripcionEquipo inscripcion : noHabilitados)
        {
            resultado.linea(equipo.getNombre() + ": " + inscripcion.getJugador().getUsuario().getNombre() + " queda suspendido.");
        }
    }

    /**
     * RF-E-07 - Verificar el mínimo de habilitados
     */
    private void revisarHabilitados()
    {
        Equipo equipo = comunes.escogerEquipo("¿Qué equipo quiere revisar?");
        if (equipo == null)
        {
            return;
        }
        int minimo = equipo.getDeporte().getMinJugadoresHabilitados();
        resultado.titulo(equipo.getNombre());
        resultado.linea("Inscritos: " + equipo.getInscripciones().size());
        resultado.linea("Habilitados: " + equipo.contarHabilitados() + " (mínimo para jugar: " + minimo + ")");
        if (equipo.puedeDisputarPartido())
        {
            resultado.linea("Puede jugar.");
        }
        else
        {
            resultado.linea("NO puede jugar: le faltan jugadores habilitados.");
        }
        for (InscripcionEquipo inscripcion : equipo.consultarNoHabilitados())
        {
            resultado.linea("No habilitado: " + inscripcion.getJugador().getUsuario().getNombre());
        }
    }

    // ------------------------------------------------------------------
    // Entrenamiento
    // ------------------------------------------------------------------

    /**
     * RF-E-02 - Crear una sesión de entrenamiento y convocar
     *
     * La sesión es de un equipo o de una disciplina. Después se convocan jugadores uno por uno; la sesión
     * revisa que sean de ese equipo o disciplina (RN-27).
     */
    private void crearSesion()
    {
        resultado.titulo("Crear una sesión de entrenamiento");
        List<String> nombres = new ArrayList<String>();
        for (Instalacion instalacion : club.getInstalaciones())
        {
            nombres.add(instalacion.getNombre());
        }
        int posicion = Dialogos.escoger(this, "¿En qué instalación?", nombres);
        if (posicion < 0)
        {
            return;
        }
        Instalacion instalacion = club.getInstalaciones().get(posicion);
        LocalDate fecha = Dialogos.fecha(this, "Fecha");
        LocalTime hora = Dialogos.hora(this, "Hora de inicio");
        Integer duracion = Dialogos.entero(this, "Duración en minutos", 30, 240);
        int tipo = Dialogos.escogerBoton(this, "La sesión es de:", new String[] { "Un equipo", "Una disciplina individual" });
        if (fecha == null || hora == null || duracion == null || tipo < 0)
        {
            return;
        }
        String id = club.siguienteIdSesion();
        SesionEntrenamiento sesion = new SesionEntrenamiento(id, (Entrenador) empleado, instalacion, fecha, hora, duracion);

        // Los candidatos a convocar salen del equipo o de la disciplina de la sesión
        List<PerfilJugador> candidatos = new ArrayList<PerfilJugador>();
        if (tipo == 0)
        {
            Equipo equipo = comunes.escogerEquipo("¿De qué equipo?");
            if (equipo == null)
            {
                return;
            }
            sesion.setEquipo(equipo);
            for (InscripcionEquipo inscripcion : equipo.getInscripciones())
            {
                candidatos.add(inscripcion.getJugador());
            }
        }
        else
        {
            List<String> disciplinas = new ArrayList<String>();
            for (DisciplinaIndividual disciplina : club.getDisciplinas())
            {
                disciplinas.add(disciplina.getNombre());
            }
            int cual = Dialogos.escoger(this, "¿De qué disciplina?", disciplinas);
            if (cual < 0)
            {
                return;
            }
            DisciplinaIndividual disciplina = club.getDisciplinas().get(cual);
            sesion.setDisciplina(disciplina);
            for (InscripcionDisciplina inscripcion : disciplina.getInscripciones())
            {
                candidatos.add(inscripcion.getJugador());
            }
        }
        club.agregarSesion(sesion);
        resultado.linea("Sesión " + id + " creada. Convocados:");

        boolean seguir = true;
        while (seguir)
        {
            List<String> nombresCandidatos = new ArrayList<String>();
            for (PerfilJugador jugador : candidatos)
            {
                nombresCandidatos.add(jugador.getUsuario().getNombre());
            }
            int escogido = Dialogos.escoger(this, "¿A quién convoca? (Cancelar = terminar)", nombresCandidatos);
            if (escogido < 0)
            {
                seguir = false;
            }
            else
            {
                try
                {
                    sesion.convocar(candidatos.get(escogido));
                    resultado.linea("  " + candidatos.get(escogido).getUsuario().getNombre());
                    candidatos.remove(escogido);
                }
                catch (ReglaDominioException e)
                {
                    resultado.rechazo(e);
                }
            }
        }
        resultado.exito("La sesión " + id + " tiene " + sesion.getRegistros().size() + " convocados.");
    }

    /**
     * RF-E-03, RF-E-04 - Registrar asistencia y evaluación
     *
     * Para cada convocado se marca si asistió, faltó o llegó tarde, con una nota opcional de 1 a 5. Al
     * final se puede cerrar la sesión; la sesión no deja cerrarse si falta marcar a alguien (RN-27).
     */
    private void registrarAsistencia()
    {
        resultado.titulo("Registrar asistencia");
        List<SesionEntrenamiento> abiertas = new ArrayList<SesionEntrenamiento>();
        List<String> nombres = new ArrayList<String>();
        for (SesionEntrenamiento sesion : club.getSesiones())
        {
            if (sesion.getEntrenador() == empleado && !sesion.isCerrada())
            {
                abiertas.add(sesion);
                nombres.add(sesion.getId() + " | " + sesion.getFecha() + " " + sesion.getHoraInicio() + " | "
                        + sesion.getInstalacion().getNombre() + " | " + sesion.getRegistros().size() + " convocados");
            }
        }
        int posicion = Dialogos.escoger(this, "¿Qué sesión?", nombres);
        if (posicion < 0)
        {
            return;
        }
        SesionEntrenamiento sesion = abiertas.get(posicion);
        EstadoAsistencia[] estados = EstadoAsistencia.values();
        String[] botones = new String[estados.length];
        for (int i = 0; i < estados.length; i++)
        {
            botones[i] = Formato.bonito(estados[i]);
        }
        for (RegistroAsistencia registro : sesion.getRegistros())
        {
            PerfilJugador jugador = registro.getJugador();
            int estado = Dialogos.escogerBoton(this, jugador.getUsuario().getNombre() + ":", botones);
            if (estado >= 0)
            {
                Integer nota = Dialogos.enteroOpcional(this, "Nota de " + jugador.getUsuario().getNombre(), 1, 5);
                String comentario = Dialogos.texto(this, "Comentario (vacío si no hay)");
                if (comentario == null)
                {
                    comentario = "";
                }
                try
                {
                    sesion.registrarAsistencia(jugador, estados[estado], nota, comentario);
                    resultado.linea(jugador.getUsuario().getNombre() + ": " + botones[estado]);
                }
                catch (ReglaDominioException e)
                {
                    resultado.rechazo(e);
                }
            }
        }
        if (Dialogos.confirmar(this, "¿Cerrar la sesión?"))
        {
            try
            {
                sesion.cerrar();
                resultado.exito("Sesión " + sesion.getId() + " cerrada.");
            }
            catch (ReglaDominioException e)
            {
                resultado.rechazo(e);
            }
        }
    }

    // ------------------------------------------------------------------
    // Turnos, sugerencias y compras
    // ------------------------------------------------------------------

    /**
     * RF-E-10 - Solicitar un cambio de turno
     *
     * Se escoge uno de los turnos propios y a quién se le quiere ceder. La solicitud queda pendiente hasta
     * que el administrador la apruebe o la rechace.
     */
    private void turnos()
    {
        resultado.titulo("Mis turnos");
        List<String> nombres = new ArrayList<String>();
        for (Turno turno : empleado.getTurnos())
        {
            String texto = Formato.dia(turno.getDia()) + " de " + turno.getHoraInicio() + " a " + turno.getHoraFin();
            nombres.add(texto);
            resultado.linea(texto);
        }
        int posicion = Dialogos.escoger(this, "¿Cuál turno quiere ceder? (Cancelar = solo ver)", nombres);
        if (posicion < 0)
        {
            return;
        }
        Turno turno = empleado.getTurnos().get(posicion);

        // Los empleados son los usuarios con rol de entrenador o fisioterapeuta
        List<Empleado> otros = new ArrayList<Empleado>();
        List<String> nombresOtros = new ArrayList<String>();
        for (Usuario usuario : club.getUsuarios())
        {
            String rol = usuario.getRol();
            if ((rol.equals("Entrenador") || rol.equals("Fisioterapeuta")) && usuario != empleado)
            {
                otros.add((Empleado) usuario);
                nombresOtros.add(usuario.getNombre() + " (" + rol + ")");
            }
        }
        int cual = Dialogos.escoger(this, "¿A quién se lo cede?", nombresOtros);
        if (cual < 0)
        {
            return;
        }
        String motivo = Dialogos.texto(this, "Motivo");
        if (motivo == null)
        {
            return;
        }
        try
        {
            SolicitudCambioTurno solicitud = club.solicitarCambioTurno(empleado, turno, otros.get(cual), LocalDate.now(), motivo);
            resultado.exito("Solicitud enviada. Estado: " + Formato.bonito(solicitud.getEstado()));
        }
        catch (ReglaDominioException e)
        {
            resultado.rechazo(e);
        }
    }

    /**
     * RF-E-11 - Sugerir productos
     */
    private void sugerirProducto()
    {
        resultado.titulo("Sugerir un producto");
        String descripcion = Dialogos.texto(this, "¿Qué producto o snack sugiere?");
        if (descripcion == null)
        {
            return;
        }
        try
        {
            SugerenciaProducto sugerencia = club.registrarSugerencia(empleado, descripcion, LocalDate.now());
            resultado.exito("Sugerencia registrada. Estado: " + Formato.bonito(sugerencia.getEstado()));
        }
        catch (ReglaDominioException e)
        {
            resultado.rechazo(e);
        }
    }

    /**
     * RF-E-12 - Comprar con código de descuento o compartirlo
     *
     * Al pagar se escribe el código. Con su propio código el empleado tiene 15%; si se lo comparte a un
     * socio, el socio tiene 8% (RN-30).
     */
    private void mostrarCodigo()
    {
        if (empleado.getCodigoDescuento() != null)
        {
            resultado.linea("Su código de descuento es " + empleado.getCodigoDescuento().getCodigo() + ". Escríbalo al pagar, o compártalo con un socio.");
        }
    }
}
