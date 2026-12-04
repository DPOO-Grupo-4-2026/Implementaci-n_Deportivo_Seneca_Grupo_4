package uniandes.dpoo.proyecto1.torneos;

/**
 * Momento en el que está un torneo. Mientras está en INSCRIPCIONES la gente entra y sale; cuando el
 * administrador lo inicia queda EN_CURSO; cuando se registra el ganador de la final queda FINALIZADO.
 */
public enum EstadoTorneo
{
    INSCRIPCIONES,
    EN_CURSO,
    FINALIZADO
}
