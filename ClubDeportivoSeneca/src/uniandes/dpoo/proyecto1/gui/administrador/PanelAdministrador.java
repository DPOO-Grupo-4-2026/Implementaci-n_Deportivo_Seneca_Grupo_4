package uniandes.dpoo.proyecto1.gui.administrador;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import uniandes.dpoo.proyecto1.administracion.Club;
import uniandes.dpoo.proyecto1.administracion.EstadoSolicitud;
import uniandes.dpoo.proyecto1.administracion.GeneradorReportes;
import uniandes.dpoo.proyecto1.administracion.SolicitudCambioTurno;
import uniandes.dpoo.proyecto1.administracion.Turno;
import uniandes.dpoo.proyecto1.competencias.Competencia;
import uniandes.dpoo.proyecto1.competencias.FilaTabla;
import uniandes.dpoo.proyecto1.competencias.InscripcionCompetencia;
import uniandes.dpoo.proyecto1.competencias.PartidoCompetencia;
import uniandes.dpoo.proyecto1.competencias.TablaPosiciones;
import uniandes.dpoo.proyecto1.conjunto.Categoria;
import uniandes.dpoo.proyecto1.conjunto.DeporteConjunto;
import uniandes.dpoo.proyecto1.conjunto.Equipo;
import uniandes.dpoo.proyecto1.conjunto.InscripcionEquipo;
import uniandes.dpoo.proyecto1.excepciones.ReglaDominioException;
import uniandes.dpoo.proyecto1.gui.AccionesComunes;
import uniandes.dpoo.proyecto1.gui.Dialogos;
import uniandes.dpoo.proyecto1.gui.Formato;
import uniandes.dpoo.proyecto1.gui.PanelRol;
import uniandes.dpoo.proyecto1.gui.VentanaPrincipal;
import uniandes.dpoo.proyecto1.gui.graficas.PanelGraficas;
import uniandes.dpoo.proyecto1.individuales.DisciplinaIndividual;
import uniandes.dpoo.proyecto1.individuales.Instalacion;
import uniandes.dpoo.proyecto1.tienda.EstadoSugerencia;
import uniandes.dpoo.proyecto1.tienda.Existencia;
import uniandes.dpoo.proyecto1.tienda.Producto;
import uniandes.dpoo.proyecto1.tienda.SugerenciaProducto;
import uniandes.dpoo.proyecto1.tienda.UbicacionInventario;
import uniandes.dpoo.proyecto1.usuarios.Administrador;
import uniandes.dpoo.proyecto1.usuarios.PerfilJugador;
import uniandes.dpoo.proyecto1.usuarios.Usuario;

/**
 * La pantalla del administrador: equipos, jugadores y competencias, inventario y sugerencias, turnos del
 * personal, reportes y las gráficas del Proyecto 3.
 *
 * En la consola varias opciones tenían submenús (por ejemplo "Equipos y jugadores" llevaba a cuatro
 * opciones más). En la interfaz gráfica cada una de esas acciones es un botón propio dentro de su sección,
 * para que el administrador no tenga que navegar menús.
 */
public class PanelAdministrador extends PanelRol
{
    private Administrador administrador;
    private AccionesComunes comunes;

    public PanelAdministrador(VentanaPrincipal ventana, Club club, Administrador administrador)
    {
        super(ventana, club, "Administrador: " + administrador.getNombre());
        this.administrador = administrador;
        this.comunes = new AccionesComunes(club, resultado, this);

        agregarSeccion("Gráficas");
        agregarOpcion("Ver gráficas del club", "GRAFICAS");
        agregarSeccion("Equipos y jugadores (RF-A-02)");
        agregarOpcion("Ver equipos", "VER_EQUIPOS");
        agregarOpcion("Crear un equipo", "CREAR_EQUIPO");
        agregarOpcion("Dar de baja un equipo", "BAJA_EQUIPO");
        agregarOpcion("Crear perfil de jugador", "CREAR_PERFIL");
        agregarOpcion("Dar de baja un jugador", "BAJA_JUGADOR");
        agregarSeccion("Competencias (RF-A-03, RF-E-08)");
        agregarOpcion("Ver competencia y tablas", "VER_COMPETENCIA");
        agregarOpcion("Inscribir equipo con nómina", "INSCRIBIR_COMPETENCIA");
        agregarOpcion("Programar partido de competencia", "PARTIDO_COMPETENCIA");
        agregarOpcion("Registrar resultado de competencia", "RESULTADO_COMPETENCIA");
        agregarSeccion("Partidos internos (RF-A-07)");
        agregarOpcion("Programar un partido interno", "PROGRAMAR_INTERNO");
        agregarOpcion("Historial de un equipo", "HISTORIAL");
        agregarSeccion("Inventario (RF-A-04 a RF-A-06)");
        agregarOpcion("Ver inventario", "INVENTARIO");
        agregarOpcion("Mover productos", "MOVER");
        agregarOpcion("Reabastecer", "REABASTECER");
        agregarOpcion("Revisar sugerencias", "SUGERENCIAS");
        agregarSeccion("Personal (RF-A-08, RF-A-09)");
        agregarOpcion("Turnos y cobertura", "TURNOS");
        agregarOpcion("Solicitudes de cambio de turno", "SOLICITUDES");
        agregarSeccion("Reportes (RF-A-10 a RF-A-12)");
        agregarOpcion("Ventas por rubro", "VENTAS");
        agregarOpcion("Asistencia de un jugador", "ASISTENCIA");
        agregarOpcion("Instalaciones ocupadas", "INSTALACIONES");

        resultado.titulo("Bienvenida, " + administrador.getNombre());
        resultado.linea("Escoja una opción a la izquierda.");
    }

    @Override
    protected void ejecutarOpcion(String comando)
    {
        switch (comando)
        {
            case "GRAFICAS": mostrarEnCentro(new PanelGraficas(club)); break;
            case "VER_EQUIPOS": verEquipos(); break;
            case "CREAR_EQUIPO": crearEquipo(); break;
            case "BAJA_EQUIPO": darDeBajaEquipo(); break;
            case "CREAR_PERFIL": crearPerfil(); break;
            case "BAJA_JUGADOR": darDeBajaJugador(); break;
            case "VER_COMPETENCIA": verCompetencia(); break;
            case "INSCRIBIR_COMPETENCIA": inscribirEnCompetencia(); break;
            case "PARTIDO_COMPETENCIA": programarPartidoCompetencia(); break;
            case "RESULTADO_COMPETENCIA": registrarResultado(); break;
            case "PROGRAMAR_INTERNO": comunes.programarPartidoInterno(); break;
            case "HISTORIAL": comunes.historialDeEquipo(); break;
            case "INVENTARIO": verInventario(); break;
            case "MOVER": moverProducto(); break;
            case "REABASTECER": reabastecer(); break;
            case "SUGERENCIAS": sugerencias(); break;
            case "TURNOS": turnos(); break;
            case "SOLICITUDES": solicitudesDeCambio(); break;
            case "VENTAS": reporteDeVentas(); break;
            case "ASISTENCIA": comunes.consultarAsistencia(); break;
            case "INSTALACIONES": instalacionesOcupadas(); break;
        }
    }

    // ------------------------------------------------------------------
    // Equipos y jugadores
    // ------------------------------------------------------------------

    /**
     * RF-A-02 - Crear y dar de baja equipos y jugadores (consulta de los equipos)
     */
    private void verEquipos()
    {
        resultado.titulo("Equipos del club");
        for (Equipo equipo : club.getEquipos())
        {
            resultado.linea(Formato.nombreEquipo(equipo));
        }
    }

    /**
     * RF-A-02 - Crear un equipo
     */
    private void crearEquipo()
    {
        resultado.titulo("Crear un equipo");
        String nombre = Dialogos.texto(this, "Nombre del equipo");
        Integer cupo = Dialogos.entero(this, "Cupo máximo de jugadores", 0, 60);
        if (nombre == null || cupo == null)
        {
            return;
        }
        List<String> deportes = new ArrayList<String>();
        for (DeporteConjunto deporte : club.getDeportes())
        {
            deportes.add(deporte.getNombre());
        }
        int cualDeporte = Dialogos.escoger(this, "Deporte", deportes);
        if (cualDeporte < 0)
        {
            return;
        }
        List<String> categorias = new ArrayList<String>();
        for (Categoria categoria : club.getCategorias())
        {
            categorias.add(categoria.getNombre() + " (" + categoria.getEdadMinima() + " a " + categoria.getEdadMaxima() + " años)");
        }
        int cualCategoria = Dialogos.escoger(this, "Categoría", categorias);
        if (cualCategoria < 0)
        {
            return;
        }
        try
        {
            Equipo equipo = club.crearEquipo(administrador, nombre, cupo, club.getDeportes().get(cualDeporte),
                    club.getCategorias().get(cualCategoria));
            resultado.exito("Equipo creado: " + Formato.nombreEquipo(equipo));
        }
        catch (ReglaDominioException e)
        {
            resultado.rechazo(e);
        }
    }

    /**
     * RF-A-02 - Dar de baja un equipo
     */
    private void darDeBajaEquipo()
    {
        resultado.titulo("Dar de baja un equipo");
        Equipo equipo = comunes.escogerEquipo("¿Qué equipo da de baja?");
        if (equipo == null)
        {
            return;
        }
        try
        {
            club.darDeBajaEquipo(administrador, equipo);
            resultado.exito(equipo.getNombre() + " quedó dado de baja. Sus partidos se conservan.");
        }
        catch (ReglaDominioException e)
        {
            resultado.rechazo(e);
        }
    }

    /**
     * RF-A-02 - Crear el perfil de jugador de un usuario
     */
    private void crearPerfil()
    {
        resultado.titulo("Crear perfil de jugador");
        List<Usuario> sinPerfil = new ArrayList<Usuario>();
        List<String> nombres = new ArrayList<String>();
        for (Usuario usuario : club.getUsuarios())
        {
            if (usuario.getPerfilJugador() == null)
            {
                sinPerfil.add(usuario);
                nombres.add(usuario.getNombre() + " (" + usuario.getRol() + ")");
            }
        }
        int posicion = Dialogos.escoger(this, "¿A quién le crea el perfil de jugador?", nombres);
        if (posicion < 0)
        {
            return;
        }
        try
        {
            club.crearPerfilJugador(administrador, sinPerfil.get(posicion));
            resultado.exito(sinPerfil.get(posicion).getNombre() + " ya puede inscribirse como jugador.");
        }
        catch (ReglaDominioException e)
        {
            resultado.rechazo(e);
        }
    }

    /**
     * RF-A-02 - Dar de baja un jugador
     */
    private void darDeBajaJugador()
    {
        resultado.titulo("Dar de baja un jugador");
        List<PerfilJugador> activos = new ArrayList<PerfilJugador>();
        List<String> nombres = new ArrayList<String>();
        for (Usuario usuario : club.getUsuarios())
        {
            PerfilJugador perfil = usuario.getPerfilJugador();
            if (perfil != null && perfil.isActivo())
            {
                activos.add(perfil);
                nombres.add(usuario.getNombre());
            }
        }
        int posicion = Dialogos.escoger(this, "¿A qué jugador da de baja?", nombres);
        if (posicion < 0)
        {
            return;
        }
        try
        {
            club.darDeBajaJugador(administrador, activos.get(posicion));
            resultado.exito(nombres.get(posicion) + " quedó dado de baja. Su historia se conserva.");
        }
        catch (ReglaDominioException e)
        {
            resultado.rechazo(e);
        }
    }

    // ------------------------------------------------------------------
    // Competencias
    // ------------------------------------------------------------------

    private Competencia escogerCompetencia()
    {
        List<String> nombres = new ArrayList<String>();
        for (Competencia competencia : club.getCompetencias())
        {
            nombres.add(competencia.getNombre() + " (" + competencia.getDeporte().getNombre() + " " + competencia.getCategoria().getNombre()
                    + ", nómina mínima " + competencia.getNominaMinima() + ")");
        }
        int posicion = Dialogos.escoger(this, "¿Qué competencia?", nombres);
        if (posicion < 0)
        {
            return null;
        }
        return club.getCompetencias().get(posicion);
    }

    /**
     * RF-A-03 - Consultar una competencia: equipos inscritos, partidos y tablas de posiciones
     */
    private void verCompetencia()
    {
        Competencia competencia = escogerCompetencia();
        if (competencia == null)
        {
            return;
        }
        resultado.titulo(competencia.getNombre());
        resultado.subtitulo("Equipos inscritos");
        for (InscripcionCompetencia inscripcion : competencia.getInscripciones())
        {
            resultado.linea(inscripcion.getEquipo().getNombre() + " (nómina de " + inscripcion.getNomina().getRenglones().size() + ")");
        }
        resultado.subtitulo("Partidos");
        for (PartidoCompetencia partido : competencia.getPartidos())
        {
            resultado.linea(Formato.partido(partido));
        }
        for (TablaPosiciones tabla : competencia.getTablas())
        {
            resultado.subtitulo("Tabla: " + tabla.getNombre());
            resultado.linea("Equipo                              PJ  G  E  P  GF GC PTS");
            for (FilaTabla fila : tabla.getFilas())
            {
                resultado.linea(String.format("%-34s %3d %2d %2d %2d %3d %2d %3d", fila.getEquipo().getNombre(), fila.getPartidosJugados(),
                        fila.getGanados(), fila.getEmpatados(), fila.getPerdidos(), fila.getAFavor(), fila.getEnContra(), fila.getPuntos()));
            }
        }
    }

    /**
     * RF-E-08 - Inscribir un equipo con su nómina
     *
     * La nómina son los jugadores del equipo que pueden jugar ese torneo. Se proponen todos los habilitados;
     * la competencia revisa que alcancen la nómina mínima (RN-16).
     */
    private void inscribirEnCompetencia()
    {
        resultado.titulo("Inscribir un equipo en una competencia");
        Competencia competencia = escogerCompetencia();
        if (competencia == null)
        {
            return;
        }
        Equipo equipo = comunes.escogerEquipo("¿Qué equipo inscribe?");
        if (equipo == null)
        {
            return;
        }
        List<PerfilJugador> nomina = new ArrayList<PerfilJugador>();
        for (InscripcionEquipo inscripcion : equipo.getInscripciones())
        {
            if (inscripcion.estaHabilitado())
            {
                nomina.add(inscripcion.getJugador());
            }
        }
        resultado.linea("Se propone una nómina con los " + nomina.size() + " jugadores habilitados del equipo.");
        try
        {
            competencia.inscribirEquipo(equipo, nomina);
            resultado.exito(equipo.getNombre() + " quedó inscrito en " + competencia.getNombre() + ".");
        }
        catch (ReglaDominioException e)
        {
            resultado.rechazo(e);
        }
    }

    /**
     * RF-A-03 - Programar un partido de competencia
     */
    private void programarPartidoCompetencia()
    {
        resultado.titulo("Programar un partido de competencia");
        Competencia competencia = escogerCompetencia();
        if (competencia == null)
        {
            return;
        }
        Equipo equipo = comunes.escogerEquipo("¿Qué equipo del club juega?");
        if (equipo == null)
        {
            return;
        }
        String rival = Dialogos.texto(this, "Institución rival");
        String escenario = Dialogos.texto(this, "Escenario");
        String fase = Dialogos.texto(this, "Fase (por ejemplo Liga, Grupo A, Cuartos de final)");
        LocalDate fecha = Dialogos.fecha(this, "Fecha");
        if (rival == null || escenario == null || fase == null || fecha == null)
        {
            return;
        }
        String id = competencia.siguienteIdPartido();
        try
        {
            PartidoCompetencia partido = competencia.programarPartido(id, fecha, equipo, rival, escenario, fase);
            resultado.exito("Partido programado: " + Formato.partido(partido));
        }
        catch (ReglaDominioException e)
        {
            resultado.rechazo(e);
        }
    }

    /**
     * RF-A-03 - Registrar el resultado de un partido de competencia
     *
     * La liga y la competencia por fases registran el resultado cada una a su manera (por ejemplo, en
     * eliminación directa no se acepta empate).
     */
    private void registrarResultado()
    {
        resultado.titulo("Registrar resultado de competencia");
        Competencia competencia = escogerCompetencia();
        if (competencia == null)
        {
            return;
        }
        List<PartidoCompetencia> porJugar = new ArrayList<PartidoCompetencia>();
        List<String> nombres = new ArrayList<String>();
        for (PartidoCompetencia partido : competencia.getPartidos())
        {
            if (!partido.isJugado())
            {
                porJugar.add(partido);
                nombres.add(Formato.partido(partido));
            }
        }
        int posicion = Dialogos.escoger(this, "¿Qué partido?", nombres);
        if (posicion < 0)
        {
            return;
        }
        PartidoCompetencia partido = porJugar.get(posicion);
        Integer nuestro = Dialogos.entero(this, "Marcador de " + partido.getEquipo().getNombre(), 0, 300);
        Integer rival = Dialogos.entero(this, "Marcador de " + partido.getInstitucionRival(), 0, 300);
        if (nuestro == null || rival == null)
        {
            return;
        }
        try
        {
            competencia.registrarResultado(partido, nuestro, rival);
            resultado.exito("Resultado registrado: " + Formato.partido(partido));
        }
        catch (ReglaDominioException e)
        {
            resultado.rechazo(e);
        }
    }

    // ------------------------------------------------------------------
    // Inventario y sugerencias
    // ------------------------------------------------------------------

    private UbicacionInventario escogerUbicacion(String pregunta)
    {
        List<String> nombres = new ArrayList<String>();
        for (UbicacionInventario ubicacion : club.getUbicaciones())
        {
            nombres.add(ubicacion.getNombre());
        }
        int posicion = Dialogos.escoger(this, pregunta, nombres);
        if (posicion < 0)
        {
            return null;
        }
        return club.getUbicaciones().get(posicion);
    }

    private Producto escogerProducto(String pregunta)
    {
        List<String> nombres = new ArrayList<String>();
        for (Producto producto : club.getProductos())
        {
            nombres.add(producto.getCodigo() + " " + producto.getNombre());
        }
        int posicion = Dialogos.escoger(this, pregunta, nombres);
        if (posicion < 0)
        {
            return null;
        }
        return club.getProductos().get(posicion);
    }

    /**
     * RF-A-04 - Consultar el inventario
     */
    private void verInventario()
    {
        resultado.titulo("Inventario");
        for (UbicacionInventario ubicacion : club.getUbicaciones())
        {
            resultado.subtitulo(ubicacion.getNombre());
            for (Existencia existencia : club.consultarInventario(ubicacion))
            {
                resultado.linea(String.format("%-30s %5d", existencia.getProducto().getNombre(), existencia.getCantidadDisponible()));
            }
        }
    }

    /**
     * RF-A-05 - Mover artículos de un lugar a otro
     */
    private void moverProducto()
    {
        resultado.titulo("Mover productos");
        Producto producto = escogerProducto("¿Qué producto?");
        if (producto == null)
        {
            return;
        }
        UbicacionInventario origen = escogerUbicacion("¿Desde dónde?");
        UbicacionInventario destino = escogerUbicacion("¿Hacia dónde?");
        Integer cantidad = Dialogos.entero(this, "¿Cuántas unidades?", 0, 1000);
        if (origen == null || destino == null || cantidad == null)
        {
            return;
        }
        try
        {
            club.moverProducto(administrador, producto, origen, destino, cantidad, LocalDate.now());
            resultado.exito("Se movieron " + cantidad + " de " + producto.getNombre() + " de " + origen.getNombre() + " a "
                    + destino.getNombre() + ".");
        }
        catch (ReglaDominioException e)
        {
            resultado.rechazo(e);
        }
    }

    /**
     * RF-A-05 - Reabastecer (llegó mercancía nueva)
     */
    private void reabastecer()
    {
        resultado.titulo("Reabastecer");
        Producto producto = escogerProducto("¿Qué producto?");
        if (producto == null)
        {
            return;
        }
        UbicacionInventario destino = escogerUbicacion("¿A dónde llega?");
        Integer cantidad = Dialogos.entero(this, "¿Cuántas unidades?", 0, 1000);
        if (destino == null || cantidad == null)
        {
            return;
        }
        try
        {
            club.reabastecer(administrador, producto, destino, cantidad, LocalDate.now());
            resultado.exito("Se ingresaron " + cantidad + " de " + producto.getNombre() + " en " + destino.getNombre() + ".");
        }
        catch (ReglaDominioException e)
        {
            resultado.rechazo(e);
        }
    }

    /**
     * RF-A-06 - Aprobar o rechazar sugerencias
     */
    private void sugerencias()
    {
        resultado.titulo("Sugerencias pendientes");
        List<SugerenciaProducto> pendientes = new ArrayList<SugerenciaProducto>();
        List<String> nombres = new ArrayList<String>();
        for (SugerenciaProducto sugerencia : club.getSugerencias())
        {
            if (sugerencia.getEstado() == EstadoSugerencia.PENDIENTE)
            {
                String texto = sugerencia.getDescripcion() + " (de " + sugerencia.getAutor().getNombre() + ", " + sugerencia.getFecha() + ")";
                pendientes.add(sugerencia);
                nombres.add(texto);
                resultado.linea(texto);
            }
        }
        int posicion = Dialogos.escoger(this, "¿Cuál sugerencia quiere resolver?", nombres);
        if (posicion < 0)
        {
            return;
        }
        SugerenciaProducto sugerencia = pendientes.get(posicion);
        int decision = Dialogos.escogerBoton(this, sugerencia.getDescripcion(), new String[] { "Aprobar", "Rechazar" });
        if (decision < 0)
        {
            return;
        }
        try
        {
            if (decision == 0)
            {
                sugerencia.aprobar(administrador);
            }
            else
            {
                sugerencia.rechazar(administrador);
            }
            resultado.exito("La sugerencia quedó " + Formato.bonito(sugerencia.getEstado()).toLowerCase() + ".");
        }
        catch (ReglaDominioException e)
        {
            resultado.rechazo(e);
        }
    }

    // ------------------------------------------------------------------
    // Turnos y reportes
    // ------------------------------------------------------------------

    /**
     * RF-A-08 - Administrar los turnos
     *
     * Muestra los turnos de un día y revisa, hora por hora, si hay el personal mínimo (RN-37).
     */
    private void turnos()
    {
        DayOfWeek[] dias = DayOfWeek.values();
        List<String> nombres = new ArrayList<String>();
        for (DayOfWeek dia : dias)
        {
            nombres.add(Formato.dia(dia));
        }
        int posicion = Dialogos.escoger(this, "¿Qué día?", nombres);
        if (posicion < 0)
        {
            return;
        }
        DayOfWeek dia = dias[posicion];
        resultado.titulo("Turnos del " + Formato.dia(dia).toLowerCase());
        for (Turno turno : club.getTurnos())
        {
            if (turno.getDia() == dia)
            {
                resultado.linea(turno.getHoraInicio() + " a " + turno.getHoraFin() + "  " + turno.getEmpleado().getNombre() + " ("
                        + turno.getEmpleado().getRol() + ")");
            }
        }
        resultado.subtitulo("Cobertura (2 entrenadores y 1 fisioterapeuta)");
        LocalTime hora = club.getHoraApertura();
        boolean todoBien = true;
        while (hora.isBefore(club.getHoraCierre()))
        {
            if (!club.hayCobertura(dia, hora))
            {
                resultado.linea("A las " + hora + " NO hay el personal mínimo.");
                todoBien = false;
            }
            hora = hora.plusHours(1);
        }
        if (todoBien)
        {
            resultado.linea("Todas las horas tienen el personal mínimo.");
        }
    }

    /**
     * RF-A-09 - Aprobar o rechazar cambios de turno
     *
     * Antes de aprobar, el club revisa que el reemplazo no tenga otro turno a esa hora y que no se pierda la
     * cobertura mínima (RN-37).
     */
    private void solicitudesDeCambio()
    {
        resultado.titulo("Solicitudes de cambio de turno pendientes");
        List<SolicitudCambioTurno> pendientes = new ArrayList<SolicitudCambioTurno>();
        List<String> nombres = new ArrayList<String>();
        for (SolicitudCambioTurno solicitud : club.getSolicitudes())
        {
            if (solicitud.getEstado() == EstadoSolicitud.PENDIENTE)
            {
                Turno turno = solicitud.getTurno();
                String texto = solicitud.getSolicitante().getNombre() + " cede " + Formato.dia(turno.getDia()) + " " + turno.getHoraInicio() + "-"
                        + turno.getHoraFin() + " a " + solicitud.getReemplazo().getNombre() + " (" + solicitud.getMotivo() + ")";
                pendientes.add(solicitud);
                nombres.add(texto);
                resultado.linea(texto);
            }
        }
        int posicion = Dialogos.escoger(this, "¿Cuál solicitud quiere resolver?", nombres);
        if (posicion < 0)
        {
            return;
        }
        SolicitudCambioTurno solicitud = pendientes.get(posicion);
        int decision = Dialogos.escogerBoton(this, nombres.get(posicion), new String[] { "Aprobar", "Rechazar" });
        if (decision < 0)
        {
            return;
        }
        try
        {
            club.resolverCambioTurno(administrador, solicitud, decision == 0);
            resultado.exito("La solicitud quedó " + Formato.bonito(solicitud.getEstado()).toLowerCase() + ".");
        }
        catch (ReglaDominioException e)
        {
            resultado.rechazo(e);
        }
    }

    /**
     * RF-A-10 - Generar reportes de ventas por rubro y periodo
     */
    private void reporteDeVentas()
    {
        LocalDate desde = Dialogos.fecha(this, "Desde");
        LocalDate hasta = Dialogos.fecha(this, "Hasta");
        if (desde == null || hasta == null)
        {
            return;
        }
        Map<String, Double> totales = new GeneradorReportes(club).ventasPorRubro(desde, hasta);
        resultado.titulo("Ventas del " + desde + " al " + hasta);
        double total = 0;
        for (String rubro : totales.keySet())
        {
            resultado.linea(String.format("%-15s %s", rubro, Formato.pesos(totales.get(rubro))));
            total = total + totales.get(rubro);
        }
        resultado.linea(String.format("%-15s %s", "TOTAL", Formato.pesos(total)));
    }

    /**
     * RF-A-12 - Consultar el estado de las instalaciones
     */
    private void instalacionesOcupadas()
    {
        LocalDate fecha = Dialogos.fecha(this, "Fecha");
        LocalTime inicio = Dialogos.hora(this, "Desde la hora");
        LocalTime fin = Dialogos.hora(this, "Hasta la hora");
        if (fecha == null || inicio == null || fin == null)
        {
            return;
        }
        resultado.titulo("Instalaciones el " + fecha + " de " + inicio + " a " + fin);
        for (DisciplinaIndividual disciplina : club.getDisciplinas())
        {
            List<Instalacion> ocupadas = disciplina.consultarInstalacionesOcupadas(fecha, inicio, fin);
            for (Instalacion instalacion : disciplina.getInstalaciones())
            {
                String estado = "libre";
                if (ocupadas.contains(instalacion))
                {
                    estado = "OCUPADA";
                }
                resultado.linea(disciplina.getNombre() + " | " + instalacion.getNombre() + " | " + estado);
            }
        }
    }
}
