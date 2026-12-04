package uniandes.dpoo.proyecto1.torneos;

import uniandes.dpoo.proyecto1.excepciones.ReglaDominioException;

/**
 * Un cruce del cuadro de eliminación. Si en una ronda queda un número impar de participantes, el último pasa
 * directo: en ese caso el segundo participante es null y el ganador ya queda puesto.
 */
public class Encuentro
{
    private int ronda;
    private Participante participante1;
    private Participante participante2;
    private Participante ganador;

    public Encuentro(int ronda, Participante participante1, Participante participante2)
    {
        this.ronda = ronda;
        this.participante1 = participante1;
        this.participante2 = participante2;
        this.ganador = null;
    }

    public int getRonda()
    {
        return ronda;
    }

    public Participante getParticipante1()
    {
        return participante1;
    }

    public Participante getParticipante2()
    {
        return participante2;
    }

    public Participante getGanador()
    {
        return ganador;
    }

    /**
     * Pone el ganador sin revisar reglas. Solo la usa la persistencia al cargar.
     */
    public void setGanador(Participante ganador)
    {
        this.ganador = ganador;
    }

    /**
     * Dice si este encuentro es un pase directo (no hay rival).
     */
    public boolean esPaseDirecto()
    {
        return participante2 == null;
    }

    /**
     * Dice si el encuentro ya tiene ganador.
     */
    public boolean estaJugado()
    {
        return ganador != null;
    }

    /**
     * RF-A-15 - Registrar el resultado de un encuentro
     *
     * Deja anotado quién ganó. Solo puede ganar uno de los dos que juegan y no se puede cambiar un resultado ya
     * registrado.
     *
     * Reglas: RN-49
     */
    public void registrarGanador(Participante ganador) throws ReglaDominioException
    {
        if (estaJugado())
        {
            throw new ReglaDominioException("RN-49", "El resultado de este encuentro ya fue registrado");
        }
        if (ganador == null || (ganador != participante1 && ganador != participante2))
        {
            throw new ReglaDominioException("RN-49", "El ganador debe ser uno de los dos participantes del encuentro");
        }
        this.ganador = ganador;
    }

    /**
     * RF-S-17 - Consultar el historial de un torneo
     *
     * Dice si el participante jugó (o pasó directo) en este encuentro.
     */
    public boolean participa(Participante participante)
    {
        return participante == participante1 || participante == participante2;
    }
}
