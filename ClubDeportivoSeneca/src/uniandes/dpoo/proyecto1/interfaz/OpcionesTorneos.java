package uniandes.dpoo.proyecto1.interfaz;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import uniandes.dpoo.proyecto1.administracion.Club;
import uniandes.dpoo.proyecto1.conjunto.Categoria;
import uniandes.dpoo.proyecto1.conjunto.DeporteConjunto;
import uniandes.dpoo.proyecto1.conjunto.Equipo;
import uniandes.dpoo.proyecto1.conjunto.InscripcionEquipo;
import uniandes.dpoo.proyecto1.excepciones.ReglaDominioException;
import uniandes.dpoo.proyecto1.individuales.DisciplinaIndividual;
import uniandes.dpoo.proyecto1.individuales.Modalidad;
import uniandes.dpoo.proyecto1.individuales.Nivel;
import uniandes.dpoo.proyecto1.tienda.BonoDescuento;
import uniandes.dpoo.proyecto1.torneos.Encuentro;
import uniandes.dpoo.proyecto1.torneos.EstadoTorneo;
import uniandes.dpoo.proyecto1.torneos.InscripcionTorneo;
import uniandes.dpoo.proyecto1.torneos.Pareja;
import uniandes.dpoo.proyecto1.torneos.Participante;
import uniandes.dpoo.proyecto1.torneos.Premiacion;
import uniandes.dpoo.proyecto1.torneos.PremiacionCompetitiva;
import uniandes.dpoo.proyecto1.torneos.PremiacionRecreativa;
import uniandes.dpoo.proyecto1.torneos.Torneo;
import uniandes.dpoo.proyecto1.torneos.TorneoConjunto;
import uniandes.dpoo.proyecto1.torneos.TorneoIndividual;
import uniandes.dpoo.proyecto1.usuarios.Administrador;
import uniandes.dpoo.proyecto1.usuarios.Empleado;
import uniandes.dpoo.proyecto1.usuarios.PerfilJugador;
import uniandes.dpoo.proyecto1.usuarios.Usuario;

/**
 * Todo lo de torneos internos en la consola. Cada menú (socio, invitado, empleado, administrador) abre aquí su
 * submenú de torneos, así los menús que ya existían solo cambian en una línea.
 *
 * Como el resto de la consola, aquí no se revisan reglas: se piden los datos, se le pide la operación al
 * modelo y, si el modelo la rechaza, se muestra el mensaje con el número de la regla. Lo único que revisa la
 * consola es el formato de lo que se escribe (por ejemplo, que un nombre no esté vacío).
 */
public class OpcionesTorneos
{
    // ------------------------------------------------------------------
    // Submenús
    // ------------------------------------------------------------------

    /**
     * Submenú para socios e invitados.
     */
    public static void menuJugador(Club club, Usuario usuario)
    {
        boolean seguir = true;
        while (seguir)
        {
            Entrada.subtitulo("Torneos internos");
            int opcion = Entrada.menu(new String[] {
                "Ver torneos                              (RF-S-17)",
                "Ver el historial de un torneo            (RF-S-17)",
                "Inscribirme a un torneo                  (RF-S-15)",
                "Retirarme de un torneo                   (RF-S-16)",
                "Ver mis bonos                            (RF-S-18)" }, "Volver");

            switch (opcion)
            {
                case 1: verTorneos(club); break;
                case 2: verHistorial(club); break;
                case 3: inscribirse(club, usuario); break;
                case 4: retirarse(club, usuario); break;
                case 5: verBonos(usuario); break;
                default: seguir = false;
            }
        }
    }

    /**
     * Submenú para entrenadores y fisioterapeutas: solo pueden jugar torneos individuales.
     */
    public static void menuEmpleado(Club club, Empleado empleado)
    {
        boolean seguir = true;
        while (seguir)
        {
            Entrada.subtitulo("Torneos internos");
            int opcion = Entrada.menu(new String[] {
                "Ver torneos                              (RF-S-17)",
                "Ver el historial de un torneo            (RF-S-17)",
                "Inscribirme a un torneo individual       (RF-E-13)",
                "Retirarme de un torneo                   (RF-S-16)",
                "Ver mis bonos                            (RF-S-18)" }, "Volver");

            switch (opcion)
            {
                case 1: verTorneos(club); break;
                case 2: verHistorial(club); break;
                case 3: inscribirse(club, empleado); break;
                case 4: retirarse(club, empleado); break;
                case 5: verBonos(empleado); break;
                default: seguir = false;
            }
        }
    }

    /**
     * Submenú del administrador.
     */
    public static void menuAdministrador(Club club, Administrador administrador)
    {
        boolean seguir = true;
        while (seguir)
        {
            Entrada.subtitulo("Torneos internos");
            int opcion = Entrada.menu(new String[] {
                "Ver torneos                              (RF-S-17)",
                "Ver el historial de un torneo            (RF-S-17)",
                "Crear un torneo                          (RF-A-13)",
                "Iniciar un torneo                        (RF-A-14)",
                "Registrar el resultado de un encuentro   (RF-A-15)",
                "Registrar un invitado                    (RF-A-16)" }, "Volver");

            switch (opcion)
            {
                case 1: verTorneos(club); break;
                case 2: verHistorial(club); break;
                case 3: crearTorneo(club, administrador); break;
                case 4: iniciarTorneo(club, administrador); break;
                case 5: registrarResultado(club, administrador); break;
                case 6: registrarInvitado(club, administrador); break;
                default: seguir = false;
            }
        }
    }

    // ------------------------------------------------------------------
    // Consultas
    // ------------------------------------------------------------------

    /**
     * Una línea por torneo: nombre, tipo, categoría, fecha, estado e inscritos.
     */
    public static String describirTorneo(Torneo torneo)
    {
        return torneo.getNombre() + " - " + torneo.getPremiacion().getTipo() + " - " + torneo.describirCategoria()
                + " - " + torneo.getFecha() + " - " + Entrada.bonito(torneo.getEstado())
                + " (" + torneo.getInscripciones().size() + "/" + torneo.getCupos() + ")";
    }

    /**
     * Muestra los torneos del club y devuelve el escogido, o null si la persona vuelve.
     */
    public static Torneo escogerTorneo(Club club, String pregunta)
    {
        List<String> nombres = new ArrayList<String>();
        for (Torneo torneo : club.getTorneos())
        {
            nombres.add(describirTorneo(torneo));
        }
        int posicion = Entrada.escoger(pregunta, nombres);
        if (posicion < 0)
        {
            return null;
        }
        return club.getTorneos().get(posicion);
    }

    /**
     * Igual que escogerTorneo, pero solo muestra los torneos que están en ese estado (por ejemplo, para
     * inscribirse solo tienen sentido los que están en inscripciones).
     */
    public static Torneo escogerTorneo(Club club, String pregunta, EstadoTorneo estado)
    {
        List<Torneo> torneos = club.consultarTorneos(estado);
        List<String> nombres = new ArrayList<String>();
        for (Torneo torneo : torneos)
        {
            nombres.add(describirTorneo(torneo));
        }
        int posicion = Entrada.escoger(pregunta, nombres);
        if (posicion < 0)
        {
            return null;
        }
        return torneos.get(posicion);
    }

    /**
     * Una línea por encuentro: quién contra quién y, si ya se jugó, quién ganó.
     */
    public static String describirEncuentro(Encuentro encuentro)
    {
        String nombre1 = encuentro.getParticipante1().getNombre();
        if (encuentro.esPaseDirecto())
        {
            return nombre1 + " pasa directo";
        }
        String texto = nombre1 + " vs " + encuentro.getParticipante2().getNombre();
        if (encuentro.estaJugado())
        {
            return texto + "  ->  gana " + encuentro.getGanador().getNombre();
        }
        return texto + "  (por jugar)";
    }

    /**
     * RF-S-17 - Consultar torneos
     */
    private static void verTorneos(Club club)
    {
        Entrada.subtitulo("Torneos del club");
        if (club.getTorneos().isEmpty())
        {
            Entrada.linea("Todavia no hay torneos.");
        }
        for (Torneo torneo : club.getTorneos())
        {
            Entrada.linea(describirTorneo(torneo));
        }
        Entrada.pausa();
    }

    /**
     * RF-S-17 - Consultar el historial de un torneo: encuentros por ronda, participantes y posiciones.
     */
    private static void verHistorial(Club club)
    {
        Torneo torneo = escogerTorneo(club, "De cual torneo quiere ver el historial?");
        if (torneo == null)
        {
            return;
        }
        Entrada.subtitulo(torneo.getNombre());
        Entrada.linea(describirTorneo(torneo));
        Entrada.linea("Cupos preferenciales: " + torneo.contarCuposPreferenciales() + " (hasta el " + torneo.getFechaLimitePreferencial() + ")");
        Entrada.linea("Recaudado: " + Entrada.pesos(torneo.calcularTotalRecaudado()));

        Entrada.subtitulo("Participantes");
        if (torneo.getInscripciones().isEmpty())
        {
            Entrada.linea("Nadie se ha inscrito todavia.");
        }
        for (InscripcionTorneo inscripcion : torneo.getInscripciones())
        {
            Participante participante = inscripcion.getParticipante();
            String texto = participante.getNombre() + " - inscrito el " + inscripcion.getFecha();
            if (inscripcion.isPreferencial())
            {
                texto = texto + " (cupo preferencial)";
            }
            if (torneo.getEstado() != EstadoTorneo.INSCRIPCIONES)
            {
                texto = texto + " - llego a la ronda " + torneo.getCuadro().consultarRondaAlcanzada(participante);
            }
            Entrada.linea(texto);
        }

        for (int ronda = 1; ronda <= torneo.getCuadro().getRondaActual(); ronda++)
        {
            Entrada.subtitulo("Ronda " + ronda);
            for (Encuentro encuentro : torneo.getCuadro().consultarEncuentros(ronda))
            {
                Entrada.linea(describirEncuentro(encuentro));
            }
        }
        if (torneo.getCampeon() != null)
        {
            Entrada.exito("Campeon: " + torneo.getCampeon().getNombre());
            Entrada.linea(torneo.getDescripcionPremio());
        }
        Entrada.pausa();
    }

    // ------------------------------------------------------------------
    // Jugadores y empleados
    // ------------------------------------------------------------------

    /**
     * RF-E-13 - El empleado escoge entre los torneos individuales en inscripciones.
     * La lista corresponde a RN-44; el modelo revisa las condiciones de inscripción.
     */
    private static Torneo escogerTorneoEmpleado(Club club)
    {
        List<Torneo> torneos = new ArrayList<Torneo>();
        List<String> nombres = new ArrayList<String>();
        for (Torneo torneo : club.consultarTorneos(EstadoTorneo.INSCRIPCIONES))
        {
            if (torneo instanceof TorneoIndividual)
            {
                torneos.add(torneo);
                nombres.add(describirTorneo(torneo));
            }
        }
        int posicion = Entrada.escoger("A cual torneo se quiere inscribir?", nombres);
        if (posicion < 0)
        {
            return null;
        }
        return torneos.get(posicion);
    }

    /**
     * RF-S-15 / RF-E-13 - Inscribirse a un torneo. Según el torneo se inscribe el jugador, una pareja (se
     * pide el login del compañero) o un equipo del que sea miembro.
     */
    private static void inscribirse(Club club, Usuario usuario)
    {
        PerfilJugador perfil = perfilDe(usuario);
        if (perfil == null)
        {
            return;
        }
        Torneo torneo;
        if (usuario instanceof Empleado)
        {
            torneo = escogerTorneoEmpleado(club);
        }
        else
        {
            torneo = escogerTorneo(club, "A cual torneo se quiere inscribir?", EstadoTorneo.INSCRIPCIONES);
        }
        if (torneo == null)
        {
            return;
        }

        try
        {
            InscripcionTorneo inscripcion;
            if (torneo instanceof TorneoConjunto)
            {
                Equipo equipo = escogerEquipo(perfil);
                if (equipo == null)
                {
                    return;
                }
                inscripcion = ((TorneoConjunto) torneo).inscribirEquipo(equipo, perfil, Entrada.hoy());
            }
            else
            {
                TorneoIndividual individual = (TorneoIndividual) torneo;
                if (individual.getModalidad() == Modalidad.DOBLES)
                {
                    Usuario companero = club.buscarUsuario(Entrada.texto("Login de su pareja"));
                    if (companero == null || companero.getPerfilJugador() == null)
                    {
                        Entrada.aviso("No hay un jugador con ese login.");
                        Entrada.pausa();
                        return;
                    }
                    inscripcion = individual.inscribirPareja(new Pareja(perfil, companero.getPerfilJugador()), Entrada.hoy());
                }
                else
                {
                    inscripcion = individual.inscribirJugador(perfil, Entrada.hoy());
                }
            }

            Entrada.exito(inscripcion.getParticipante().getNombre() + " quedo inscrito en " + torneo.getNombre() + ".");
            if (inscripcion.isPreferencial())
            {
                Entrada.linea("Tomo uno de los cupos preferenciales.");
            }
            if (inscripcion.getMontoPagado() > 0)
            {
                Entrada.linea("Valor de la inscripcion: " + Entrada.pesos(inscripcion.getMontoPagado()) + " (se paga en la pasarela del club).");
            }
            else
            {
                Entrada.linea("La inscripcion no tiene costo.");
            }
        }
        catch (ReglaDominioException e)
        {
            Entrada.rechazo(e);
        }
        Entrada.pausa();
    }

    /**
     * RF-S-16 - Retirarse de un torneo. Busca la inscripción con Torneo.buscarInscripcionDeJugador.
     */
    private static void retirarse(Club club, Usuario usuario)
    {
        PerfilJugador perfil = perfilDe(usuario);
        if (perfil == null)
        {
            return;
        }
        Torneo torneo = escogerTorneo(club, "De cual torneo se quiere retirar?", EstadoTorneo.INSCRIPCIONES);
        if (torneo == null)
        {
            return;
        }
        if (!Entrada.confirmar("Si juega en pareja o en equipo, se retira todo el cupo. Seguro?"))
        {
            return;
        }
        try
        {
            torneo.retirar(perfil);
            Entrada.exito("Se retiro del torneo " + torneo.getNombre() + ". El cupo quedo libre.");
        }
        catch (ReglaDominioException e)
        {
            Entrada.rechazo(e);
        }
        Entrada.pausa();
    }

    /**
     * RF-S-18 - Ver los bonos disponibles. Se usan al comprar en la tienda o la cafetería.
     */
    private static void verBonos(Usuario usuario)
    {
        Entrada.subtitulo("Mis bonos");
        List<BonoDescuento> bonos = usuario.consultarBonosDisponibles();
        if (bonos.isEmpty())
        {
            Entrada.linea("No tiene bonos disponibles.");
        }
        for (BonoDescuento bono : bonos)
        {
            Entrada.linea(bono.getCodigo() + " - " + Math.round(bono.getPorcentaje() * 100) + "% - ganado en " + bono.getNombreTorneo());
        }
        if (!bonos.isEmpty())
        {
            Entrada.linea("Se usan al pagar en la tienda o la cafeteria (uno por compra, sin otro descuento).");
        }
        Entrada.pausa();
    }

    // ------------------------------------------------------------------
    // Administrador
    // ------------------------------------------------------------------

    /**
     * RF-A-13 - Crear un torneo: conjunto o individual, recreativo o competitivo, cupos y fechas.
     */
    private static void crearTorneo(Club club, Administrador administrador)
    {
        Entrada.subtitulo("Nuevo torneo");
        int tipo = Entrada.menu(new String[] { "De conjunto (equipos)", "Individual (jugadores o parejas)" }, "Volver");
        if (tipo == 0)
        {
            return;
        }
        int clase = Entrada.menu(new String[] { "Recreativo (gratis; el ganador recibe un bono)", "Competitivo (con tarifa; premio en efectivo)" }, "Volver");
        if (clase == 0)
        {
            return;
        }

        String nombreTorneo = Entrada.texto("Nombre del torneo");
        if (nombreTorneo.isEmpty() || nombreTorneo.contains(";"))
        {
            Entrada.aviso("El nombre no puede estar vacio ni tener punto y coma.");
            Entrada.pausa();
            return;
        }
        LocalDate fecha = Entrada.fecha("Fecha del torneo");
        int cupos = Entrada.entero("Cupos", 2, 128);
        LocalDate fechaLimite = Entrada.fecha("Fecha limite de los cupos preferenciales");

        Premiacion premiacion;
        if (clase == 1)
        {
            int porcentaje = Entrada.entero("Porcentaje del bono de descuento", 1, 100);
            premiacion = new PremiacionRecreativa(porcentaje / 100.0);
        }
        else
        {
            int tarifa = Entrada.entero("Tarifa de inscripcion (pesos)", 1, 10000000);
            premiacion = new PremiacionCompetitiva(tarifa);
        }

        try
        {
            Torneo torneo;
            if (tipo == 1)
            {
                DeporteConjunto deporte = escogerDeporte(club);
                Categoria categoria = escogerCategoria(club);
                if (deporte == null || categoria == null)
                {
                    return;
                }
                torneo = club.crearTorneoConjunto(administrador, nombreTorneo, fecha, cupos, fechaLimite, premiacion, deporte, categoria, Entrada.hoy());
            }
            else
            {
                DisciplinaIndividual disciplina = escogerDisciplina(club);
                if (disciplina == null)
                {
                    return;
                }
                int nivel = Entrada.menu(nombresDe(Nivel.values()), "Volver");
                int modalidad = Entrada.menu(nombresDe(Modalidad.values()), "Volver");
                if (nivel == 0 || modalidad == 0)
                {
                    return;
                }
                torneo = club.crearTorneoIndividual(administrador, nombreTorneo, fecha, cupos, fechaLimite, premiacion, disciplina,
                        Nivel.values()[nivel - 1], Modalidad.values()[modalidad - 1], Entrada.hoy());
            }

            Entrada.exito("Torneo creado: " + describirTorneo(torneo));
            Entrada.linea("Cupos preferenciales: " + torneo.contarCuposPreferenciales() + ". Tienen derecho:");
            if (torneo.getPreferentes().isEmpty())
            {
                Entrada.linea("  nadie todavia (no hay ranking en esa categoria)");
            }
            for (Participante preferente : torneo.getPreferentes())
            {
                Entrada.linea("  " + preferente.getNombre());
            }
        }
        catch (ReglaDominioException e)
        {
            Entrada.rechazo(e);
        }
        Entrada.pausa();
    }

    /**
     * RF-A-14 - Iniciar un torneo.
     */
    private static void iniciarTorneo(Club club, Administrador administrador)
    {
        Torneo torneo = escogerTorneo(club, "Cual torneo quiere iniciar?", EstadoTorneo.INSCRIPCIONES);
        if (torneo == null)
        {
            return;
        }
        try
        {
            torneo.iniciar(Entrada.hoy());
            Entrada.exito("El torneo " + torneo.getNombre() + " empezo. Ronda 1:");
            for (Encuentro encuentro : torneo.getCuadro().consultarEncuentros(1))
            {
                Entrada.linea(describirEncuentro(encuentro));
            }
        }
        catch (ReglaDominioException e)
        {
            Entrada.rechazo(e);
        }
        Entrada.pausa();
    }

    /**
     * RF-A-15 - Registrar el resultado de un encuentro de la ronda actual.
     */
    private static void registrarResultado(Club club, Administrador administrador)
    {
        Torneo torneo = escogerTorneo(club, "De cual torneo es el resultado?", EstadoTorneo.EN_CURSO);
        if (torneo == null)
        {
            return;
        }
        int ronda = torneo.getCuadro().getRondaActual();
        List<Encuentro> pendientes = new ArrayList<Encuentro>();
        List<String> nombres = new ArrayList<String>();
        for (Encuentro encuentro : torneo.getCuadro().consultarEncuentros(ronda))
        {
            if (!encuentro.estaJugado())
            {
                pendientes.add(encuentro);
                nombres.add(describirEncuentro(encuentro));
            }
        }
        int posicion = Entrada.escoger("Encuentros pendientes de la ronda " + ronda, nombres);
        if (posicion < 0)
        {
            return;
        }
        Encuentro encuentro = pendientes.get(posicion);
        int gano = Entrada.menu(new String[] { encuentro.getParticipante1().getNombre(), encuentro.getParticipante2().getNombre() }, "Volver");
        if (gano == 0)
        {
            return;
        }
        Participante ganador = encuentro.getParticipante1();
        if (gano == 2)
        {
            ganador = encuentro.getParticipante2();
        }

        try
        {
            torneo.registrarResultado(encuentro, ganador);
            Entrada.exito("Resultado registrado: gana " + ganador.getNombre() + ".");
            if (torneo.getEstado() == EstadoTorneo.FINALIZADO)
            {
                Entrada.exito("Campeon del torneo: " + torneo.getCampeon().getNombre());
                Entrada.linea(torneo.getDescripcionPremio());
            }
            else if (torneo.getCuadro().getRondaActual() > ronda)
            {
                Entrada.linea("La ronda " + ronda + " termino. Ronda " + torneo.getCuadro().getRondaActual() + ":");
                for (Encuentro siguiente : torneo.getCuadro().consultarEncuentros(torneo.getCuadro().getRondaActual()))
                {
                    Entrada.linea(describirEncuentro(siguiente));
                }
            }
        }
        catch (ReglaDominioException e)
        {
            Entrada.rechazo(e);
        }
        Entrada.pausa();
    }

    /**
     * RF-A-16 - Registrar un estudiante o una persona externa.
     */
    private static void registrarInvitado(Club club, Administrador administrador)
    {
        Entrada.subtitulo("Registrar un estudiante o una persona externa");
        String login = Entrada.texto("Login");
        String password = Entrada.texto("Clave");
        String nombreInvitado = Entrada.texto("Nombre completo");
        if (login.isEmpty() || password.isEmpty() || nombreInvitado.isEmpty() || login.contains(";") || nombreInvitado.contains(";"))
        {
            Entrada.aviso("Login, clave y nombre no pueden estar vacios ni tener punto y coma.");
            Entrada.pausa();
            return;
        }
        LocalDate nacimiento = Entrada.fecha("Fecha de nacimiento");
        boolean estudiante = Entrada.confirmar("Es estudiante de la universidad?");
        try
        {
            club.registrarInvitado(administrador, login, password, nombreInvitado, nacimiento, estudiante);
            Entrada.exito(nombreInvitado + " quedo registrado. Entra por la aplicacion de socios y jugadores.");
        }
        catch (ReglaDominioException e)
        {
            Entrada.rechazo(e);
        }
        Entrada.pausa();
    }

    // ------------------------------------------------------------------

    /**
     * Para jugar un torneo hace falta el perfil de jugador. Si el usuario todavía no lo tiene, se le crea
     * (igual que en MenuSocio). Devuelve null si el modelo no lo permite.
     */
    public static PerfilJugador perfilDe(Usuario usuario)
    {
        if (usuario.getPerfilJugador() == null)
        {
            try
            {
                usuario.crearPerfilJugador();
            }
            catch (ReglaDominioException e)
            {
                Entrada.rechazo(e);
                return null;
            }
        }
        return usuario.getPerfilJugador();
    }

    /**
     * Los equipos activos del jugador, para escoger cuál inscribir. Devuelve null si vuelve o no tiene.
     */
    private static Equipo escogerEquipo(PerfilJugador perfil)
    {
        List<InscripcionEquipo> inscripciones = perfil.consultarEquipos();
        List<String> nombres = new ArrayList<String>();
        for (InscripcionEquipo inscripcion : inscripciones)
        {
            nombres.add(inscripcion.getEquipo().getNombre());
        }
        int posicion = Entrada.escoger("Cual de sus equipos quiere inscribir?", nombres);
        if (posicion < 0)
        {
            return null;
        }
        return inscripciones.get(posicion).getEquipo();
    }

    private static DeporteConjunto escogerDeporte(Club club)
    {
        List<String> nombres = new ArrayList<String>();
        for (DeporteConjunto deporte : club.getDeportes())
        {
            nombres.add(deporte.getNombre());
        }
        int posicion = Entrada.escoger("Deporte", nombres);
        if (posicion < 0)
        {
            return null;
        }
        return club.getDeportes().get(posicion);
    }

    private static Categoria escogerCategoria(Club club)
    {
        List<String> nombres = new ArrayList<String>();
        for (Categoria categoria : club.getCategorias())
        {
            nombres.add(categoria.getNombre());
        }
        int posicion = Entrada.escoger("Categoria", nombres);
        if (posicion < 0)
        {
            return null;
        }
        return club.getCategorias().get(posicion);
    }

    private static DisciplinaIndividual escogerDisciplina(Club club)
    {
        List<String> nombres = new ArrayList<String>();
        for (DisciplinaIndividual disciplina : club.getDisciplinas())
        {
            nombres.add(disciplina.getNombre());
        }
        int posicion = Entrada.escoger("Disciplina", nombres);
        if (posicion < 0)
        {
            return null;
        }
        return club.getDisciplinas().get(posicion);
    }

    /**
     * Los valores de un enum escritos bonito, para mostrarlos en un menú.
     */
    private static String[] nombresDe(Enum<?>[] valores)
    {
        String[] nombres = new String[valores.length];
        for (int i = 0; i < valores.length; i++)
        {
            nombres[i] = Entrada.bonito(valores[i]);
        }
        return nombres;
    }
}
