package uniandes.dpoo.proyecto1.excepciones;

/**
 * Se lanza cuando alguien no puede inscribirse o retirarse de un torneo.
 */
public class InscripcionRechazadaException extends ReglaDominioException
{
    private static final long serialVersionUID = 1L;

    public InscripcionRechazadaException(String regla, String mensaje)
    {
        super(regla, mensaje);
    }
}
