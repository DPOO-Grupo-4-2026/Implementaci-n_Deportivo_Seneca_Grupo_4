package uniandes.dpoo.proyecto1;

import static org.junit.jupiter.api.Assertions.*;
import java.io.File;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import uniandes.dpoo.proyecto1.administracion.Club;
import uniandes.dpoo.proyecto1.administracion.GeneradorReportes;
import uniandes.dpoo.proyecto1.conjunto.Equipo;
import uniandes.dpoo.proyecto1.excepciones.AccionNoPermitidaException;
import uniandes.dpoo.proyecto1.excepciones.InscripcionRechazadaException;
import uniandes.dpoo.proyecto1.individuales.AjusteRanking;
import uniandes.dpoo.proyecto1.individuales.DisciplinaIndividual;
import uniandes.dpoo.proyecto1.individuales.InscripcionDisciplina;
import uniandes.dpoo.proyecto1.individuales.Modalidad;
import uniandes.dpoo.proyecto1.individuales.Nivel;
import uniandes.dpoo.proyecto1.persistencia.PersistenciaClub;
import uniandes.dpoo.proyecto1.persistencia.PersistenciaTorneos;
import uniandes.dpoo.proyecto1.tienda.PagoMensualidad;
import uniandes.dpoo.proyecto1.tienda.Venta;
import uniandes.dpoo.proyecto1.torneos.Pareja;
import uniandes.dpoo.proyecto1.torneos.PremiacionRecreativa;
import uniandes.dpoo.proyecto1.torneos.TorneoConjunto;
import uniandes.dpoo.proyecto1.torneos.TorneoIndividual;
import uniandes.dpoo.proyecto1.usuarios.Administrador;
import uniandes.dpoo.proyecto1.usuarios.Empleado;
import uniandes.dpoo.proyecto1.usuarios.Invitado;
import uniandes.dpoo.proyecto1.usuarios.PerfilJugador;
import uniandes.dpoo.proyecto1.usuarios.Usuario;

/**
 * Pruebas de dominio para el Proyecto 3: autenticación de todos los roles (incluidos los invitados),
 * inscripciones y retiros de torneos, restricciones de empleados, persistencia, reinicio del club y los datos
 * que alimentan las cuatro gráficas. No prueban Swing: prueban las reglas y consultas que la interfaz usa.
 * Reglas: RN-01, RN-35, RN-39, RN-40, RN-44, RN-46, RN-48.
 */
public class PruebasIntegralesTest
{
    private static final File EJEMPLO = new File("datos/club_ejemplo.txt");
    private static final File PRUEBAS = new File("datos/club_pruebas.txt");

    private Club club;
    private Administrador administrador;
    private LocalDate hoy;

    @BeforeEach
    public void preparar() throws Exception
    {
        club = new PersistenciaClub().cargar(EJEMPLO);
        administrador = (Administrador) club.buscarUsuario("admin");
        hoy = LocalDate.of(2026, 11, 12);
    }

    private TorneoIndividual individual(LocalDate fecha, Modalidad modalidad) throws Exception
    {
        return club.crearTorneoIndividual(administrador, "Prueba", fecha, 4, fecha, new PremiacionRecreativa(0.15),
                club.getDisciplinas().get(0), Nivel.INTERMEDIO, modalidad, hoy);
    }

    private PerfilJugador perfilDe(String login) throws Exception
    {
        Usuario usuario = club.buscarUsuario(login);
        if (usuario.getPerfilJugador() == null)
        {
            usuario.crearPerfilJugador();
        }
        return usuario.getPerfilJugador();
    }

    // ------------------------------------------------------------------
    // Autenticación
    // ------------------------------------------------------------------

    @Test
    public void autenticaTodosLosRoles() throws Exception
    {
        assertEquals("Administrador", club.autenticar("admin", "admin123").getRol());
        assertEquals("Socio", club.autenticar("sofia", "sofia123").getRol());
        assertEquals("Entrenador", club.autenticar("ent1", "ent123").getRol());
        assertEquals("Fisioterapeuta", club.autenticar("fis1", "fis123").getRol());
    }

    @Test
    public void autenticaInvitadosConSuClase() throws Exception
    {
        Usuario estudiante = club.autenticar("est1", "est123");
        Usuario externo = club.autenticar("ext1", "ext123");
        assertTrue(estudiante instanceof Invitado);
        assertTrue(externo instanceof Invitado);
        assertEquals("Estudiante", estudiante.getRol());
        assertEquals("Externo", externo.getRol());
        // Un invitado no es empleado: antes la ventana lo convertía a Empleado y se caía
        assertFalse(estudiante instanceof Empleado);
        assertFalse(externo instanceof Empleado);
    }

    @Test
    public void rechazaClaveIncorrectaUsuarioInexistenteEInactivo() throws Exception
    {
        try
        {
            club.autenticar("sofia", "mala");
            fail("Debía rechazar la clave");
        }
        catch (AccionNoPermitidaException e)
        {
            assertEquals("RN-01", e.getRegla());
        }
        try
        {
            club.autenticar("nadie", "x");
            fail("Debía rechazar el login");
        }
        catch (AccionNoPermitidaException e)
        {
            assertEquals("RN-01", e.getRegla());
        }
        club.buscarUsuario("est1").setActivo(false);
        try
        {
            club.autenticar("est1", "est123");
            fail("Debía rechazar al inactivo");
        }
        catch (AccionNoPermitidaException e)
        {
            assertEquals("RN-01", e.getRegla());
        }
    }

    // ------------------------------------------------------------------
    // Inscripciones y retiros de torneos
    // ------------------------------------------------------------------

    @Test
    public void invitadoSeInscribeYSeRetira() throws Exception
    {
        TorneoIndividual torneo = individual(hoy, Modalidad.SENCILLOS);
        PerfilJugador perfil = perfilDe("est1");
        torneo.inscribirJugador(perfil, hoy);
        assertEquals(1, torneo.getInscripciones().size());
        torneo.retirar(perfil);
        assertTrue(torneo.getInscripciones().isEmpty());
    }

    @Test
    public void noSePuedeInscribirDosVecesNiRetirarseSinEstarInscrito() throws Exception
    {
        TorneoIndividual torneo = individual(hoy, Modalidad.SENCILLOS);
        PerfilJugador perfil = perfilDe("sofia");
        try
        {
            torneo.retirar(perfil);
            fail("No estaba inscrita");
        }
        catch (InscripcionRechazadaException e)
        {
            assertEquals("RN-39", e.getRegla());
        }
        torneo.inscribirJugador(perfil, hoy);
        try
        {
            torneo.inscribirJugador(perfil, hoy);
            fail("Ya estaba inscrita");
        }
        catch (InscripcionRechazadaException e)
        {
            assertEquals("RN-46", e.getRegla());
        }
        assertEquals(1, torneo.getInscripciones().size());
    }

    @Test
    public void parejaConsigoMismoSeRechaza() throws Exception
    {
        TorneoIndividual torneo = individual(hoy, Modalidad.DOBLES);
        PerfilJugador sofia = perfilDe("sofia");
        try
        {
            torneo.inscribirPareja(new Pareja(sofia, sofia), hoy);
            fail("Una pareja son dos jugadores distintos");
        }
        catch (InscripcionRechazadaException e)
        {
            assertEquals("RN-46", e.getRegla());
        }
        assertTrue(torneo.getInscripciones().isEmpty());
    }

    @Test
    public void retirarUnoDeLaParejaLiberaTodoElCupo() throws Exception
    {
        TorneoIndividual torneo = individual(hoy, Modalidad.DOBLES);
        PerfilJugador sofia = perfilDe("sofia");
        PerfilJugador andres = perfilDe("andres");
        torneo.inscribirPareja(new Pareja(sofia, andres), hoy);
        torneo.retirar(andres);
        assertTrue(torneo.getInscripciones().isEmpty());
        assertNull(torneo.buscarInscripcionDeJugador(sofia));
    }

    @Test
    public void parejaNoPuedeRepetirJugadorYaInscrito() throws Exception
    {
        TorneoIndividual torneo = individual(hoy, Modalidad.DOBLES);
        PerfilJugador sofia = perfilDe("sofia");
        torneo.inscribirPareja(new Pareja(sofia, perfilDe("andres")), hoy);
        try
        {
            torneo.inscribirPareja(new Pareja(sofia, perfilDe("mateo")), hoy);
            fail("Sofia ya estaba inscrita");
        }
        catch (InscripcionRechazadaException e)
        {
            assertEquals("RN-46", e.getRegla());
        }
    }

    @Test
    public void retirarEquipoLiberaTodoElEquipo() throws Exception
    {
        Equipo equipo = club.getEquipos().get(0);
        TorneoConjunto torneo = club.crearTorneoConjunto(administrador, "Conjunto", hoy, 4, hoy,
                new PremiacionRecreativa(0.15), equipo.getDeporte(), equipo.getCategoria(), hoy);
        PerfilJugador capitan = equipo.getJugadores().get(0);
        torneo.inscribirEquipo(equipo, capitan, hoy);
        assertEquals(1, torneo.getInscripciones().size());
        torneo.retirar(equipo.getJugadores().get(1));
        assertTrue(torneo.getInscripciones().isEmpty());
    }

    @Test
    public void empleadoDeTurnoNoPuedeInscribirse() throws Exception
    {
        Empleado entrenador = (Empleado) club.buscarUsuario("ent1");
        LocalDate diaDeTurno = null;
        LocalDate diaLibre = null;
        for (int i = 1; i <= 14; i++)
        {
            LocalDate fecha = hoy.plusDays(i);
            if (entrenador.estaDeTurno(fecha) && diaDeTurno == null)
            {
                diaDeTurno = fecha;
            }
            if (!entrenador.estaDeTurno(fecha) && diaLibre == null)
            {
                diaLibre = fecha;
            }
        }
        assertNotNull(diaDeTurno);
        PerfilJugador perfil = perfilDe("ent1");
        TorneoIndividual deTurno = individual(diaDeTurno, Modalidad.SENCILLOS);
        try
        {
            deTurno.inscribirJugador(perfil, hoy);
            fail("Está de turno ese día");
        }
        catch (InscripcionRechazadaException e)
        {
            assertEquals("RN-44", e.getRegla());
        }
        if (diaLibre != null)
        {
            TorneoIndividual libre = individual(diaLibre, Modalidad.SENCILLOS);
            libre.inscribirJugador(perfil, hoy);
            assertEquals(1, libre.getInscripciones().size());
        }
    }

    // ------------------------------------------------------------------
    // Persistencia y reinicio
    // ------------------------------------------------------------------

    @Test
    public void guardarYCargarConservaUsuariosEInvitados() throws Exception
    {
        File temporal = File.createTempFile("club", ".txt");
        temporal.deleteOnExit();
        new PersistenciaClub().guardar(club, temporal);
        Club recargado = new PersistenciaClub().cargar(temporal);
        assertEquals(club.getUsuarios().size(), recargado.getUsuarios().size());
        assertTrue(recargado.buscarUsuario("est1") instanceof Invitado);
        assertTrue(((Invitado) recargado.buscarUsuario("est1")).isEstudiante());
        assertFalse(((Invitado) recargado.buscarUsuario("ext1")).isEstudiante());
        assertEquals(club.getEquipos().size(), recargado.getEquipos().size());
    }

    @Test
    public void guardarYCargarTorneosConInscripciones() throws Exception
    {
        TorneoIndividual torneo = individual(hoy, Modalidad.SENCILLOS);
        torneo.inscribirJugador(perfilDe("sofia"), hoy);
        File datos = File.createTempFile("club", ".txt");
        File torneos = File.createTempFile("torneos", ".txt");
        datos.deleteOnExit();
        torneos.deleteOnExit();
        new PersistenciaClub().guardar(club, datos);
        new PersistenciaTorneos().guardar(club, torneos);

        Club recargado = new PersistenciaClub().cargar(datos);
        new PersistenciaTorneos().cargar(recargado, torneos);
        assertEquals(1, recargado.getTorneos().size());
        assertEquals(1, recargado.getTorneos().get(0).getInscripciones().size());
        assertEquals("Prueba", recargado.getTorneos().get(0).getNombre());
    }

    @Test
    public void reiniciarElClubNoConservaTorneosNiReferenciasViejas() throws Exception
    {
        Club conPruebas = new PersistenciaClub().cargar(PRUEBAS);
        Administrador admin = (Administrador) conPruebas.buscarUsuario("admin");
        Equipo equipo = conPruebas.getEquipos().get(0);
        conPruebas.crearTorneoConjunto(admin, "Viejo", hoy, 4, hoy, new PremiacionRecreativa(0.15),
                equipo.getDeporte(), equipo.getCategoria(), hoy);
        assertEquals(1, conPruebas.getTorneos().size());

        // Reiniciar es cargar el archivo de nuevo: el club resultante es otro objeto y está limpio
        Club nuevo = new PersistenciaClub().cargar(EJEMPLO);
        assertNotSame(conPruebas, nuevo);
        assertTrue(nuevo.getTorneos().isEmpty());
        assertNotSame(conPruebas.buscarUsuario("sofia"), nuevo.buscarUsuario("sofia"));
        for (Usuario usuario : nuevo.getUsuarios())
        {
            assertTrue(usuario.getBonos().isEmpty());
        }
    }

    // ------------------------------------------------------------------
    // Datos de las gráficas
    // ------------------------------------------------------------------

    @Test
    public void pastelCuentaCadaPartidoUnaVezYFiltraPorTipo() throws Exception
    {
        Club datos = new PersistenciaClub().cargar(PRUEBAS);
        GeneradorReportes reportes = new GeneradorReportes(datos);
        boolean algunoConPartidos = false;
        for (Equipo equipo : datos.getEquipos())
        {
            Map<String, Integer> todos = reportes.contarResultadosDeEquipo(equipo, "Todos");
            Map<String, Integer> internos = reportes.contarResultadosDeEquipo(equipo, "Internos");
            Map<String, Integer> competencias = reportes.contarResultadosDeEquipo(equipo, "Competencias");
            for (String clave : todos.keySet())
            {
                assertEquals(todos.get(clave).intValue(), internos.get(clave) + competencias.get(clave));
            }
            int total = todos.get("Victorias") + todos.get("Derrotas") + todos.get("Empates");
            assertEquals(reportes.resultadosDeEquipo(equipo).size(), total);
            if (total > 0)
            {
                algunoConPartidos = true;
            }
        }
        assertTrue(algunoConPartidos);
    }

    @Test
    public void pastelDeEquipoSinPartidosEstaEnCero() throws Exception
    {
        GeneradorReportes reportes = new GeneradorReportes(club);
        Equipo equipo = club.getEquipos().get(0);
        Map<String, Integer> conteo = reportes.contarResultadosDeEquipo(equipo, "Todos");
        assertEquals(0, conteo.get("Victorias").intValue() + conteo.get("Derrotas") + conteo.get("Empates"));
    }

    @Test
    public void ingresosSinImpuestosCoincidenConLosMovimientos() throws Exception
    {
        Club datos = new PersistenciaClub().cargar(PRUEBAS);
        GeneradorReportes reportes = new GeneradorReportes(datos);
        LocalDate hasta = reportes.fechaUltimaVenta();
        LocalDate desde = hasta.minusDays(4); // cinco días consecutivos

        double tienda = 0;
        double cafeteria = 0;
        for (Venta venta : datos.getVentas())
        {
            LocalDate dia = venta.getFecha().toLocalDate();
            if (venta.isCerrada() && !dia.isBefore(desde) && !dia.isAfter(hasta))
            {
                double neto = venta.getTotal() - venta.getTotalImpuestos();
                if (venta.getRubro().equals("Tienda"))
                {
                    tienda += neto;
                }
                else
                {
                    cafeteria += neto;
                }
            }
        }
        double mensualidades = 0;
        for (PagoMensualidad pago : datos.getPagos())
        {
            if (!pago.getFecha().isBefore(desde) && !pago.getFecha().isAfter(hasta))
            {
                mensualidades += pago.getMonto();
            }
        }
        Map<String, Double> ingresos = reportes.ingresosSinImpuestosPorRubro(desde, hasta);
        assertEquals(tienda, ingresos.get("Tienda"), 0.01);
        assertEquals(cafeteria, ingresos.get("Cafeteria"), 0.01);
        assertEquals(mensualidades, ingresos.get("Mensualidades"), 0.01);
    }

    @Test
    public void ingresosSinImpuestosNoSuperanLasVentasConImpuestos() throws Exception
    {
        Club datos = new PersistenciaClub().cargar(PRUEBAS);
        GeneradorReportes reportes = new GeneradorReportes(datos);
        LocalDate hasta = reportes.fechaUltimaVenta();
        LocalDate desde = hasta.minusDays(30);
        Map<String, Double> brutos = reportes.ventasPorRubro(desde, hasta);
        Map<String, Double> netos = reportes.ingresosSinImpuestosPorRubro(desde, hasta);
        assertTrue(netos.get("Tienda") <= brutos.get("Tienda") + 0.01);
        assertTrue(netos.get("Cafeteria") <= brutos.get("Cafeteria") + 0.01);
    }

    @Test
    public void ingresosEnFechasSinMovimientoSonCero() throws Exception
    {
        GeneradorReportes reportes = new GeneradorReportes(club);
        Map<String, Double> ingresos = reportes.ingresosSinImpuestosPorRubro(LocalDate.of(2000, 1, 1), LocalDate.of(2000, 1, 5));
        assertEquals(0.0, ingresos.get("Tienda"), 0.0);
        assertEquals(0.0, ingresos.get("Cafeteria"), 0.0);
        assertEquals(0.0, ingresos.get("Mensualidades"), 0.0);
    }

    @Test
    public void rankingPorPeriodoEsSubconjuntoDelHistorial() throws Exception
    {
        Club datos = new PersistenciaClub().cargar(PRUEBAS);
        GeneradorReportes reportes = new GeneradorReportes(datos);
        boolean alguno = false;
        for (DisciplinaIndividual disciplina : datos.getDisciplinas())
        {
            for (InscripcionDisciplina inscripcion : disciplina.getInscripciones())
            {
                List<AjusteRanking> todos = reportes.evolucionDeRanking(inscripcion);
                List<AjusteRanking> todoElPeriodo = reportes.evolucionDeRanking(inscripcion, LocalDate.of(2000, 1, 1), LocalDate.of(2100, 1, 1));
                assertEquals(todos.size(), todoElPeriodo.size());
                List<AjusteRanking> sinPeriodo = reportes.evolucionDeRanking(inscripcion, LocalDate.of(2000, 1, 1), LocalDate.of(2000, 1, 2));
                assertTrue(sinPeriodo.isEmpty());
                if (!todos.isEmpty())
                {
                    alguno = true;
                }
            }
        }
        assertTrue(alguno);
    }

    @Test
    public void mapaDeOcupacionTieneSieteDiasYSinDatosEstaEnCero() throws Exception
    {
        Club datos = new PersistenciaClub().cargar(PRUEBAS);
        GeneradorReportes reportes = new GeneradorReportes(datos);
        int[][] vacio = reportes.ocupacionPorDiaYHora(LocalDate.of(2000, 1, 1), LocalDate.of(2000, 1, 31), null);
        assertEquals(7, vacio.length);
        for (int[] dia : vacio)
        {
            for (int valor : dia)
            {
                assertEquals(0, valor);
            }
        }
        int[][] todo = reportes.ocupacionPorDiaYHora(LocalDate.of(2000, 1, 1), LocalDate.of(2100, 1, 1), null);
        int suma = 0;
        for (int[] dia : todo)
        {
            for (int valor : dia)
            {
                assertTrue(valor >= 0);
                suma += valor;
            }
        }
        assertTrue(suma > 0);
    }

    @Test
    public void ocupacionDeUnaDisciplinaNoSuperaLaDeTodas() throws Exception
    {
        Club datos = new PersistenciaClub().cargar(PRUEBAS);
        GeneradorReportes reportes = new GeneradorReportes(datos);
        LocalDate desde = LocalDate.of(2000, 1, 1);
        LocalDate hasta = LocalDate.of(2100, 1, 1);
        int[][] todas = reportes.ocupacionPorDiaYHora(desde, hasta, null);
        int[][] una = reportes.ocupacionPorDiaYHora(desde, hasta, datos.getDisciplinas().get(0));
        for (int d = 0; d < 7; d++)
        {
            for (int h = 0; h < todas[d].length; h++)
            {
                assertTrue(una[d][h] <= todas[d][h]);
            }
        }
    }
}
