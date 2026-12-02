package uniandes.dpoo.proyecto1.torneos;

import java.util.ArrayList;
import java.util.List;
import uniandes.dpoo.proyecto1.usuarios.PerfilJugador;

/**
 * Dos jugadores que se inscriben juntos en un torneo de dobles. La pareja solo existe para el torneo: no
 * cambia nada de las inscripciones que cada uno tiene en la disciplina.
 */
public class Pareja implements Participante
{
    private PerfilJugador jugador1;
    private PerfilJugador jugador2;

    public Pareja(PerfilJugador jugador1, PerfilJugador jugador2)
    {
        this.jugador1 = jugador1;
        this.jugador2 = jugador2;
    }

    public PerfilJugador getJugador1()
    {
        return jugador1;
    }

    public PerfilJugador getJugador2()
    {
        return jugador2;
    }

    @Override
    public String getNombre()
    {
        return jugador1.getUsuario().getNombre() + " / " + jugador2.getUsuario().getNombre();
    }

    @Override
    public List<PerfilJugador> getJugadores()
    {
        List<PerfilJugador> jugadores = new ArrayList<PerfilJugador>();
        jugadores.add(jugador1);
        jugadores.add(jugador2);
        return jugadores;
    }
}
