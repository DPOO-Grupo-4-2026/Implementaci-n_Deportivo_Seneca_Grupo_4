package uniandes.dpoo.proyecto1.gui.socio;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import uniandes.dpoo.proyecto1.administracion.Club;
import uniandes.dpoo.proyecto1.administracion.GeneradorReportes;
import uniandes.dpoo.proyecto1.conjunto.Equipo;
import uniandes.dpoo.proyecto1.conjunto.EstadisticaPartido;
import uniandes.dpoo.proyecto1.conjunto.InscripcionEquipo;
import uniandes.dpoo.proyecto1.conjunto.Partido;
import uniandes.dpoo.proyecto1.conjunto.Sancion;
import uniandes.dpoo.proyecto1.entrenamiento.RegistroAsistencia;
import uniandes.dpoo.proyecto1.entrenamiento.SesionEntrenamiento;
import uniandes.dpoo.proyecto1.excepciones.ReglaDominioException;
import uniandes.dpoo.proyecto1.gui.AccionesComunes;
import uniandes.dpoo.proyecto1.gui.Dialogos;
import uniandes.dpoo.proyecto1.gui.Formato;
import uniandes.dpoo.proyecto1.gui.PanelRol;
import uniandes.dpoo.proyecto1.gui.VentanaPrincipal;
import uniandes.dpoo.proyecto1.gui.graficas.PanelGraficaRanking;
import uniandes.dpoo.proyecto1.individuales.AjusteRanking;
import uniandes.dpoo.proyecto1.individuales.DisciplinaIndividual;
import uniandes.dpoo.proyecto1.individuales.InscripcionDisciplina;
import uniandes.dpoo.proyecto1.individuales.Instalacion;
import uniandes.dpoo.proyecto1.individuales.Modalidad;
import uniandes.dpoo.proyecto1.individuales.Nivel;
import uniandes.dpoo.proyecto1.individuales.PartidoPractica;
import uniandes.dpoo.proyecto1.individuales.Reserva;
import uniandes.dpoo.proyecto1.tienda.MovimientoPuntos;
import uniandes.dpoo.proyecto1.usuarios.PerfilJugador;
import uniandes.dpoo.proyecto1.usuarios.Socio;
import uniandes.dpoo.proyecto1.tienda.BonoDescuento;
import uniandes.dpoo.proyecto1.torneos.EstadoTorneo;
import uniandes.dpoo.proyecto1.torneos.InscripcionTorneo;
import uniandes.dpoo.proyecto1.torneos.Pareja;
import uniandes.dpoo.proyecto1.torneos.Torneo;
import uniandes.dpoo.proyecto1.torneos.TorneoConjunto;
import uniandes.dpoo.proyecto1.torneos.TorneoIndividual;
import uniandes.dpoo.proyecto1.usuarios.Usuario;

/**
 * La pantalla del socio: inscribirse en equipos y disciplinas, ver sus partidos, estadísticas y sanciones,
 * reservar canchas, jugar partidos de práctica y comprar en la tienda y la cafetería.
 *
 * Como en la consola, el panel no revisa reglas: le pide cada operación al modelo y, si el modelo la
 * rechaza, muestra el mensaje con el número de la regla.
 */
public class PanelSocio extends PanelRol
{
    private Socio socio;
    private AccionesComunes comunes;

    public PanelSocio(VentanaPrincipal ventana, Club club, Socio socio)
    {
        super(ventana, club, "Socio: " + socio.getNombre());
        this.socio = socio;
        this.comunes = new AccionesComunes(club, resultado, this);

        agregarSeccion("Deportes de conjunto");
        agregarOpcion("Mis equipos y disciplinas (RF-S-02)", "EQUIPOS");
        agregarOpcion("Inscribirme en un equipo (RF-S-03)", "INSCRIBIR_EQUIPO");
        agregarOpcion("Mi calendario de partidos (RF-S-04)", "CALENDARIO");
        agregarOpcion("Mis estadísticas (RF-S-05)", "ESTADISTICAS");
        agregarOpcion("Mis sanciones (RF-S-06)", "SANCIONES");
        agregarSeccion("Disciplinas individuales");
        agregarOpcion("Inscribirme en una disciplina (RF-S-07)", "INSCRIBIR_DISCIPLINA");
        agregarOpcion("Reservar una instalación (RF-S-08)", "RESERVAR");
        agregarOpcion("Programar partido de práctica (RF-S-09)", "PRACTICA");
        agregarOpcion("Registrar resultado de práctica (RF-S-10)", "RESULTADO_PRACTICA");
        agregarOpcion("Mi ranking (RF-S-10)", "RANKING");
        agregarOpcion("Gráfica de mi ranking", "GRAFICA_RANKING");
        agregarSeccion("Entrenamientos");
        agregarOpcion("Convocatorias y asistencias (RF-S-11)", "CONVOCATORIAS");
        agregarSeccion("Torneos internos");
        agregarOpcion("Ver torneos (RF-S-17)", "VER_TORNEOS");
        agregarOpcion("Ver historial de un torneo (RF-S-17)", "HISTORIAL_TORNEO");
        agregarOpcion("Inscribirme en un torneo (RF-S-15)", "INSCRIBIR_TORNEO");
        agregarOpcion("Retirarme de un torneo (RF-S-16)", "RETIRAR_TORNEO");
        agregarOpcion("Mis bonos de descuento (RF-S-18)", "BONOS_TORNEO");
        agregarSeccion("Tienda y cafetería");
        agregarOpcion("Comprar en la tienda (RF-S-12)", "TIENDA");
        agregarOpcion("Comprar en la cafetería (RF-S-13)", "CAFETERIA");
        agregarOpcion("Mis puntos de fidelidad (RF-S-14)", "PUNTOS");

        resultado.titulo("Bienvenido, " + socio.getNombre());
        resultado.linea("Escoja una opción a la izquierda.");
    }

    @Override
    protected void ejecutarOpcion(String comando)
    {
        switch (comando)
        {
            case "EQUIPOS": verEquiposYDisciplinas(); break;
            case "INSCRIBIR_EQUIPO": inscribirseEnEquipo(); break;
            case "CALENDARIO": verCalendario(); break;
            case "ESTADISTICAS": verEstadisticas(); break;
            case "SANCIONES": verSanciones(); break;
            case "INSCRIBIR_DISCIPLINA": inscribirseEnDisciplina(); break;
            case "RESERVAR": reservar(); break;
            case "PRACTICA": programarPractica(); break;
            case "RESULTADO_PRACTICA": registrarResultadoPractica(); break;
            case "RANKING": verRanking(); break;
            case "GRAFICA_RANKING": verGraficaRanking(); break;
            case "CONVOCATORIAS": verConvocatorias(); break;
            case "VER_TORNEOS": verTorneos(); break;
            case "HISTORIAL_TORNEO": verHistorialTorneo(); break;
            case "INSCRIBIR_TORNEO": inscribirseEnTorneo(); break;
            case "RETIRAR_TORNEO": retirarseDeTorneo(); break;
            case "BONOS_TORNEO": verBonosTorneo(); break;
            case "TIENDA": comunes.comprarEnTienda(socio); break;
            case "CAFETERIA": comunes.comprarEnCafeteria(socio); break;
            case "PUNTOS": verPuntos(); break;
        }
    }

    /**
     * Para inscribirse en algo hace falta el perfil de jugador. Si el socio todavía no lo tiene, se le crea.
     */
    private PerfilJugador perfil()
    {
        if (socio.getPerfilJugador() == null)
        {
            try
            {
                socio.crearPerfilJugador();
            }
            catch (ReglaDominioException e)
            {
                resultado.rechazo(e);
            }
        }
        return socio.getPerfilJugador();
    }

    /**
     * RF-S-02 - Consultar mis equipos y disciplinas
     */
    private void verEquiposYDisciplinas()
    {
        resultado.titulo("Mis equipos y disciplinas");
        PerfilJugador perfil = socio.getPerfilJugador();
        if (perfil == null)
        {
            resultado.linea("Todavía no está inscrito en ningún equipo ni disciplina.");
            return;
        }
        resultado.subtitulo("Mis equipos");
        if (perfil.consultarEquipos().isEmpty())
        {
            resultado.linea("Ninguno.");
        }
        for (InscripcionEquipo inscripcion : perfil.consultarEquipos())
        {
            String estado = "habilitado";
            if (!inscripcion.estaHabilitado())
            {
                estado = "NO habilitado";
            }
            resultado.linea(inscripcion.getEquipo().getNombre() + " | " + inscripcion.getPosicion() + " | camiseta "
                    + inscripcion.getNumeroCamiseta() + " | " + estado);
        }
        resultado.subtitulo("Mis disciplinas");
        if (perfil.getInscripcionesDisciplina().isEmpty())
        {
            resultado.linea("Ninguna.");
        }
        for (InscripcionDisciplina inscripcion : perfil.getInscripcionesDisciplina())
        {
            resultado.linea(inscripcion.getDisciplina().getNombre() + " | nivel " + Formato.bonito(inscripcion.getNivel()) + " | ranking "
                    + inscripcion.getPuntajeRanking());
        }
    }

    /**
     * RF-S-03 - Inscribirse en un equipo
     *
     * El equipo revisa el cupo, la edad, que no esté ya en otro equipo del mismo deporte y la camiseta.
     */
    private void inscribirseEnEquipo()
    {
        resultado.titulo("Inscribirme en un equipo");
        Equipo equipo = comunes.escogerEquipo("¿En qué equipo se quiere inscribir?");
        if (equipo == null)
        {
            return;
        }
        String posicion = Dialogos.texto(this, "Posición (por ejemplo Delantera, Base, Líbero)");
        Integer camiseta = Dialogos.entero(this, "Número de camiseta", 1, 99);
        if (posicion == null || camiseta == null)
        {
            return;
        }
        PerfilJugador perfil = perfil();
        if (perfil == null)
        {
            return;
        }
        try
        {
            equipo.inscribirJugador(perfil, posicion, camiseta, LocalDate.now());
            resultado.exito("Quedó inscrito en " + equipo.getNombre() + " con la camiseta " + camiseta + ".");
        }
        catch (ReglaDominioException e)
        {
            resultado.rechazo(e);
        }
    }

    /**
     * RF-S-04 - Consultar el calendario de partidos
     */
    private void verCalendario()
    {
        resultado.titulo("Partidos de mis equipos");
        List<Partido> partidos = new ArrayList<Partido>();
        if (socio.getPerfilJugador() != null)
        {
            partidos = club.consultarCalendario(socio.getPerfilJugador());
        }
        if (partidos.isEmpty())
        {
            resultado.linea("No hay partidos de sus equipos.");
        }
        for (Partido partido : partidos)
        {
            resultado.linea(Formato.partido(partido));
        }
    }

    /**
     * RF-S-05 - Consultar mis estadísticas
     */
    private void verEstadisticas()
    {
        resultado.titulo("Mis estadísticas");
        List<EstadisticaPartido> estadisticas = new ArrayList<EstadisticaPartido>();
        if (socio.getPerfilJugador() != null)
        {
            estadisticas = club.consultarEstadisticas(socio.getPerfilJugador());
        }
        if (estadisticas.isEmpty())
        {
            resultado.linea("Todavía no tiene estadísticas.");
        }
        for (EstadisticaPartido estadistica : estadisticas)
        {
            Partido partido = estadistica.getPartido();
            resultado.linea(partido.getId() + " | " + partido.getFecha() + " | " + estadistica.describir());
        }
    }

    /**
     * RF-S-06 - Consultar mis sanciones
     */
    private void verSanciones()
    {
        resultado.titulo("Mis sanciones vigentes");
        List<Sancion> sanciones = new ArrayList<Sancion>();
        if (socio.getPerfilJugador() != null)
        {
            sanciones = socio.getPerfilJugador().consultarSancionesVigentes();
        }
        if (sanciones.isEmpty())
        {
            resultado.linea("No tiene sanciones. Puede jugar.");
        }
        for (Sancion sancion : sanciones)
        {
            resultado.linea(Formato.bonito(sancion.getMotivo()) + " | le faltan " + sancion.getPartidosPendientes() + " partido(s) por cumplir");
        }
    }

    private DisciplinaIndividual escogerDisciplina(String pregunta)
    {
        List<String> nombres = new ArrayList<String>();
        for (DisciplinaIndividual disciplina : club.getDisciplinas())
        {
            nombres.add(disciplina.getNombre());
        }
        int posicion = Dialogos.escoger(this, pregunta, nombres);
        if (posicion < 0)
        {
            return null;
        }
        return club.getDisciplinas().get(posicion);
    }

    /**
     * Busca la inscripción del socio en una disciplina, o null si no está inscrito.
     */
    private InscripcionDisciplina miInscripcion(DisciplinaIndividual disciplina)
    {
        if (socio.getPerfilJugador() == null)
        {
            return null;
        }
        for (InscripcionDisciplina inscripcion : socio.getPerfilJugador().getInscripcionesDisciplina())
        {
            if (inscripcion.getDisciplina() == disciplina)
            {
                return inscripcion;
            }
        }
        return null;
    }

    /**
     * RF-S-07 - Inscribirse en una disciplina individual
     */
    private void inscribirseEnDisciplina()
    {
        resultado.titulo("Inscribirme en una disciplina");
        DisciplinaIndividual disciplina = escogerDisciplina("¿En qué disciplina se quiere inscribir?");
        if (disciplina == null)
        {
            return;
        }
        Nivel[] niveles = Nivel.values();
        List<String> nombres = new ArrayList<String>();
        for (Nivel nivel : niveles)
        {
            nombres.add(Formato.bonito(nivel));
        }
        int posicion = Dialogos.escoger(this, "¿Cuál es su nivel?", nombres);
        if (posicion < 0)
        {
            return;
        }
        PerfilJugador perfil = perfil();
        if (perfil == null)
        {
            return;
        }
        try
        {
            InscripcionDisciplina inscripcion = disciplina.inscribir(perfil, niveles[posicion]);
            resultado.exito("Quedó inscrito en " + disciplina.getNombre() + ". Su ranking inicial es " + inscripcion.getPuntajeRanking() + ".");
        }
        catch (ReglaDominioException e)
        {
            resultado.rechazo(e);
        }
    }

    /**
     * RF-S-08 - Reservar una instalación
     *
     * La disciplina revisa que la instalación esté libre, que acepte la modalidad y el número de jugadores, y
     * que no se pase del máximo de instalaciones ocupadas al tiempo.
     */
    private void reservar()
    {
        resultado.titulo("Reservar una instalación");
        DisciplinaIndividual disciplina = escogerDisciplina("¿Para qué disciplina es la reserva?");
        if (disciplina == null)
        {
            return;
        }
        List<String> nombres = new ArrayList<String>();
        for (Instalacion instalacion : disciplina.getInstalaciones())
        {
            String techo = "al aire libre";
            if (instalacion.isTechada())
            {
                techo = "techada";
            }
            nombres.add(instalacion.getNombre() + " (" + techo + ", hasta " + instalacion.getCapacidadMaxima() + " jugadores)");
        }
        int posicion = Dialogos.escoger(this, "¿Qué instalación?", nombres);
        if (posicion < 0)
        {
            return;
        }
        Instalacion instalacion = disciplina.getInstalaciones().get(posicion);
        LocalDate fecha = Dialogos.fecha(this, "Fecha");
        LocalTime inicio = Dialogos.hora(this, "Hora de inicio");
        LocalTime fin = Dialogos.hora(this, "Hora de fin");
        int cual = Dialogos.escogerBoton(this, "Modalidad", new String[] { "Sencillos", "Dobles" });
        if (fecha == null || inicio == null || fin == null || cual < 0)
        {
            return;
        }
        Modalidad modalidad = Modalidad.SENCILLOS;
        int jugadores = 2;
        if (cual == 1)
        {
            modalidad = Modalidad.DOBLES;
            jugadores = 4;
        }

        String id = club.siguienteIdReserva();
        try
        {
            disciplina.reservar(id, socio, instalacion, fecha, inicio, fin, modalidad, jugadores);
            resultado.exito("Reserva " + id + ": " + instalacion.getNombre() + ", " + fecha + " de " + inicio + " a " + fin + ".");
        }
        catch (ReglaDominioException e)
        {
            resultado.rechazo(e);
        }
    }

    /**
     * RF-S-09 - Programar un partido de práctica
     *
     * Sobre una reserva del socio que todavía no tenga partido. En sencillos se escoge un rival; en dobles,
     * un compañero y dos rivales. La disciplina revisa que todos estén inscritos y que los niveles puedan
     * jugar entre sí (RN-22, RN-23).
     */
    private void programarPractica()
    {
        resultado.titulo("Programar un partido de práctica");
        List<Reserva> libres = new ArrayList<Reserva>();
        List<DisciplinaIndividual> deCual = new ArrayList<DisciplinaIndividual>();
        List<String> nombres = new ArrayList<String>();
        for (DisciplinaIndividual disciplina : club.getDisciplinas())
        {
            for (Reserva reserva : disciplina.getReservas())
            {
                if (reserva.getSolicitante() == socio && reserva.getPartido() == null)
                {
                    libres.add(reserva);
                    deCual.add(disciplina);
                    nombres.add(reserva.getId() + " | " + disciplina.getNombre() + " | " + reserva.getInstalacion().getNombre() + " | "
                            + reserva.getFecha() + " " + reserva.getHoraInicio() + " | " + Formato.bonito(reserva.getModalidad()));
                }
            }
        }
        int posicion = Dialogos.escoger(this, "¿Sobre cuál de sus reservas?", nombres);
        if (posicion < 0)
        {
            return;
        }
        Reserva reserva = libres.get(posicion);
        DisciplinaIndividual disciplina = deCual.get(posicion);
        InscripcionDisciplina yo = miInscripcion(disciplina);
        if (yo == null)
        {
            resultado.aviso("Primero tiene que inscribirse en " + disciplina.getNombre() + ".");
            return;
        }

        // El primero y el tercero de la lista juegan de un lado; el segundo y el cuarto, del otro
        List<InscripcionDisciplina> participantes = new ArrayList<InscripcionDisciplina>();
        participantes.add(yo);
        String[] preguntas = { "¿Contra quién juega?" };
        if (reserva.getModalidad() == Modalidad.DOBLES)
        {
            preguntas = new String[] { "Primer rival", "Su compañero de dobles", "Segundo rival" };
        }
        for (String pregunta : preguntas)
        {
            InscripcionDisciplina escogido = escogerJugador(disciplina, participantes, pregunta);
            if (escogido == null)
            {
                return;
            }
            participantes.add(escogido);
        }

        try
        {
            PartidoPractica partido = disciplina.programarPartidoPractica(club.siguienteIdPractica(), reserva, participantes);
            resultado.exito("Partido programado: " + partido.describir());
        }
        catch (ReglaDominioException e)
        {
            resultado.rechazo(e);
        }
    }

    /**
     * Muestra los inscritos de la disciplina que todavía no están en la lista y devuelve el escogido.
     */
    private InscripcionDisciplina escogerJugador(DisciplinaIndividual disciplina, List<InscripcionDisciplina> yaEstan, String pregunta)
    {
        List<InscripcionDisciplina> opciones = new ArrayList<InscripcionDisciplina>();
        List<String> nombres = new ArrayList<String>();
        for (InscripcionDisciplina inscripcion : disciplina.getInscripciones())
        {
            if (!yaEstan.contains(inscripcion))
            {
                opciones.add(inscripcion);
                nombres.add(inscripcion.getJugador().getUsuario().getNombre() + " (" + Formato.bonito(inscripcion.getNivel()) + ", ranking "
                        + inscripcion.getPuntajeRanking() + ")");
            }
        }
        int posicion = Dialogos.escoger(this, pregunta, nombres);
        if (posicion < 0)
        {
            return null;
        }
        return opciones.get(posicion);
    }

    /**
     * RF-S-10 - Registrar el resultado de una práctica
     *
     * Se registra el marcador de una práctica en la que jugó el socio. Al cerrarla, el partido le ajusta el
     * ranking a cada participante.
     */
    private void registrarResultadoPractica()
    {
        resultado.titulo("Registrar el resultado de una práctica");
        List<PartidoPractica> pendientes = new ArrayList<PartidoPractica>();
        List<String> nombres = new ArrayList<String>();
        PerfilJugador perfil = socio.getPerfilJugador();
        for (DisciplinaIndividual disciplina : club.getDisciplinas())
        {
            for (Reserva reserva : disciplina.getReservas())
            {
                PartidoPractica partido = reserva.getPartido();
                if (partido != null && !partido.isJugado() && reserva.getParticipantes().contains(perfil))
                {
                    pendientes.add(partido);
                    nombres.add(Formato.partido(partido));
                }
            }
        }
        int posicion = Dialogos.escoger(this, "¿Qué partido terminó?", nombres);
        if (posicion < 0)
        {
            return;
        }
        PartidoPractica partido = pendientes.get(posicion);
        List<InscripcionDisciplina> jugadores = partido.getParticipantes();
        String ladoUno = jugadores.get(0).getJugador().getUsuario().getNombre();
        String ladoDos = jugadores.get(1).getJugador().getUsuario().getNombre();
        if (jugadores.size() == 4)
        {
            ladoUno = ladoUno + " y " + jugadores.get(2).getJugador().getUsuario().getNombre();
            ladoDos = ladoDos + " y " + jugadores.get(3).getJugador().getUsuario().getNombre();
        }
        Integer marcadorUno = Dialogos.entero(this, "Sets o puntos de " + ladoUno, 0, 99);
        Integer marcadorDos = Dialogos.entero(this, "Sets o puntos de " + ladoDos, 0, 99);
        if (marcadorUno == null || marcadorDos == null)
        {
            return;
        }
        try
        {
            partido.cerrarYActualizarRanking(marcadorUno, marcadorDos);
            resultado.subtitulo("Rankings nuevos");
            for (InscripcionDisciplina jugador : jugadores)
            {
                resultado.linea(jugador.getJugador().getUsuario().getNombre() + ": " + jugador.getPuntajeRanking());
            }
            resultado.exito("Resultado registrado.");
        }
        catch (ReglaDominioException e)
        {
            resultado.rechazo(e);
        }
    }

    /**
     * RF-S-10 - Consultar mi ranking y su evolución
     */
    private void verRanking()
    {
        resultado.titulo("Mi ranking");
        if (socio.getPerfilJugador() == null || socio.getPerfilJugador().getInscripcionesDisciplina().isEmpty())
        {
            resultado.linea("No está inscrito en ninguna disciplina individual.");
            return;
        }
        for (InscripcionDisciplina inscripcion : socio.getPerfilJugador().getInscripcionesDisciplina())
        {
            resultado.subtitulo(inscripcion.getDisciplina().getNombre() + ": " + inscripcion.getPuntajeRanking() + " puntos (nivel "
                    + Formato.bonito(inscripcion.getNivel()) + ")");
            for (AjusteRanking ajuste : new GeneradorReportes(club).evolucionDeRanking(inscripcion))
            {
                resultado.linea(ajuste.getFecha() + ": " + ajuste.getPuntajeAntes() + " -> " + ajuste.getPuntajeDespues() + " (partido "
                        + ajuste.getPartido().getId() + ")");
            }
        }
    }

    /**
     * RF-S-10 - Consultar mi ranking, en gráfica de líneas
     *
     * Es la misma gráfica del administrador, pero creada con el perfil del socio para que solo se vea a sí
     * mismo.
     */
    private void verGraficaRanking()
    {
        if (socio.getPerfilJugador() == null || socio.getPerfilJugador().getInscripcionesDisciplina().isEmpty())
        {
            resultado.titulo("Gráfica de mi ranking");
            resultado.linea("No está inscrito en ninguna disciplina individual.");
            return;
        }
        mostrarEnCentro(new PanelGraficaRanking(club, socio.getPerfilJugador()));
    }

    /**
     * RF-S-11 - Consultar mis convocatorias y asistencias
     */
    private void verConvocatorias()
    {
        resultado.titulo("Mis convocatorias");
        PerfilJugador perfil = socio.getPerfilJugador();
        boolean alguna = false;
        for (SesionEntrenamiento sesion : club.getSesiones())
        {
            for (RegistroAsistencia registro : sesion.getRegistros())
            {
                if (perfil != null && registro.getJugador() == perfil)
                {
                    alguna = true;
                    String estado = "pendiente";
                    if (registro.getEstado() != null)
                    {
                        estado = Formato.bonito(registro.getEstado());
                    }
                    String nota = "";
                    if (registro.getNotaDesempeno() != null)
                    {
                        nota = " | nota " + registro.getNotaDesempeno();
                    }
                    resultado.linea(sesion.getId() + " | " + sesion.getFecha() + " " + sesion.getHoraInicio() + " | "
                            + sesion.getInstalacion().getNombre() + " | con " + sesion.getEntrenador().getNombre() + " | " + estado + nota);
                }
            }
        }
        if (!alguna)
        {
            resultado.linea("No lo han convocado a ninguna sesión.");
        }
    }

    /**
     * RF-S-14 - Consultar y redimir puntos
     *
     * Los puntos se usan al pagar (en la tienda o la cafetería). Aquí se ve el saldo y de dónde salió.
     */
    private void verPuntos()
    {
        resultado.titulo("Mis puntos de fidelidad");
        resultado.linea("Saldo: " + socio.getSaldoPuntosFidelidad() + " puntos (1 punto = $1 al pagar)");
        resultado.linea("");
        for (MovimientoPuntos movimiento : socio.getMovimientosPuntos())
        {
            resultado.linea(movimiento.getFecha() + " | " + Formato.bonito(movimiento.getTipo()) + " | " + movimiento.getCantidad() + " | compra "
                    + movimiento.getVenta().getId());
        }
    }

/**
 * RF-S-17 - Consultar los torneos del club.
 */
private void verTorneos()
{
    resultado.titulo("Torneos del club");

    if (club.getTorneos().isEmpty())
    {
        resultado.linea("Todavía no hay torneos registrados.");
        return;
    }

    for (Torneo torneo : club.getTorneos())
    {
        resultado.linea(torneo.getNombre() + " | " + torneo.getFecha()
                + " | " + Formato.bonito(torneo.getEstado())
                + " | Inscripciones: " + torneo.getInscripciones().size());
    }
}

/**
 * Permite escoger un torneo según su estado.
 */
private Torneo escogerTorneo(EstadoTorneo estado, String pregunta)
{
    List<Torneo> opciones = new ArrayList<Torneo>();
    List<String> nombres = new ArrayList<String>();

    for (Torneo torneo : club.getTorneos())
    {
        if (estado == null || torneo.getEstado() == estado)
        {
            opciones.add(torneo);
            nombres.add(torneo.getNombre() + " | " + torneo.getFecha()
                    + " | " + Formato.bonito(torneo.getEstado()));
        }
    }

    int posicion = Dialogos.escoger(this, pregunta, nombres);

    if (posicion < 0)
    {
        return null;
    }

    return opciones.get(posicion);
}

/**
 * RF-S-17 - Consultar el historial de un torneo.
 */
private void verHistorialTorneo()
{
    resultado.titulo("Historial de torneos");

    Torneo torneo = escogerTorneo(null, "¿Qué torneo desea consultar?");

    if (torneo == null)
    {
        return;
    }

    resultado.subtitulo(torneo.getNombre());
    resultado.linea("Fecha: " + torneo.getFecha());
    resultado.linea("Estado: " + Formato.bonito(torneo.getEstado()));
    resultado.linea("Cupos preferenciales: "
            + torneo.contarCuposPreferenciales());
    resultado.linea("Total recaudado: "
            + Formato.pesos(torneo.calcularTotalRecaudado()));

    resultado.subtitulo("Participantes");

    if (torneo.getInscripciones().isEmpty())
    {
        resultado.linea("Todavía no hay participantes inscritos.");
    }

    for (InscripcionTorneo inscripcion : torneo.getInscripciones())
    {
        String texto = inscripcion.getParticipante().getNombre()
                + " | Inscrito el " + inscripcion.getFecha();

        if (inscripcion.isPreferencial())
        {
            texto += " | Cupo preferencial";
        }

        resultado.linea(texto);
    }

    if (torneo.getCampeon() != null)
    {
        resultado.exito("Campeón: " + torneo.getCampeon().getNombre());
        resultado.linea(torneo.getDescripcionPremio());
    }
}

/**
 * RF-S-15 - Inscribirse en un torneo.
 */
private void inscribirseEnTorneo()
{
    resultado.titulo("Inscribirme en un torneo");

    PerfilJugador perfil = perfil();

    if (perfil == null)
    {
        return;
    }

    Torneo torneo = escogerTorneo(
            EstadoTorneo.INSCRIPCIONES,
            "¿En qué torneo desea inscribirse?");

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

            for (InscripcionEquipo equipoInscrito : perfil.consultarEquipos())
            {
                equipos.add(equipoInscrito.getEquipo());
                nombres.add(equipoInscrito.getEquipo().getNombre());
            }

            int posicion = Dialogos.escoger(
                    this, "¿Qué equipo desea inscribir?", nombres);

            if (posicion < 0)
            {
                return;
            }

            inscripcion = ((TorneoConjunto) torneo).inscribirEquipo(
                    equipos.get(posicion), perfil, LocalDate.now());
        }
        else
        {
            TorneoIndividual individual = (TorneoIndividual) torneo;

            if (individual.getModalidad() == Modalidad.DOBLES)
            {
                String login = Dialogos.texto(
                        this, "Ingrese el login de su pareja");

                if (login == null)
                {
                    return;
                }

                Usuario companero = club.buscarUsuario(login);

                if (companero == null
                        || companero.getPerfilJugador() == null)
                {
                    resultado.aviso("No existe un jugador con ese login o no tiene perfil de jugador.");
                    return;
                }

                Pareja pareja = new Pareja(
                        perfil, companero.getPerfilJugador());

                inscripcion = individual.inscribirPareja(
                        pareja, LocalDate.now());
            }
            else
            {
                inscripcion = individual.inscribirJugador(
                        perfil, LocalDate.now());
            }
        }

        resultado.exito("Quedó inscrito en " + torneo.getNombre() + ".");

        if (inscripcion.isPreferencial())
        {
            resultado.linea("Obtuvo un cupo preferencial.");
        }

        if (inscripcion.getMontoPagado() > 0)
        {
            resultado.linea("Valor de inscripción: "
                    + Formato.pesos(inscripcion.getMontoPagado()));
        }
        else
        {
            resultado.linea("La inscripción no tiene costo.");
        }
    }
    catch (ReglaDominioException e)
    {
        resultado.rechazo(e);
    }
}

/**
 * RF-S-16 - Retirarse de un torneo.
 */
private void retirarseDeTorneo()
{
    resultado.titulo("Retirarme de un torneo");

    PerfilJugador perfil = perfil();

    if (perfil == null)
    {
        return;
    }

    Torneo torneo = escogerTorneo(
            EstadoTorneo.INSCRIPCIONES,
            "¿De qué torneo desea retirarse?");

    if (torneo == null)
    {
        return;
    }

    try
    {
        torneo.retirar(perfil);
        resultado.exito("Se retiró del torneo "
                + torneo.getNombre() + ". El cupo quedó libre.");
    }
    catch (ReglaDominioException e)
    {
        resultado.rechazo(e);
    }
}

/**
 * RF-S-18 - Consultar los bonos de descuento.
 */
private void verBonosTorneo()
{
    resultado.titulo("Mis bonos de descuento");

    List<BonoDescuento> bonos = socio.consultarBonosDisponibles();

    if (bonos.isEmpty())
    {
        resultado.linea("No tiene bonos disponibles.");
        return;
    }

    for (BonoDescuento bono : bonos)
    {
        resultado.linea(bono.getCodigo() + " | "
                + Math.round(bono.getPorcentaje() * 100) + "% | Ganado en "
                + bono.getNombreTorneo());
    }

    resultado.linea("Los bonos se utilizan al pagar en la tienda o cafetería.");
}

}
