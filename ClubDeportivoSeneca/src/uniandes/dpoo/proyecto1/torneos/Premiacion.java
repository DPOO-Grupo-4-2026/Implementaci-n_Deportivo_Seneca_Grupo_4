package uniandes.dpoo.proyecto1.torneos;

/**
 * Lo que cambia entre un torneo recreativo y uno competitivo: cuánto cuesta inscribirse y qué se lleva el
 * ganador. El torneo no sabe de qué tipo es; solo le pregunta a su premiación.
 */
public interface Premiacion
{
    /**
     * "Recreativo" o "Competitivo", para mostrarlo en consola.
     */
    public String getTipo();

    /**
     * RF-S-15 / RF-E-13 - Inscribirse a un torneo
     *
     * Cuánto debe pagar este participante para inscribirse.
     *
     * Reglas: RN-45
     */
    public double calcularTarifa(Participante participante);

    /**
     * RF-A-15 - Registrar el resultado de la final
     *
     * Le entrega el premio al ganador y devuelve una frase que lo describe, para guardarla en el historial.
     *
     * Reglas: RN-45, RN-47, RN-48
     */
    public String entregarPremio(Participante ganador, double totalRecaudado, String nombreTorneo);
}
