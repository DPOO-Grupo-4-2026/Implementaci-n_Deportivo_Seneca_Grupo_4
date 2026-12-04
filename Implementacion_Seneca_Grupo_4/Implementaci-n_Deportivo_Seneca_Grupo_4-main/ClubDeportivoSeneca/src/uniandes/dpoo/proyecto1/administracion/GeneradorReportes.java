package uniandes.dpoo.proyecto1.administracion;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import uniandes.dpoo.proyecto1.competencias.Competencia;
import uniandes.dpoo.proyecto1.competencias.PartidoCompetencia;
import uniandes.dpoo.proyecto1.conjunto.Equipo;
import uniandes.dpoo.proyecto1.conjunto.Partido;
import uniandes.dpoo.proyecto1.conjunto.PartidoInterno;
import uniandes.dpoo.proyecto1.entrenamiento.EstadoAsistencia;
import uniandes.dpoo.proyecto1.entrenamiento.RegistroAsistencia;
import uniandes.dpoo.proyecto1.entrenamiento.SesionEntrenamiento;
import uniandes.dpoo.proyecto1.individuales.AjusteRanking;
import uniandes.dpoo.proyecto1.individuales.DisciplinaIndividual;
import uniandes.dpoo.proyecto1.individuales.InscripcionDisciplina;
import uniandes.dpoo.proyecto1.individuales.Reserva;
import uniandes.dpoo.proyecto1.tienda.PagoMensualidad;
import uniandes.dpoo.proyecto1.tienda.Venta;
import uniandes.dpoo.proyecto1.usuarios.PerfilJugador;

/**
 * Consultas del administrador sobre el estado del club. Los reportes no son entidades: se calculan.
 */
public class GeneradorReportes
{
    private Club club;

    public GeneradorReportes(Club club)
    {
        this.club = club;
    }

    public Club getClub()
    {
        return club;
    }

    // ------------------------------------------------------------------
    // Lógica del dominio
    // ------------------------------------------------------------------

    /**
     * RF-A-10 - Reporte de ventas
     *
     * Cuánto se vendio en tienda, cafetería y mensualidades en un periodo.
     *
     * Reglas: RN-34
     */
    public Map<String, Double> ventasPorRubro(LocalDate desde, LocalDate hasta)
    {
        Map<String, Double> totales = new HashMap<String, Double>();
        totales.put("Tienda", 0.0);
        totales.put("Cafeteria", 0.0);
        totales.put("Mensualidades", 0.0);
        for (Venta venta : club.getVentas())
        {
            LocalDate dia = venta.getFecha().toLocalDate();
            if (venta.isCerrada() && !dia.isBefore(desde) && !dia.isAfter(hasta))
            {
                totales.put(venta.getRubro(), totales.get(venta.getRubro()) + venta.getTotal());
            }
        }
        for (PagoMensualidad pago : club.getPagos())
        {
            if (!pago.getFecha().isBefore(desde) && !pago.getFecha().isAfter(hasta))
            {
                totales.put("Mensualidades", totales.get("Mensualidades") + pago.getMonto());
            }
        }
        return totales;
    }

    /**
     * RF-E-09, RF-A-11 - Consultar asistencia y desempeño / Reportes deportivos
     *
     * Cuántas veces el jugador asistió, faltó o llegó tarde en un periodo.
     *
     * Reglas: RN-27
     */
    public Map<EstadoAsistencia, Integer> asistenciaDeJugador(PerfilJugador jugador, LocalDate desde, LocalDate hasta)
    {
        Map<EstadoAsistencia, Integer> conteo = new HashMap<EstadoAsistencia, Integer>();
        conteo.put(EstadoAsistencia.ASISTIO, 0);
        conteo.put(EstadoAsistencia.FALTO, 0);
        conteo.put(EstadoAsistencia.LLEGO_TARDE, 0);
        for (SesionEntrenamiento sesion : club.getSesiones())
        {
            if (!sesion.getFecha().isBefore(desde) && !sesion.getFecha().isAfter(hasta))
            {
                for (RegistroAsistencia registro : sesion.getRegistros())
                {
                    if (registro.getJugador() == jugador && registro.getEstado() != null)
                    {
                        conteo.put(registro.getEstado(), conteo.get(registro.getEstado()) + 1);
                    }
                }
            }
        }
        return conteo;
    }

    /**
     * RF-S-11 - Consultar mis convocatorias y asistencias
     *
     * Las sesiones a las que el jugador fue convocado, con su asistencia.
     *
     * Reglas: RN-27
     */
    public List<RegistroAsistencia> convocatoriasDeJugador(PerfilJugador jugador)
    {
        List<RegistroAsistencia> convocatorias = new ArrayList<RegistroAsistencia>();
        for (SesionEntrenamiento sesion : club.getSesiones())
        {
            for (RegistroAsistencia registro : sesion.getRegistros())
            {
                if (registro.getJugador() == jugador)
                {
                    convocatorias.add(registro);
                }
            }
        }
        return convocatorias;
    }

    /**
     * La sesión de entrenamiento a la que pertenece un registro de asistencia (el registro no guarda su
     * sesión, así que se busca en las sesiones del club). Devuelve null si no está en ninguna.
     */
    public SesionEntrenamiento sesionDeRegistro(RegistroAsistencia registro)
    {
        for (SesionEntrenamiento sesion : club.getSesiones())
        {
            if (sesion.getRegistros().contains(registro))
            {
                return sesion;
            }
        }
        return null;
    }

    /**
     * RF-A-07, RF-S-04 - Consultar el historial / Consultar el calendario de partidos
     *
     * Los partidos que ya jugó un equipo, internos y de competencia.
     *
     * Reglas: RN-21
     */
    public List<Partido> resultadosDeEquipo(Equipo equipo)
    {
        List<Partido> resultado = new ArrayList<Partido>();
        for (PartidoInterno partido : club.getPartidos())
        {
            if (partido.isJugado() && (partido.getLocal() == equipo || partido.getVisitante() == equipo))
            {
                resultado.add(partido);
            }
        }
        for (Competencia competencia : club.getCompetencias())
        {
            for (PartidoCompetencia partido : competencia.getPartidos())
            {
                if (partido.isJugado() && partido.getEquipo() == equipo && !resultado.contains(partido))
                {
                    resultado.add(partido);
                }
            }
        }
        return resultado;
    }

    /**
     * RF-S-10 - Consultar mi ranking
     *
     * Cómo ha cambiado el ranking del jugador, partido a partido.
     *
     * Reglas: RN-26
     */
    public List<AjusteRanking> evolucionDeRanking(InscripcionDisciplina inscripcion)
    {
        // Los ajustes se guardan en el orden en que se jugaron los partidos
        return new ArrayList<AjusteRanking>(inscripcion.getAjustes());
    }

    // ------------------------------------------------------------------
    // Consultas para las gráficas (Proyecto 3)
    // ------------------------------------------------------------------

    /**
     * Gráfica de pastel - Resultados de un equipo en la temporada
     *
     * Cuenta cuántos partidos ganó, perdió y empató un equipo. El tipo de partido es el filtro: "Todos",
     * "Internos" o "Competencias". En un partido interno hay que mirar si el equipo jugó de local o de
     * visitante para saber cuál marcador es el suyo; en uno de competencia el marcador local siempre es el
     * del club.
     */
    public Map<String, Integer> contarResultadosDeEquipo(Equipo equipo, String tipoPartido)
    {
        Map<String, Integer> conteo = new LinkedHashMap<String, Integer>();
        conteo.put("Victorias", 0);
        conteo.put("Derrotas", 0);
        conteo.put("Empates", 0);

        if (!tipoPartido.equals("Competencias"))
        {
            for (PartidoInterno partido : club.getPartidos())
            {
                if (partido.isJugado() && partido.getLocal() == equipo)
                {
                    sumarResultado(conteo, partido.getMarcadorLocal(), partido.getMarcadorVisitante());
                }
                else if (partido.isJugado() && partido.getVisitante() == equipo)
                {
                    sumarResultado(conteo, partido.getMarcadorVisitante(), partido.getMarcadorLocal());
                }
            }
        }
        if (!tipoPartido.equals("Internos"))
        {
            for (Competencia competencia : club.getCompetencias())
            {
                for (PartidoCompetencia partido : competencia.getPartidos())
                {
                    if (partido.isJugado() && partido.getEquipo() == equipo)
                    {
                        sumarResultado(conteo, partido.getMarcadorLocal(), partido.getMarcadorVisitante());
                    }
                }
            }
        }
        return conteo;
    }

    private void sumarResultado(Map<String, Integer> conteo, int nuestro, int rival)
    {
        String resultado = "Empates";
        if (nuestro > rival)
        {
            resultado = "Victorias";
        }
        else if (nuestro < rival)
        {
            resultado = "Derrotas";
        }
        conteo.put(resultado, conteo.get(resultado) + 1);
    }

    /**
     * Gráfica de barras - Ingresos por rubro sin impuestos
     *
     * Igual que el reporte de ventas, pero a cada venta se le quitan los impuestos, porque el IVA y el
     * impoconsumo no son plata del club. Las mensualidades no tienen impuesto. La gráfica lo llama una vez
     * por cada uno de los 5 días.
     */
    public Map<String, Double> ingresosSinImpuestosPorRubro(LocalDate desde, LocalDate hasta)
    {
        Map<String, Double> totales = new LinkedHashMap<String, Double>();
        totales.put("Tienda", 0.0);
        totales.put("Cafeteria", 0.0);
        totales.put("Mensualidades", 0.0);
        for (Venta venta : club.getVentas())
        {
            LocalDate dia = venta.getFecha().toLocalDate();
            if (venta.isCerrada() && !dia.isBefore(desde) && !dia.isAfter(hasta))
            {
                double sinImpuestos = venta.getTotal() - venta.getTotalImpuestos();
                totales.put(venta.getRubro(), totales.get(venta.getRubro()) + sinImpuestos);
            }
        }
        for (PagoMensualidad pago : club.getPagos())
        {
            if (!pago.getFecha().isBefore(desde) && !pago.getFecha().isAfter(hasta))
            {
                totales.put("Mensualidades", totales.get("Mensualidades") + pago.getMonto());
            }
        }
        return totales;
    }

    /**
     * El día de la última venta registrada, o hoy si no hay ventas. La gráfica de barras lo usa para
     * arrancar mostrando los últimos 5 días en que hubo movimiento.
     */
    public LocalDate fechaUltimaVenta()
    {
        LocalDate ultima = null;
        for (Venta venta : club.getVentas())
        {
            LocalDate dia = venta.getFecha().toLocalDate();
            if (ultima == null || dia.isAfter(ultima))
            {
                ultima = dia;
            }
        }
        if (ultima == null)
        {
            return LocalDate.now();
        }
        return ultima;
    }

    /**
     * Gráfica de líneas - Evolución del ranking en un periodo
     *
     * Los mismos ajustes de evolucionDeRanking, pero solo los que caen entre las dos fechas del filtro.
     */
    public List<AjusteRanking> evolucionDeRanking(InscripcionDisciplina inscripcion, LocalDate desde, LocalDate hasta)
    {
        List<AjusteRanking> resultado = new ArrayList<AjusteRanking>();
        for (AjusteRanking ajuste : inscripcion.getAjustes())
        {
            if (!ajuste.getFecha().isBefore(desde) && !ajuste.getFecha().isAfter(hasta))
            {
                resultado.add(ajuste);
            }
        }
        return resultado;
    }

    /**
     * Gráfica complementaria - Mapa de ocupación de las instalaciones
     *
     * Devuelve una tabla de 7 filas (lunes a domingo) y una columna por cada hora en que el club está
     * abierto. Cada casilla dice cuántas reservas y sesiones de entrenamiento estaban ocupando una
     * instalación en esa hora, sumando todas las semanas del periodo. Si la disciplina es null se cuentan
     * todas las reservas y todas las sesiones; si no, solo las de esa disciplina.
     */
    public int[][] ocupacionPorDiaYHora(LocalDate desde, LocalDate hasta, DisciplinaIndividual disciplina)
    {
        int apertura = club.getHoraApertura().getHour();
        int horas = club.getHoraCierre().getHour() - apertura;
        int[][] ocupacion = new int[7][horas];

        for (DisciplinaIndividual cadaUna : club.getDisciplinas())
        {
            if (disciplina == null || cadaUna == disciplina)
            {
                for (Reserva reserva : cadaUna.getReservas())
                {
                    if (!reserva.getFecha().isBefore(desde) && !reserva.getFecha().isAfter(hasta))
                    {
                        int dia = reserva.getFecha().getDayOfWeek().getValue() - 1;
                        sumarHoras(ocupacion[dia], apertura, reserva.getHoraInicio(), reserva.getHoraFin());
                    }
                }
            }
        }
        for (SesionEntrenamiento sesion : club.getSesiones())
        {
            boolean cuenta = disciplina == null || sesion.getDisciplina() == disciplina;
            if (cuenta && !sesion.getFecha().isBefore(desde) && !sesion.getFecha().isAfter(hasta))
            {
                int dia = sesion.getFecha().getDayOfWeek().getValue() - 1;
                LocalTime fin = sesion.getHoraInicio().plusMinutes(sesion.getDuracionMinutos());
                sumarHoras(ocupacion[dia], apertura, sesion.getHoraInicio(), fin);
            }
        }
        return ocupacion;
    }

    /**
     * Suma 1 en cada hora del día que se cruza con el intervalo [inicio, fin).
     */
    private void sumarHoras(int[] horasDelDia, int apertura, LocalTime inicio, LocalTime fin)
    {
        for (int i = 0; i < horasDelDia.length; i++)
        {
            LocalTime comienzaHora = LocalTime.of(apertura + i, 0);
            LocalTime terminaHora = comienzaHora.plusHours(1);
            if (inicio.isBefore(terminaHora) && fin.isAfter(comienzaHora))
            {
                horasDelDia[i]++;
            }
        }
    }
}
