package uniandes.dpoo.proyecto1.interfaz;

import uniandes.dpoo.proyecto1.administracion.Club;
import uniandes.dpoo.proyecto1.usuarios.Invitado;
import uniandes.dpoo.proyecto1.usuarios.Socio;
import uniandes.dpoo.proyecto1.usuarios.Usuario;

/**
 * Aplicación de los usuarios finales: socios y jugadores. También la usan los invitados (estudiantes y
 * externos), que solo pueden jugar torneos y comprar.
 */
public class AplicacionSocio extends AplicacionClub
{
    public static void main(String[] args)
    {
        new AplicacionSocio().ejecutar();
    }

    @Override
    protected String getNombreAplicacion()
    {
        return "Aplicacion de socios y jugadores";
    }

    @Override
    protected boolean puedeEntrar(Usuario usuario)
    {
        return usuario instanceof Socio || usuario instanceof Invitado;
    }

    @Override
    protected void abrirMenu(Club club, Usuario usuario)
    {
        if (usuario instanceof Socio)
        {
            new MenuSocio(club, (Socio) usuario).mostrar();
        }
        else
        {
            new MenuInvitado(club, (Invitado) usuario).mostrar();
        }
    }
}
