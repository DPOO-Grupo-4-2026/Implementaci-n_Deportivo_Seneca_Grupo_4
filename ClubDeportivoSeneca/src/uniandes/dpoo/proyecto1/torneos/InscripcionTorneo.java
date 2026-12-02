package uniandes.dpoo.proyecto1.torneos;

import java.time.LocalDate;

/**
 * El registro de que un participante tomó un cupo en un torneo. Guarda si el cupo fue preferencial y cuánto
 * pagó, porque eso pertenece a la relación entre el participante y ese torneo, no a ninguno de los dos solos.
 */
public class InscripcionTorneo
{
    private Participante participante;
    private LocalDate fecha;
    private boolean preferencial;
    private double montoPagado;

    public InscripcionTorneo(Participante participante, LocalDate fecha, boolean preferencial, double montoPagado)
    {
        this.participante = participante;
        this.fecha = fecha;
        this.preferencial = preferencial;
        this.montoPagado = montoPagado;
    }

    public Participante getParticipante()
    {
        return participante;
    }

    public LocalDate getFecha()
    {
        return fecha;
    }

    public boolean isPreferencial()
    {
        return preferencial;
    }

    public double getMontoPagado()
    {
        return montoPagado;
    }
}
