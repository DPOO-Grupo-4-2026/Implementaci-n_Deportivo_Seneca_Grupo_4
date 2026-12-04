package uniandes.dpoo.proyecto1.torneos;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import uniandes.dpoo.proyecto1.excepciones.ReglaDominioException;

/**
 * El cuadro de eliminación directa de un torneo: organiza los encuentros por rondas y sabe quién va pasando.
 * No sabe nada de cupos, pagos ni premios; eso es del Torneo. Así cada clase tiene una sola razón para
 * cambiar: si mañana el club quiere otro formato (por ejemplo, todos contra todos), se cambia el cuadro y el
 * torneo sigue igual.
 */
public class CuadroEliminacion
{
    private List<Encuentro> encuentros;

    public CuadroEliminacion()
    {
        this.encuentros = new ArrayList<Encuentro>();
    }

    public List<Encuentro> getEncuentros()
    {
        return Collections.unmodifiableList(encuentros);
    }

    /**
     * Agrega un encuentro sin revisar reglas. Solo la usa la persistencia al cargar.
     */
    public void agregarEncuentro(Encuentro encuentro)
    {
        encuentros.add(encuentro);
    }

    /**
     * RF-A-14 - Iniciar un torneo
     *
     * Arma la ronda 1 emparejando a los participantes en el orden en que llegan (1 con 2, 3 con 4...). Si
     * queda uno solo al final, pasa directo.
     */
    public void armarPrimeraRonda(List<Participante> participantes)
    {
        armarRonda(1, participantes);
    }

    /**
     * RF-A-15 - Registrar el resultado de un encuentro
     *
     * Registra el ganador de un encuentro de la ronda actual. Si con eso la ronda queda completa y queda más
     * de un ganador, arma la siguiente ronda con los ganadores en orden.
     *
     * Reglas: RN-49
     */
    public void registrarResultado(Encuentro encuentro, Participante ganador) throws ReglaDominioException
    {
        int rondaActual = getRondaActual();
        if (!encuentros.contains(encuentro) || encuentro.getRonda() != rondaActual)
        {
            throw new ReglaDominioException("RN-49", "Solo se registran resultados de la ronda actual (ronda " + rondaActual + ")");
        }
        encuentro.registrarGanador(ganador);

        // Si todavía falta algún encuentro de la ronda, la ronda sigue abierta
        List<Participante> ganadores = new ArrayList<Participante>();
        for (Encuentro deLaRonda : consultarEncuentros(rondaActual))
        {
            if (!deLaRonda.estaJugado())
            {
                return;
            }
            ganadores.add(deLaRonda.getGanador());
        }
        // Ronda completa: si queda más de uno, se arma la siguiente; si queda uno, es el campeón
        if (ganadores.size() > 1)
        {
            armarRonda(rondaActual + 1, ganadores);
        }
    }

    /**
     * La ronda que se está jugando (la más alta que existe). 0 si todavía no hay encuentros.
     */
    public int getRondaActual()
    {
        int mayor = 0;
        for (Encuentro encuentro : encuentros)
        {
            if (encuentro.getRonda() > mayor)
            {
                mayor = encuentro.getRonda();
            }
        }
        return mayor;
    }

    /**
     * RF-S-17 - Consultar el historial de un torneo
     *
     * Los encuentros de una ronda.
     */
    public List<Encuentro> consultarEncuentros(int ronda)
    {
        List<Encuentro> deLaRonda = new ArrayList<Encuentro>();
        for (Encuentro encuentro : encuentros)
        {
            if (encuentro.getRonda() == ronda)
            {
                deLaRonda.add(encuentro);
            }
        }
        return deLaRonda;
    }

    /**
     * RF-A-15 - Registrar el resultado de la final
     *
     * El campeón: el ganador de la última ronda cuando esa ronda tiene un solo encuentro y ya se jugó. null si
     * el cuadro no ha terminado.
     */
    public Participante getCampeon()
    {
        int ronda = getRondaActual();
        if (ronda == 0)
        {
            return null;
        }
        List<Encuentro> ultimaRonda = consultarEncuentros(ronda);
        if (ultimaRonda.size() == 1 && ultimaRonda.get(0).estaJugado())
        {
            return ultimaRonda.get(0).getGanador();
        }
        return null;
    }

    /**
     * RF-S-17 - Consultar el historial de un torneo
     *
     * Hasta qué ronda llegó un participante. Es lo que se usa como posición en el historial.
     */
    public int consultarRondaAlcanzada(Participante participante)
    {
        int alcanzada = 0;
        for (Encuentro encuentro : encuentros)
        {
            if (encuentro.participa(participante) && encuentro.getRonda() > alcanzada)
            {
                alcanzada = encuentro.getRonda();
            }
        }
        return alcanzada;
    }

    /**
     * RF-A-14 / RF-A-15 - Iniciar un torneo y pasar de ronda
     *
     * Empareja a los participantes en orden (1 con 2, 3 con 4...). Si sobra uno, pasa directo: su encuentro
     * no tiene rival y ya queda con él como ganador.
     */
    private void armarRonda(int ronda, List<Participante> participantes)
    {
        for (int i = 0; i < participantes.size(); i = i + 2)
        {
            if (i + 1 < participantes.size())
            {
                encuentros.add(new Encuentro(ronda, participantes.get(i), participantes.get(i + 1)));
            }
            else
            {
                Encuentro paseDirecto = new Encuentro(ronda, participantes.get(i), null);
                paseDirecto.setGanador(participantes.get(i));
                encuentros.add(paseDirecto);
            }
        }
    }
}
