package uniandes.dpoo.proyecto1.interfaz;

import uniandes.dpoo.proyecto1.administracion.Club;
import uniandes.dpoo.proyecto1.usuarios.Invitado;

/**
 * Lo que puede hacer un invitado (estudiante o externo): jugar torneos internos y comprar en la tienda o la
 * cafetería, donde puede usar los bonos que gane.
 */
public class MenuInvitado
{
    private Club club;
    private Invitado invitado;

    public MenuInvitado(Club club, Invitado invitado)
    {
        this.club = club;
        this.invitado = invitado;
    }

    public void mostrar()
    {
        boolean seguir = true;
        while (seguir)
        {
            Entrada.titulo(invitado.getRol() + ": " + invitado.getNombre());
            int opcion = Entrada.menu(new String[] {
                "Torneos internos                         (RF-S-15 a RF-S-18)",
                "Comprar en la tienda                     (RF-S-12)",
                "Comprar en la cafeteria                  (RF-S-13)" }, "Cerrar sesion");

            switch (opcion)
            {
                case 1: OpcionesTorneos.menuJugador(club, invitado); break;
                case 2: OpcionesComunes.comprarEnTienda(club, invitado); break;
                case 3: OpcionesComunes.comprarEnCafeteria(club, invitado); break;
                default: seguir = false;
            }
        }
    }
}
