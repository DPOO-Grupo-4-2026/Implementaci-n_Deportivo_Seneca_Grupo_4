package uniandes.dpoo.proyecto1.persistencia;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import uniandes.dpoo.proyecto1.administracion.Club;
import uniandes.dpoo.proyecto1.conjunto.Categoria;
import uniandes.dpoo.proyecto1.conjunto.DeporteConjunto;
import uniandes.dpoo.proyecto1.conjunto.Equipo;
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
import uniandes.dpoo.proyecto1.usuarios.PerfilJugador;
import uniandes.dpoo.proyecto1.usuarios.Usuario;

/**
 * Guarda y carga los torneos y los bonos en un archivo aparte (datos/torneos.txt), con el mismo formato que
 * PersistenciaClub: una línea por objeto, la primera palabra dice qué es y los campos van separados por punto
 * y coma. Un campo vacío se escribe como "-".
 *
 * Los torneos nombran equipos y jugadores del club, así que este archivo se carga DESPUÉS de club.txt, cuando
 * esos objetos ya existen y se pueden buscar por nombre o por login.
 *
 * Formato:
 *
 * TORNEO;Conjunto;nombre;fecha;cupos;fechaLimitePreferencial;estado;tipoPremiacion;valor;deporte;categoria
 * TORNEO;Individual;nombre;fecha;cupos;fechaLimitePreferencial;estado;tipoPremiacion;valor;disciplina;nivel;modalidad
 *     (valor = tarifa si es Competitivo, porcentaje del bono si es Recreativo)
 * PREFERENTE;torneo;tipoParticipante;participante   (JUGADOR o EQUIPO)
 * INSCRIPCION;torneo;tipoParticipante;participante;fecha;preferencial;montoPagado
 * ENCUENTRO;torneo;ronda;participante1;participante2;ganador
 * PREMIO;torneo;descripcionPremio
 *     (el campeón no se guarda: es el ganador de la final, que ya está en las líneas ENCUENTRO)
 * BONO;login;codigo;porcentaje;nombreTorneo;usado
 *
 * Cómo se escribe un participante: un jugador con su login, un equipo con su nombre y una pareja con los dos
 * logins separados por coma (ej. sofia,mateo). tipoParticipante es JUGADOR, PAREJA o EQUIPO.
 *
 * Al cargar no se revisan reglas: se recupera el estado con los constructores, los métodos agregar y los
 * setters, igual que en PersistenciaClub. Los encuentros se agregan al cuadro del torneo
 * (torneo.getCuadro().agregarEncuentro).
 */
public class PersistenciaTorneos
{
    private static final String SEPARADOR = ";";
    private static final String VACIO = "-";

    /**
     * El club ya cargado, donde se buscan los equipos, los jugadores y los torneos.
     */
    private Club club;

    // ==================================================================
    // GUARDAR
    // ==================================================================

    /**
     * Escribe todos los torneos del club (con sus preferentes, inscripciones, encuentros y campeón) y todos
     * los bonos de todos los usuarios.
     */
    public void guardar(Club club, File archivo) throws IOException
    {
        this.club = club;
        if (archivo.getParentFile() != null)
        {
            archivo.getParentFile().mkdirs();
        }
        PrintWriter escritor = new PrintWriter(new FileWriter(archivo));
        try
        {
            escritor.println("# Torneos del Club Deportivo Seneca. Se carga despues de club.txt.");
            escritor.println("# TORNEOS");
            for (Torneo torneo : club.getTorneos())
            {
                guardarTorneo(escritor, torneo);
            }
            escritor.println("# BONOS");
            guardarBonos(escritor);
        }
        finally
        {
            escritor.close();
        }
    }

    private void guardarTorneo(PrintWriter escritor, Torneo torneo)
    {
        Premiacion premiacion = torneo.getPremiacion();
        double valor = 0;
        if (premiacion instanceof PremiacionCompetitiva)
        {
            valor = ((PremiacionCompetitiva) premiacion).getTarifa();
        }
        else
        {
            valor = ((PremiacionRecreativa) premiacion).getPorcentajeBono();
        }

        if (torneo instanceof TorneoConjunto)
        {
            TorneoConjunto conjunto = (TorneoConjunto) torneo;
            escribir(escritor, "TORNEO", "Conjunto", torneo.getNombre(), torneo.getFecha(), torneo.getCupos(), torneo.getFechaLimitePreferencial(),
                    torneo.getEstado(), premiacion.getTipo(), valor, conjunto.getDeporte().getNombre(), conjunto.getCategoria().getNombre());
        }
        else
        {
            TorneoIndividual individual = (TorneoIndividual) torneo;
            escribir(escritor, "TORNEO", "Individual", torneo.getNombre(), torneo.getFecha(), torneo.getCupos(), torneo.getFechaLimitePreferencial(),
                    torneo.getEstado(), premiacion.getTipo(), valor, individual.getDisciplina().getNombre(), individual.getNivel(), individual.getModalidad());
        }
        for (Participante preferente : torneo.getPreferentes())
        {
            escribir(escritor, "PREFERENTE", torneo.getNombre(), tipoDe(preferente), textoParticipante(preferente));
        }
        for (InscripcionTorneo inscripcion : torneo.getInscripciones())
        {
            Participante participante = inscripcion.getParticipante();
            escribir(escritor, "INSCRIPCION", torneo.getNombre(), tipoDe(participante), textoParticipante(participante), inscripcion.getFecha(),
                    inscripcion.isPreferencial(), inscripcion.getMontoPagado());
        }
        for (Encuentro encuentro : torneo.getCuadro().getEncuentros())
        {
            escribir(escritor, "ENCUENTRO", torneo.getNombre(), encuentro.getRonda(), textoParticipante(encuentro.getParticipante1()),
                    textoParticipante(encuentro.getParticipante2()), textoParticipante(encuentro.getGanador()));
        }
        if (torneo.getDescripcionPremio() != null)
        {
            escribir(escritor, "PREMIO", torneo.getNombre(), torneo.getDescripcionPremio());
        }
    }

    private void guardarBonos(PrintWriter escritor)
    {
        for (Usuario usuario : club.getUsuarios())
        {
            for (BonoDescuento bono : usuario.getBonos())
            {
                escribir(escritor, "BONO", usuario.getLogin(), bono.getCodigo(), bono.getPorcentaje(), bono.getNombreTorneo(), bono.isUsado());
            }
        }
    }

    /**
     * Convierte un participante en el texto que se guarda (login, nombre de equipo o "login1,login2").
     */
    private String textoParticipante(Participante participante)
    {
        if (participante == null)
        {
            return VACIO;
        }
        if (participante instanceof Pareja)
        {
            Pareja pareja = (Pareja) participante;
            return pareja.getJugador1().getUsuario().getLogin() + "," + pareja.getJugador2().getUsuario().getLogin();
        }
        if (participante instanceof Equipo)
        {
            return participante.getNombre();
        }
        return ((PerfilJugador) participante).getUsuario().getLogin();
    }

    // ==================================================================
    // CARGAR
    // ==================================================================

    /**
     * Lee el archivo y le agrega al club sus torneos y a cada usuario sus bonos. Si el archivo no existe, no
     * hace nada (el club simplemente no tiene torneos todavía).
     */
    public void cargar(Club club, File archivo) throws IOException
    {
        this.club = club;
        if (!archivo.exists())
        {
            return;
        }
        BufferedReader lector = new BufferedReader(new FileReader(archivo));
        try
        {
            String linea = lector.readLine();
            while (linea != null)
            {
                linea = linea.trim();
                if (!linea.isEmpty() && !linea.startsWith("#"))
                {
                    leerLinea(linea.split(SEPARADOR));
                }
                linea = lector.readLine();
            }
        }
        finally
        {
            lector.close();
        }
    }

    private void leerLinea(String[] c)
    {
        if (c[0].equals("TORNEO"))
        {
            leerTorneo(c);
        }
        else if (c[0].equals("PREFERENTE"))
        {
            Torneo torneo = club.buscarTorneo(c[1]);
            List<Participante> preferentes = new ArrayList<Participante>(torneo.getPreferentes());
            preferentes.add(participante(c[2], c[3]));
            torneo.setPreferentes(preferentes);
        }
        else if (c[0].equals("INSCRIPCION"))
        {
            Torneo torneo = club.buscarTorneo(c[1]);
            torneo.agregarInscripcion(new InscripcionTorneo(participante(c[2], c[3]), LocalDate.parse(c[4]), Boolean.parseBoolean(c[5]),
                    Double.parseDouble(c[6])));
        }
        else if (c[0].equals("ENCUENTRO"))
        {
            Torneo torneo = club.buscarTorneo(c[1]);
            Encuentro encuentro = new Encuentro(Integer.parseInt(c[2]), participanteDelTorneo(torneo, c[3]), participanteDelTorneo(torneo, c[4]));
            encuentro.setGanador(participanteDelTorneo(torneo, c[5]));
            torneo.getCuadro().agregarEncuentro(encuentro);
        }
        else if (c[0].equals("PREMIO"))
        {
            club.buscarTorneo(c[1]).setDescripcionPremio(c[2]);
        }
        else if (c[0].equals("BONO"))
        {
            BonoDescuento bono = new BonoDescuento(c[2], Double.parseDouble(c[3]), c[4]);
            bono.setUsado(Boolean.parseBoolean(c[5]));
            club.buscarUsuario(c[1]).agregarBono(bono);
        }
    }

    /**
     * Arma o encuentra el participante de una línea PREFERENTE o INSCRIPCION, según el tipo (JUGADOR, PAREJA,
     * EQUIPO). Las parejas se crean aquí, una sola vez por inscripción.
     */
    private Participante participante(String tipo, String texto)
    {
        if (tipo.equals("JUGADOR"))
        {
            return club.buscarUsuario(texto).getPerfilJugador();
        }
        if (tipo.equals("EQUIPO"))
        {
            for (Equipo equipo : club.getEquipos())
            {
                if (equipo.getNombre().equals(texto))
                {
                    return equipo;
                }
            }
            return null;
        }
        // PAREJA: los dos logins separados por coma
        String[] logins = texto.split(",");
        return new Pareja(club.buscarUsuario(logins[0]).getPerfilJugador(), club.buscarUsuario(logins[1]).getPerfilJugador());
    }

    /**
     * Para las líneas ENCUENTRO: busca el participante entre los inscritos del torneo,
     * para que el encuentro apunte al MISMO objeto que la inscripción (sobre todo con las parejas).
     */
    private Participante participanteDelTorneo(Torneo torneo, String texto)
    {
        if (texto.equals(VACIO))
        {
            return null;
        }
        for (InscripcionTorneo inscripcion : torneo.getInscripciones())
        {
            if (textoParticipante(inscripcion.getParticipante()).equals(texto))
            {
                return inscripcion.getParticipante();
            }
        }
        return null;
    }

    /**
     * Arma un torneo de una línea TORNEO, con su premiación, y lo agrega al club.
     */
    private void leerTorneo(String[] c)
    {
        Premiacion premiacion;
        if (c[7].equals("Competitivo"))
        {
            premiacion = new PremiacionCompetitiva(Double.parseDouble(c[8]));
        }
        else
        {
            premiacion = new PremiacionRecreativa(Double.parseDouble(c[8]));
        }

        String nombre = c[2];
        LocalDate fecha = LocalDate.parse(c[3]);
        int cupos = Integer.parseInt(c[4]);
        LocalDate fechaLimite = LocalDate.parse(c[5]);
        Torneo torneo;
        if (c[1].equals("Conjunto"))
        {
            torneo = new TorneoConjunto(nombre, fecha, cupos, fechaLimite, premiacion, buscarDeporte(c[9]), buscarCategoria(c[10]));
        }
        else
        {
            torneo = new TorneoIndividual(nombre, fecha, cupos, fechaLimite, premiacion, buscarDisciplina(c[9]), Nivel.valueOf(c[10]),
                    Modalidad.valueOf(c[11]));
        }
        torneo.setEstado(EstadoTorneo.valueOf(c[6]));
        club.agregarTorneo(torneo);
    }

    /**
     * JUGADOR, PAREJA o EQUIPO, para escribirlo en el archivo.
     */
    private String tipoDe(Participante participante)
    {
        if (participante instanceof Pareja)
        {
            return "PAREJA";
        }
        if (participante instanceof Equipo)
        {
            return "EQUIPO";
        }
        return "JUGADOR";
    }

    private DeporteConjunto buscarDeporte(String nombre)
    {
        for (DeporteConjunto deporte : club.getDeportes())
        {
            if (deporte.getNombre().equals(nombre))
            {
                return deporte;
            }
        }
        return null;
    }

    private Categoria buscarCategoria(String nombre)
    {
        for (Categoria categoria : club.getCategorias())
        {
            if (categoria.getNombre().equals(nombre))
            {
                return categoria;
            }
        }
        return null;
    }

    private DisciplinaIndividual buscarDisciplina(String nombre)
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

    /**
     * Escribe una línea: los campos separados por punto y coma; un campo null queda como VACIO.
     */
    private void escribir(PrintWriter escritor, Object... campos)
    {
        String linea = "";
        for (int i = 0; i < campos.length; i++)
        {
            if (i > 0)
            {
                linea = linea + SEPARADOR;
            }
            if (campos[i] == null)
            {
                linea = linea + VACIO;
            }
            else
            {
                linea = linea + campos[i];
            }
        }
        escritor.println(linea);
    }
}
