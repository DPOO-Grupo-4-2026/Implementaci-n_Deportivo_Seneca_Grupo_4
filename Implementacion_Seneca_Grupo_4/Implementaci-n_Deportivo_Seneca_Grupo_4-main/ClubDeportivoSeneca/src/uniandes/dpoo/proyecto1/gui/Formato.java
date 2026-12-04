package uniandes.dpoo.proyecto1.gui;

import java.time.DayOfWeek;
import java.util.Locale;
import uniandes.dpoo.proyecto1.conjunto.Equipo;
import uniandes.dpoo.proyecto1.conjunto.Partido;

/**
 * Cómo se escriben las cosas en pantalla: pesos, días, enums y partidos. Son los mismos formatos que usaba
 * la consola, para que las dos interfaces muestren lo mismo.
 */
public class Formato
{
    private static final String[] DIAS = { "Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado", "Domingo" };

    /**
     * El nombre del día en español. DayOfWeek empieza en lunes = 1.
     */
    public static String dia(DayOfWeek dia)
    {
        return DIAS[dia.getValue() - 1];
    }

    /**
     * Un valor de un enum escrito para personas: LLEGO_TARDE queda "Llego tarde".
     */
    public static String bonito(Enum<?> valor)
    {
        String texto = valor.toString().replace('_', ' ').toLowerCase();
        return texto.substring(0, 1).toUpperCase() + texto.substring(1);
    }

    /**
     * Un valor en pesos sin decimales, con punto de miles: $96.093
     */
    public static String pesos(double valor)
    {
        return "$" + String.format(Locale.US, "%,.0f", valor).replace(',', '.');
    }

    public static String nombreEquipo(Equipo equipo)
    {
        String texto = equipo.getNombre() + " - " + equipo.getDeporte().getNombre() + " " + equipo.getCategoria().getNombre()
                + " (" + equipo.getInscripciones().size() + "/" + equipo.getCupoMaximo() + ")";
        if (!equipo.isActivo())
        {
            texto = texto + " [dado de baja]";
        }
        return texto;
    }

    /**
     * Una línea con todo lo de un partido: identificador, fecha, quiénes juegan y el marcador si ya se jugó.
     */
    public static String partido(Partido partido)
    {
        String marcador = "por jugar";
        if (partido.isJugado())
        {
            marcador = partido.getMarcadorLocal() + " - " + partido.getMarcadorVisitante();
        }
        return partido.getId() + " | " + partido.getFecha() + " | " + partido.describir() + " | " + marcador;
    }
}
