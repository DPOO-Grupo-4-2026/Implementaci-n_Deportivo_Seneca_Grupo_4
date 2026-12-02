package uniandes.dpoo.proyecto1.interfaz;

import uniandes.dpoo.proyecto1.administracion.Club;
import uniandes.dpoo.proyecto1.usuarios.Administrador;
import uniandes.dpoo.proyecto1.usuarios.Usuario;

/**
 * Aplicación del administrador del club.
 */
public class AplicacionAdministrador extends AplicacionClub
{
    public static void main(String[] args)
    {
        new AplicacionAdministrador().ejecutar();
    }

    @Override
    protected String getNombreAplicacion()
    {
        return "Aplicacion del administrador";
    }

    @Override
    protected boolean puedeEntrar(Usuario usuario)
    {
        return usuario instanceof Administrador;
    }

    @Override
    protected boolean permiteReiniciar()
    {
        return true;
    }

    @Override
    protected void abrirMenu(Club club, Usuario usuario)
    {
        new MenuAdministrador(club, (Administrador) usuario).mostrar();
    }
}
