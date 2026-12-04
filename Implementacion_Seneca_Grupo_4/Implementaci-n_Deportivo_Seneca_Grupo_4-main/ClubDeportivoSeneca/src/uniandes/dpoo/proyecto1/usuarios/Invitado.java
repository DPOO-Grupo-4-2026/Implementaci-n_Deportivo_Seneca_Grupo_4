package uniandes.dpoo.proyecto1.usuarios;

import java.time.LocalDate;

/**
 * Persona que no es socio ni empleado pero puede jugar los torneos internos: un estudiante de la universidad o
 * alguien externo. Las reglas son las mismas para los dos, por eso es una sola clase con un atributo y no dos
 * subclases.
 */
public class Invitado extends Usuario
{
    private boolean estudiante;

    public Invitado(String login, String password, String nombre, LocalDate fechaNacimiento, boolean estudiante)
    {
        super(login, password, nombre, fechaNacimiento);
        this.estudiante = estudiante;
    }

    public boolean isEstudiante()
    {
        return estudiante;
    }

    @Override
    public String getRol()
    {
        if (estudiante)
        {
            return "Estudiante";
        }
        return "Externo";
    }
}
