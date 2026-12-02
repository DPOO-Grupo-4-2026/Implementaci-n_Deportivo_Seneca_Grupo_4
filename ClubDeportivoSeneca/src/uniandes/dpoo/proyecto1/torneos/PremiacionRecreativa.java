package uniandes.dpoo.proyecto1.torneos;

import uniandes.dpoo.proyecto1.tienda.BonoDescuento;
import uniandes.dpoo.proyecto1.usuarios.PerfilJugador;
import uniandes.dpoo.proyecto1.usuarios.Usuario;

/**
 * Premiación de los torneos recreativos: inscribirse no cuesta nada y cada jugador del ganador recibe un bono
 * de descuento para la tienda o la cafetería.
 */
public class PremiacionRecreativa implements Premiacion
{
    private double porcentajeBono;

    public PremiacionRecreativa(double porcentajeBono)
    {
        this.porcentajeBono = porcentajeBono;
    }

    public double getPorcentajeBono()
    {
        return porcentajeBono;
    }

    @Override
    public String getTipo()
    {
        return "Recreativo";
    }

    /**
     * RF-S-15 / RF-E-13 - Inscribirse a un torneo
     *
     * En un torneo recreativo nadie paga.
     */
    @Override
    public double calcularTarifa(Participante participante)
    {
        return 0;
    }

    /**
     * RF-A-15 - Registrar el resultado de la final
     *
     * Cada jugador del participante ganador recibe un bono con el porcentaje de esta premiación. Los empleados
     * también lo reciben. El código del bono es "BONO-" + nombre del torneo + "-" + login del jugador: no se
     * repite porque una persona gana un torneo una sola vez.
     *
     * Reglas: RN-48
     */
    @Override
    public String entregarPremio(Participante ganador, double totalRecaudado, String nombreTorneo)
    {
        for (PerfilJugador jugador : ganador.getJugadores())
        {
            Usuario usuario = jugador.getUsuario();
            String codigo = "BONO-" + nombreTorneo + "-" + usuario.getLogin();
            usuario.agregarBono(new BonoDescuento(codigo, porcentajeBono, nombreTorneo));
        }
        return "Bono del " + Math.round(porcentajeBono * 100) + "% para cada jugador de " + ganador.getNombre();
    }
}
