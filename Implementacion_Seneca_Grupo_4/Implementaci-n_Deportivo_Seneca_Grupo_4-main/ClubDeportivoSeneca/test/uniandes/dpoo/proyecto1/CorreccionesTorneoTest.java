package uniandes.dpoo.proyecto1;

import static org.junit.jupiter.api.Assertions.*;
import java.io.File;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import uniandes.dpoo.proyecto1.administracion.Club;
import uniandes.dpoo.proyecto1.conjunto.Equipo;
import uniandes.dpoo.proyecto1.excepciones.ReglaDominioException;
import uniandes.dpoo.proyecto1.excepciones.InscripcionRechazadaException;
import uniandes.dpoo.proyecto1.individuales.Modalidad;
import uniandes.dpoo.proyecto1.individuales.Nivel;
import uniandes.dpoo.proyecto1.persistencia.PersistenciaClub;
import uniandes.dpoo.proyecto1.torneos.*;
import uniandes.dpoo.proyecto1.usuarios.*;

/**
 * Comprueba RF-A-13 y RF-S-15: fechas de creación y jugadores activos.
 * Reglas: RN-35, RN-40, RN-50.
 */
public class CorreccionesTorneoTest
{
    private Club club;
    private Administrador administrador;
    private PerfilJugador andres;
    private PerfilJugador sofia;
    private LocalDate hoy;

    @BeforeEach
    public void preparar() throws Exception
    {
        club = new PersistenciaClub().cargar(new File("datos/club_ejemplo.txt"));
        administrador = (Administrador) club.buscarUsuario("admin");
        andres = club.buscarUsuario("andres").getPerfilJugador();
        club.buscarUsuario("sofia").crearPerfilJugador();
        sofia = club.buscarUsuario("sofia").getPerfilJugador();
        hoy = LocalDate.of(2026, 11, 12);
    }

    private TorneoIndividual individual(LocalDate fecha, LocalDate limite, Modalidad modalidad) throws ReglaDominioException
    {
        return club.crearTorneoIndividual(administrador, "Prueba", fecha, 4, limite,
                new PremiacionRecreativa(0.15), club.getDisciplinas().get(0), Nivel.INTERMEDIO, modalidad, hoy);
    }

    private TorneoConjunto conjunto(LocalDate fecha, LocalDate limite) throws ReglaDominioException
    {
        Equipo equipo = club.getEquipos().get(0);
        return club.crearTorneoConjunto(administrador, "Prueba", fecha, 4, limite,
                new PremiacionRecreativa(0.15), equipo.getDeporte(), equipo.getCategoria(), hoy);
    }

    private void revisarRechazoPareja(boolean bajaUsuario) throws Exception
    {
        TorneoIndividual torneo = individual(hoy, hoy, Modalidad.DOBLES);
        if (bajaUsuario)
        {
            sofia.getUsuario().setActivo(false);
        }
        else
        {
            sofia.setActivo(false);
        }
        try
        {
            torneo.inscribirPareja(new Pareja(andres, sofia), hoy);
            fail("Debía rechazar la pareja");
        }
        catch (InscripcionRechazadaException e)
        {
            assertEquals("RN-35", e.getRegla());
            assertEquals("[RN-35] Sofia Herrera no esta activo como jugador", e.getMessage());
        }
        assertTrue(torneo.getInscripciones().isEmpty());
    }

    @Test
    public void parejaConPerfilInactivo() throws Exception
    {
        revisarRechazoPareja(false);
    }

    @Test
    public void parejaConUsuarioInactivo() throws Exception
    {
        revisarRechazoPareja(true);
    }

    private void revisarRechazoEquipo(boolean bajaUsuario) throws Exception
    {
        TorneoConjunto torneo = conjunto(hoy, hoy);
        Equipo equipo = club.getEquipos().get(0);
        PerfilJugador jugador = equipo.getJugadores().get(1);
        if (bajaUsuario)
        {
            jugador.getUsuario().setActivo(false);
        }
        else
        {
            jugador.setActivo(false);
        }
        try
        {
            torneo.inscribirEquipo(equipo, equipo.getJugadores().get(0), hoy);
            fail("Debía rechazar el equipo");
        }
        catch (InscripcionRechazadaException e)
        {
            assertEquals("RN-35", e.getRegla());
            assertEquals("[RN-35] " + jugador.getNombre() + " no esta activo como jugador", e.getMessage());
        }
        assertTrue(torneo.getInscripciones().isEmpty());
    }

    @Test
    public void equipoConPerfilInactivo() throws Exception
    {
        revisarRechazoEquipo(false);
    }

    @Test
    public void equipoConUsuarioInactivo() throws Exception
    {
        revisarRechazoEquipo(true);
    }

    @Test
    public void parejaActivaSeInscribe() throws Exception
    {
        TorneoIndividual torneo = individual(hoy, hoy, Modalidad.DOBLES);
        torneo.inscribirPareja(new Pareja(andres, sofia), hoy);
        assertEquals(1, torneo.getInscripciones().size());
    }

    @Test
    public void equipoActivoSeInscribe() throws Exception
    {
        TorneoConjunto torneo = conjunto(hoy, hoy);
        Equipo equipo = club.getEquipos().get(0);
        torneo.inscribirEquipo(equipo, equipo.getJugadores().get(0), hoy);
        assertEquals(1, torneo.getInscripciones().size());
    }

    private void revisarFecha(boolean esConjunto, boolean limitePasado) throws Exception
    {
        LocalDate fecha = hoy;
        LocalDate limite = hoy.minusDays(1);
        if (!limitePasado)
        {
            fecha = hoy.minusDays(1);
        }
        try
        {
            if (esConjunto)
            {
                conjunto(fecha, limite);
            }
            else
            {
                individual(fecha, limite, Modalidad.SENCILLOS);
            }
            fail("Debía rechazar la fecha pasada");
        }
        catch (ReglaDominioException e)
        {
            assertEquals(limitePasado ? "RN-40" : "RN-50", e.getRegla());
            assertTrue(e.getMessage().contains(limitePasado ? "La fecha limite de preferenciales ya paso" : "La fecha del torneo ya paso"));
        }
        assertTrue(club.getTorneos().isEmpty());
    }

    @Test
    public void individualDeAyerSeRechaza() throws Exception
    {
        revisarFecha(false, false);
    }

    @Test
    public void conjuntoDeAyerSeRechaza() throws Exception
    {
        revisarFecha(true, false);
    }

    @Test
    public void individualConLimitePasadoSeRechaza() throws Exception
    {
        revisarFecha(false, true);
    }

    @Test
    public void conjuntoConLimitePasadoSeRechaza() throws Exception
    {
        revisarFecha(true, true);
    }

    @Test
    public void individualDeHoySeCrea() throws Exception
    {
        assertEquals(EstadoTorneo.INSCRIPCIONES, individual(hoy, hoy, Modalidad.SENCILLOS).getEstado());
        assertEquals(1, club.getTorneos().size());
    }

    @Test
    public void conjuntoDeHoySeCrea() throws Exception
    {
        assertEquals(EstadoTorneo.INSCRIPCIONES, conjunto(hoy, hoy).getEstado());
        assertEquals(1, club.getTorneos().size());
    }
}
