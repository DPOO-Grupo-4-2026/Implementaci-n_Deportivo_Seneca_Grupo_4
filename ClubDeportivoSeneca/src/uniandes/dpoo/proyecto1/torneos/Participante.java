package uniandes.dpoo.proyecto1.torneos;

import java.util.List;
import uniandes.dpoo.proyecto1.usuarios.PerfilJugador;

/**
 * Lo que ocupa un cupo en un torneo: un equipo, un jugador solo o una pareja de dobles. El torneo trata a los
 * tres igual (cupos, encuentros, posiciones), y cuando necesita saber quiénes juegan de verdad le pide la lista
 * de jugadores.
 */
public interface Participante
{
    /**
     * Nombre con el que aparece en las listas y en el historial del torneo.
     */
    public String getNombre();

    /**
     * Las personas que juegan por este participante. Sirve para revisar empleados, repetidos en el mismo torneo
     * y para entregarle el bono a cada uno.
     */
    public List<PerfilJugador> getJugadores();
}
