package uniandes.dpoo.proyecto1.interfaz;

import uniandes.dpoo.proyecto1.administracion.Club;
import uniandes.dpoo.proyecto1.usuarios.Empleado;
import uniandes.dpoo.proyecto1.usuarios.Usuario;

/**
 * Aplicación de los empleados: entrenadores y fisioterapeutas.
 */
public class AplicacionEmpleado extends AplicacionClub
{
    public static void main(String[] args)
    {
        new AplicacionEmpleado().ejecutar();
    }

    @Override
    protected String getNombreAplicacion()
    {
        return "Aplicacion de empleados";
    }

    @Override
    protected boolean puedeEntrar(Usuario usuario)
    {
        return usuario instanceof Empleado;
    }

    @Override
    protected void abrirMenu(Club club, Usuario usuario)
    {
        new MenuEmpleado(club, (Empleado) usuario).mostrar();
    }
}
