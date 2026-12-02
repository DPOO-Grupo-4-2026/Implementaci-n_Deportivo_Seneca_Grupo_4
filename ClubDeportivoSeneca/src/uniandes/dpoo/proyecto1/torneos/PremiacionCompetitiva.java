package uniandes.dpoo.proyecto1.torneos;

import java.util.Locale;
import uniandes.dpoo.proyecto1.usuarios.Empleado;
import uniandes.dpoo.proyecto1.usuarios.PerfilJugador;

/**
 * Premiación de los torneos competitivos: inscribirse tiene una tarifa y el ganador recibe en efectivo una
 * parte de lo recaudado.
 */
public class PremiacionCompetitiva implements Premiacion
{
    public static final double PORCENTAJE_PREMIO = 0.70;

    private double tarifa;

    public PremiacionCompetitiva(double tarifa)
    {
        this.tarifa = tarifa;
    }

    public double getTarifa()
    {
        return tarifa;
    }

    @Override
    public String getTipo()
    {
        return "Competitivo";
    }

    /**
     * RF-S-15 / RF-E-13 - Inscribirse a un torneo
     *
     * Todos pagan la tarifa, menos los empleados, que entran gratis.
     *
     * Reglas: RN-45
     */
    @Override
    public double calcularTarifa(Participante participante)
    {
        int total = participante.getJugadores().size();
        if (total == 0)
        {
            return tarifa;
        }
        // Cada empleado entra gratis: se cobra la parte de los que no son empleados
        int empleados = contarEmpleados(participante);
        return tarifa * (total - empleados) / total;
    }

    /**
     * RF-A-15 - Registrar el resultado de la final
     *
     * El premio es el PORCENTAJE_PREMIO de lo recaudado. Si el ganador es un empleado, no recibe efectivo.
     *
     * Reglas: RN-45, RN-47
     */
    @Override
    public String entregarPremio(Participante ganador, double totalRecaudado, String nombreTorneo)
    {
        double premio = totalRecaudado * PORCENTAJE_PREMIO;
        int total = ganador.getJugadores().size();
        int empleados = contarEmpleados(ganador);
        double pagado = premio;
        if (total > 0)
        {
            // La parte de los empleados no se paga (RN-45)
            pagado = premio * (total - empleados) / total;
        }
        // Mismo formato de pesos que usa la consola: $21.000
        String descripcion = "Premio en efectivo de $" + String.format(Locale.US, "%,.0f", pagado).replace(',', '.') + " para " + ganador.getNombre();
        if (empleados > 0)
        {
            descripcion = descripcion + " (los empleados no reciben premio en efectivo)";
        }
        return descripcion;
    }

    /**
     * Cuántos de los jugadores del participante son empleados del club.
     */
    private int contarEmpleados(Participante participante)
    {
        int empleados = 0;
        for (PerfilJugador jugador : participante.getJugadores())
        {
            if (jugador.getUsuario() instanceof Empleado)
            {
                empleados++;
            }
        }
        return empleados;
    }
}
