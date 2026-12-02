package uniandes.dpoo.proyecto1.pruebas;

import java.io.File;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import uniandes.dpoo.proyecto1.administracion.Club;
import uniandes.dpoo.proyecto1.competencias.Competencia;
import uniandes.dpoo.proyecto1.competencias.PartidoCompetencia;
import uniandes.dpoo.proyecto1.conjunto.Equipo;
import uniandes.dpoo.proyecto1.conjunto.EstadisticaFutbol;
import uniandes.dpoo.proyecto1.conjunto.InscripcionEquipo;
import uniandes.dpoo.proyecto1.conjunto.PartidoInterno;
import uniandes.dpoo.proyecto1.entrenamiento.EstadoAsistencia;
import uniandes.dpoo.proyecto1.entrenamiento.RegistroAsistencia;
import uniandes.dpoo.proyecto1.entrenamiento.SesionEntrenamiento;
import uniandes.dpoo.proyecto1.excepciones.ReglaDominioException;
import uniandes.dpoo.proyecto1.individuales.DisciplinaIndividual;
import uniandes.dpoo.proyecto1.individuales.InscripcionDisciplina;
import uniandes.dpoo.proyecto1.individuales.Instalacion;
import uniandes.dpoo.proyecto1.individuales.Modalidad;
import uniandes.dpoo.proyecto1.individuales.Nivel;
import uniandes.dpoo.proyecto1.individuales.PartidoPractica;
import uniandes.dpoo.proyecto1.individuales.Reserva;
import uniandes.dpoo.proyecto1.persistencia.PersistenciaClub;
import uniandes.dpoo.proyecto1.tienda.PagoMensualidad;
import uniandes.dpoo.proyecto1.tienda.Producto;
import uniandes.dpoo.proyecto1.tienda.TipoUbicacion;
import uniandes.dpoo.proyecto1.tienda.UbicacionInventario;
import uniandes.dpoo.proyecto1.tienda.Venta;
import uniandes.dpoo.proyecto1.tienda.VentaCafeteria;
import uniandes.dpoo.proyecto1.tienda.VentaTienda;
import uniandes.dpoo.proyecto1.usuarios.Administrador;
import uniandes.dpoo.proyecto1.usuarios.Entrenador;
import uniandes.dpoo.proyecto1.usuarios.PerfilJugador;
import uniandes.dpoo.proyecto1.usuarios.Socio;

/**
 * Programa de prueba que arma datos/club_pruebas.txt: el club de ejemplo más dos meses de actividad
 * (partidos internos y de competencia, prácticas con ranking, entrenamientos con asistencia, ventas y
 * mensualidades), para que las cuatro gráficas tengan qué mostrar.
 *
 * Todo se crea con los mismos métodos del modelo que usan las interfaces, así que los datos cumplen las
 * reglas del dominio. Si algo se rechaza se escribe en consola y se sigue. El Random tiene semilla fija para
 * que el archivo salga igual cada vez.
 */
public class GeneradorDatosPrueba
{
    private static final LocalDate INICIO = LocalDate.of(2026, 9, 28);
    private static final LocalDate FIN = LocalDate.of(2026, 11, 26);

    private Club club;
    private Random azar = new Random(2026);
    private int rechazos = 0;

    public static void main(String[] args) throws Exception
    {
        PersistenciaClub persistencia = new PersistenciaClub();
        GeneradorDatosPrueba generador = new GeneradorDatosPrueba();
        generador.club = persistencia.cargar(new File("datos/club_ejemplo.txt"));

        generador.partidosInternos();
        generador.competencias();
        generador.disciplinas();
        generador.entrenamientos();
        generador.ventasYMensualidades();

        persistencia.guardar(generador.club, new File("datos/club_pruebas.txt"));
        System.out.println("Listo: datos/club_pruebas.txt (" + generador.rechazos + " operaciones rechazadas por reglas)");
    }

    private void rechazado(ReglaDominioException e)
    {
        rechazos++;
        System.out.println("Rechazado: " + e.getMessage());
    }

    private Equipo equipo(String nombre)
    {
        for (Equipo equipo : club.getEquipos())
        {
            if (equipo.getNombre().equals(nombre))
            {
                return equipo;
            }
        }
        return null;
    }

    private DisciplinaIndividual disciplina(String nombre)
    {
        for (DisciplinaIndividual disciplina : club.getDisciplinas())
        {
            if (disciplina.getNombre().equals(nombre))
            {
                return disciplina;
            }
        }
        return null;
    }

    // ------------------------------------------------------------------
    // Partidos internos: Mayores A contra Mayores B, cada sábado
    // ------------------------------------------------------------------

    private void partidosInternos()
    {
        Equipo a = equipo("Seneca Futbol Mayores A");
        Equipo b = equipo("Seneca Futbol Mayores B");
        LocalDate fecha = INICIO.with(DayOfWeek.SATURDAY);
        int numero = 0;
        while (!fecha.isAfter(FIN))
        {
            Equipo local = a;
            Equipo visitante = b;
            if (numero % 2 == 1)
            {
                local = b;
                visitante = a;
            }
            try
            {
                PartidoInterno partido = club.programarPartidoInterno(club.siguienteIdPartidoInterno(), local, visitante, fecha);
                // A va un poco mejor que B, para que el pastel de cada equipo se vea distinto
                int golesA = azar.nextInt(4);
                int golesB = azar.nextInt(3);
                int golesLocal = golesA;
                int golesVisitante = golesB;
                if (local == b)
                {
                    golesLocal = golesB;
                    golesVisitante = golesA;
                }
                repartirGoles(partido, local, golesLocal);
                repartirGoles(partido, visitante, golesVisitante);
                partido.cerrar(golesLocal, golesVisitante);
            }
            catch (ReglaDominioException e)
            {
                rechazado(e);
            }
            fecha = fecha.plusWeeks(1);
            numero++;
        }
    }

    /**
     * Le da los goles a jugadores al azar del equipo, sin tarjetas para que nadie quede suspendido.
     */
    private void repartirGoles(PartidoInterno partido, Equipo equipo, int goles) throws ReglaDominioException
    {
        List<InscripcionEquipo> inscritos = equipo.getInscripciones();
        int[] golesPorJugador = new int[inscritos.size()];
        for (int i = 0; i < goles; i++)
        {
            golesPorJugador[azar.nextInt(Math.min(6, inscritos.size()))]++;
        }
        for (int i = 0; i < inscritos.size(); i++)
        {
            if (golesPorJugador[i] > 0)
            {
                PerfilJugador jugador = inscritos.get(i).getJugador();
                partido.registrarEstadistica(new EstadisticaFutbol(jugador, partido, golesPorJugador[i], azar.nextInt(2), 0, 0));
            }
        }
    }

    // ------------------------------------------------------------------
    // Competencias: los dos equipos de mayores en la liga, A también en el torneo por fases
    // ------------------------------------------------------------------

    private void competencias()
    {
        String[] rivales = { "Universidad del Norte", "Club Los Andes", "Politecnico Central", "Deportivo Sabana", "Club La Pradera",
            "Universidad Libre", "Atletico Chapinero", "Club El Bosque" };
        Equipo a = equipo("Seneca Futbol Mayores A");
        Equipo b = equipo("Seneca Futbol Mayores B");
        for (Competencia competencia : club.getCompetencias())
        {
            List<Equipo> participantes = new ArrayList<Equipo>();
            participantes.add(a);
            if (competencia.getNombre().equals("Torneo de los Cerros"))
            {
                participantes.add(b);
            }
            for (Equipo equipo : participantes)
            {
                try
                {
                    competencia.inscribirEquipo(equipo, habilitados(equipo));
                    LocalDate fecha = INICIO.with(DayOfWeek.WEDNESDAY);
                    for (int i = 0; i < 6; i++)
                    {
                        String rival = rivales[azar.nextInt(rivales.length)];
                        PartidoCompetencia partido = competencia.programarPartido(competencia.siguienteIdPartido(), fecha.plusWeeks(i + i % 2),
                                equipo, rival, "Estadio " + rival, "Fecha " + (i + 1));
                        int nuestro = azar.nextInt(4);
                        int suyo = azar.nextInt(3);
                        if (nuestro == suyo && competencia.getNombre().equals("Torneo ASCUN"))
                        {
                            nuestro++; // En eliminación directa no hay empates
                        }
                        competencia.registrarResultado(partido, nuestro, suyo);
                    }
                }
                catch (ReglaDominioException e)
                {
                    rechazado(e);
                }
            }
        }
    }

    private List<PerfilJugador> habilitados(Equipo equipo)
    {
        List<PerfilJugador> nomina = new ArrayList<PerfilJugador>();
        for (InscripcionEquipo inscripcion : equipo.getInscripciones())
        {
            if (inscripcion.estaHabilitado())
            {
                nomina.add(inscripcion.getJugador());
            }
        }
        return nomina;
    }

    // ------------------------------------------------------------------
    // Disciplinas individuales: inscripciones, reservas y prácticas con ranking
    // ------------------------------------------------------------------

    private void disciplinas()
    {
        inscribir("Tenis", "sofia", Nivel.INTERMEDIO);
        inscribir("Tenis", "mateo", Nivel.PRINCIPIANTE);
        inscribir("Tenis", "jugA1", Nivel.AVANZADO);
        inscribir("Tenis", "jugB1", Nivel.INTERMEDIO);
        inscribir("Padel", "sofia", Nivel.INTERMEDIO);
        inscribir("Padel", "valentina", Nivel.INTERMEDIO);
        inscribir("Padel", "andres", Nivel.INTERMEDIO);
        inscribir("Padel", "jugA2", Nivel.AVANZADO);
        inscribir("Tenis de mesa", "mateo", Nivel.PRINCIPIANTE);
        inscribir("Tenis de mesa", "andres", Nivel.PRINCIPIANTE);

        // Parejas que juegan seguido: el primero de cada pareja es quien reserva
        practicasSemanales("Tenis", "sofia", "andres", DayOfWeek.TUESDAY, 18);
        practicasSemanales("Tenis", "valentina", "mateo", DayOfWeek.THURSDAY, 7);
        practicasSemanales("Tenis", "jugB1", "jugA1", DayOfWeek.SATURDAY, 9);
        practicasSemanales("Tenis", "andres", "jugB1", DayOfWeek.SATURDAY, 11);
        practicasDobles("Padel", new String[] { "valentina", "andres", "sofia", "jugA2" }, DayOfWeek.WEDNESDAY, 19);
        practicasDobles("Padel", new String[] { "andres", "sofia", "jugA2", "valentina" }, DayOfWeek.FRIDAY, 18);
        practicasSemanales("Tenis de mesa", "mateo", "andres", DayOfWeek.MONDAY, 17);

        reservasSueltas();

        // Unas reservas futuras sin partido, para que el mapa muestre lo que viene
        reservarSinPartido("Tenis", "sofia", FIN.plusDays(5), 18);
        reservarSinPartido("Tenis de mesa", "mateo", FIN.plusDays(7), 17);
    }

    private void inscribir(String nombreDisciplina, String login, Nivel nivel)
    {
        Socio socio = (Socio) club.buscarUsuario(login);
        try
        {
            if (socio.getPerfilJugador() == null)
            {
                socio.crearPerfilJugador();
            }
            disciplina(nombreDisciplina).inscribir(socio.getPerfilJugador(), nivel);
        }
        catch (ReglaDominioException e)
        {
            rechazado(e);
        }
    }

    private InscripcionDisciplina inscripcionDe(DisciplinaIndividual disciplina, String login)
    {
        for (InscripcionDisciplina inscripcion : disciplina.getInscripciones())
        {
            if (inscripcion.getJugador().getUsuario().getLogin().equals(login))
            {
                return inscripcion;
            }
        }
        return null;
    }

    /**
     * Una práctica de una hora cada semana, el mismo día, en la primera instalación que esté libre. A veces
     * gana uno y a veces el otro, así el ranking sube y baja.
     */
    private void practicasSemanales(String nombreDisciplina, String quienReserva, String rival, DayOfWeek dia, int hora)
    {
        practicasDobles(nombreDisciplina, new String[] { quienReserva, rival }, dia, hora);
    }

    /**
     * Igual, pero con 2 o 4 jugadores. Con 4 es dobles: el primero y el tercero contra el segundo y el cuarto.
     */
    private void practicasDobles(String nombreDisciplina, String[] logins, DayOfWeek dia, int hora)
    {
        DisciplinaIndividual disciplina = disciplina(nombreDisciplina);
        List<InscripcionDisciplina> participantes = new ArrayList<InscripcionDisciplina>();
        for (String login : logins)
        {
            InscripcionDisciplina inscripcion = inscripcionDe(disciplina, login);
            if (inscripcion == null)
            {
                return;
            }
            participantes.add(inscripcion);
        }
        LocalDate fecha = INICIO.with(dia);
        while (!fecha.isAfter(FIN))
        {
            try
            {
                Reserva reserva = reservar(disciplina, (Socio) participantes.get(0).getJugador().getUsuario(), fecha, hora, participantes.size());
                if (reserva != null)
                {
                    PartidoPractica partido = disciplina.programarPartidoPractica(club.siguienteIdPractica(), reserva, participantes);
                    int setsUno = azar.nextInt(3);
                    int setsOtro = 2;
                    if (azar.nextBoolean())
                    {
                        setsUno = 2;
                        setsOtro = azar.nextInt(2);
                    }
                    partido.cerrarYActualizarRanking(setsUno, setsOtro);
                }
            }
            catch (ReglaDominioException e)
            {
                rechazado(e);
            }
            fecha = fecha.plusWeeks(1);
        }
    }

    private Reserva reservar(DisciplinaIndividual disciplina, Socio socio, LocalDate fecha, int hora, int jugadores) throws ReglaDominioException
    {
        LocalTime inicio = LocalTime.of(hora, 0);
        LocalTime fin = inicio.plusHours(1);
        Modalidad modalidad = Modalidad.SENCILLOS;
        if (jugadores == 4)
        {
            modalidad = Modalidad.DOBLES;
        }
        for (Instalacion instalacion : disciplina.getInstalaciones())
        {
            if (!disciplina.consultarInstalacionesOcupadas(fecha, inicio, fin).contains(instalacion) && instalacion.getCapacidadMaxima() >= jugadores)
            {
                return disciplina.reservar(club.siguienteIdReserva(), socio, instalacion, fecha, inicio, fin, modalidad, jugadores);
            }
        }
        return null;
    }

    /**
     * Reservas de una hora sin partido, en días y horas al azar, con más gente al final de la tarde y los
     * fines de semana por la mañana. Son las que le dan forma al mapa de ocupación. Si una choca con otra
     * reserva, simplemente no se hace (no es un error de los datos).
     */
    private void reservasSueltas()
    {
        String[] tenistas = { "sofia", "valentina", "andres", "mateo" };
        int[] horasEntreSemana = { 6, 7, 12, 16, 17, 17, 18, 18, 19, 19, 20 };
        int[] horasFinDeSemana = { 7, 8, 8, 9, 9, 10, 10, 11, 15, 16 };
        LocalDate dia = INICIO;
        while (!dia.isAfter(FIN))
        {
            boolean finDeSemana = dia.getDayOfWeek().getValue() >= 6;
            int cuantas = azar.nextInt(3);
            if (finDeSemana)
            {
                cuantas = cuantas + 2;
            }
            for (int i = 0; i < cuantas; i++)
            {
                int hora = horasEntreSemana[azar.nextInt(horasEntreSemana.length)];
                if (finDeSemana)
                {
                    hora = horasFinDeSemana[azar.nextInt(horasFinDeSemana.length)];
                }
                String disciplina = "Tenis";
                if (azar.nextInt(3) == 0)
                {
                    disciplina = "Tenis de mesa";
                }
                try
                {
                    reservar(disciplina(disciplina), (Socio) club.buscarUsuario(tenistas[azar.nextInt(tenistas.length)]), dia, hora, 2);
                }
                catch (ReglaDominioException e)
                {
                    // Chocó con otra reserva: se deja así
                }
            }
            dia = dia.plusDays(1);
        }
    }

    private void reservarSinPartido(String nombreDisciplina, String login, LocalDate fecha, int hora)
    {
        try
        {
            reservar(disciplina(nombreDisciplina), (Socio) club.buscarUsuario(login), fecha, hora, 2);
        }
        catch (ReglaDominioException e)
        {
            rechazado(e);
        }
    }

    // ------------------------------------------------------------------
    // Entrenamientos: martes y jueves en la mañana para cada equipo de mayores
    // ------------------------------------------------------------------

    private void entrenamientos()
    {
        Entrenador carlos = (Entrenador) club.buscarUsuario("ent1");
        Entrenador diana = (Entrenador) club.buscarUsuario("ent2");
        Instalacion cancha = club.getInstalaciones().get(0);
        EstadoAsistencia[] estados = { EstadoAsistencia.ASISTIO, EstadoAsistencia.ASISTIO, EstadoAsistencia.ASISTIO, EstadoAsistencia.ASISTIO,
            EstadoAsistencia.LLEGO_TARDE, EstadoAsistencia.FALTO };

        LocalDate semana = INICIO;
        while (!semana.isAfter(FIN))
        {
            sesion(carlos, equipo("Seneca Futbol Mayores A"), cancha, semana.with(DayOfWeek.TUESDAY), 8, estados);
            sesion(diana, equipo("Seneca Futbol Mayores B"), cancha, semana.with(DayOfWeek.THURSDAY), 8, estados);
            semana = semana.plusWeeks(1);
        }
    }

    private void sesion(Entrenador entrenador, Equipo equipo, Instalacion instalacion, LocalDate fecha, int hora, EstadoAsistencia[] estados)
    {
        if (fecha.isAfter(FIN))
        {
            return;
        }
        SesionEntrenamiento sesion = new SesionEntrenamiento(club.siguienteIdSesion(), entrenador, instalacion, fecha, LocalTime.of(hora, 0), 90);
        sesion.setEquipo(equipo);
        club.agregarSesion(sesion);
        try
        {
            for (InscripcionEquipo inscripcion : equipo.getInscripciones())
            {
                sesion.convocar(inscripcion.getJugador());
            }
            for (RegistroAsistencia registro : sesion.getRegistros())
            {
                EstadoAsistencia estado = estados[azar.nextInt(estados.length)];
                Integer nota = null;
                if (estado != EstadoAsistencia.FALTO)
                {
                    nota = 2 + azar.nextInt(4);
                }
                sesion.registrarAsistencia(registro.getJugador(), estado, nota, "");
            }
            sesion.cerrar();
        }
        catch (ReglaDominioException e)
        {
            rechazado(e);
        }
    }

    // ------------------------------------------------------------------
    // Ventas y mensualidades
    // ------------------------------------------------------------------

    private UbicacionInventario ubicacion(TipoUbicacion tipo)
    {
        for (UbicacionInventario ubicacion : club.getUbicaciones())
        {
            if (ubicacion.getTipo() == tipo)
            {
                return ubicacion;
            }
        }
        return null;
    }

    private Producto producto(String codigo)
    {
        for (Producto producto : club.getProductos())
        {
            if (producto.getCodigo().equals(codigo))
            {
                return producto;
            }
        }
        return null;
    }

    private void ventasYMensualidades()
    {
        Administrador admin = (Administrador) club.buscarUsuario("admin");
        UbicacionInventario tienda = ubicacion(TipoUbicacion.TIENDA);
        UbicacionInventario cafeteria = ubicacion(TipoUbicacion.CAFETERIA);
        try
        {
            club.reabastecer(admin, producto("A-01"), tienda, 60, INICIO.minusDays(1));
            club.reabastecer(admin, producto("A-02"), tienda, 150, INICIO.minusDays(1));
            club.reabastecer(admin, producto("B-01"), cafeteria, 900, INICIO.minusDays(1));
            club.reabastecer(admin, producto("B-02"), cafeteria, 700, INICIO.minusDays(1));
            club.reabastecer(admin, producto("S-01"), cafeteria, 700, INICIO.minusDays(1));
        }
        catch (ReglaDominioException e)
        {
            rechazado(e);
        }

        // Los compradores de la cafetería no tienen reservas, así no choca con la regla de bebida caliente (RN-32)
        String[] compradores = { "jugA3", "jugA4", "jugA5", "jugB3", "jugB4", "jugB5", "ent3", "fis1", "fis2" };
        String[] cafeteriaProductos = { "B-01", "B-02", "S-01" };
        LocalDate dia = INICIO;
        while (!dia.isAfter(FIN))
        {
            // Más movimiento los fines de semana
            int ventasCafeteria = 3 + azar.nextInt(4);
            if (dia.getDayOfWeek().getValue() >= 6)
            {
                ventasCafeteria = ventasCafeteria + 4;
            }
            for (int i = 0; i < ventasCafeteria; i++)
            {
                VentaCafeteria venta = new VentaCafeteria(club.siguienteIdVenta(), dia.atTime(7 + azar.nextInt(13), azar.nextInt(60)),
                        club.buscarUsuario(compradores[azar.nextInt(compradores.length)]));
                venta.setPorcentajePropina(0);
                registrar(venta, producto(cafeteriaProductos[azar.nextInt(3)]), 1 + azar.nextInt(3), cafeteria);
            }
            if (azar.nextInt(3) == 0)
            {
                VentaTienda venta = new VentaTienda(club.siguienteIdVenta(), dia.atTime(10 + azar.nextInt(8), 0),
                        club.buscarUsuario(compradores[azar.nextInt(compradores.length)]));
                String codigo = "A-02";
                if (azar.nextInt(4) == 0)
                {
                    codigo = "A-01";
                }
                registrar(venta, producto(codigo), 1, tienda);
            }
            dia = dia.plusDays(1);
        }

        // Mensualidades de noviembre de los socios, repartidas en los primeros días del mes
        String[] socios = { "sofia", "valentina", "mateo", "andres" };
        for (int i = 0; i < socios.length; i++)
        {
            club.agregarPago(new PagoMensualidad((Socio) club.buscarUsuario(socios[i]), "2026-11", 150000, LocalDate.of(2026, 11, 2 + i)));
        }
        for (int i = 1; i <= 12; i++)
        {
            Socio jugador = (Socio) club.buscarUsuario("jugA" + i);
            club.agregarPago(new PagoMensualidad(jugador, "2026-11", 120000, LocalDate.of(2026, 11, 20 + (i % 5))));
        }
    }

    private void registrar(Venta venta, Producto producto, int cantidad, UbicacionInventario ubicacion)
    {
        try
        {
            venta.agregarLinea(producto, cantidad);
            club.registrarVenta(venta, ubicacion, 0);
        }
        catch (ReglaDominioException e)
        {
            rechazado(e);
        }
    }
}
