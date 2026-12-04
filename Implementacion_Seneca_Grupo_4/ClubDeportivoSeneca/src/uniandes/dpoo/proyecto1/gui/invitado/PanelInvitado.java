package uniandes.dpoo.proyecto1.gui.invitado;

import uniandes.dpoo.proyecto1.administracion.Club;
import uniandes.dpoo.proyecto1.gui.AccionesComunes;
import uniandes.dpoo.proyecto1.gui.AccionesTorneos;
import uniandes.dpoo.proyecto1.gui.PanelRol;
import uniandes.dpoo.proyecto1.gui.VentanaPrincipal;
import uniandes.dpoo.proyecto1.usuarios.Invitado;

/**
 * La pantalla del invitado (estudiante o externo): jugar los torneos internos, ver sus bonos y comprar en la
 * tienda y la cafetería, donde puede usar los bonos que gane. Es el equivalente en Swing de MenuInvitado.
 *
 * Un invitado no es ni socio ni empleado, por eso solo tiene estas dos secciones. Las operaciones de torneos y
 * de compra viven en AccionesTorneos y AccionesComunes, que también usan los otros paneles.
 */
public class PanelInvitado extends PanelRol
{
    private Invitado invitado;
    private AccionesComunes comunes;
    private AccionesTorneos torneos;

    public PanelInvitado(VentanaPrincipal ventana, Club club, Invitado invitado)
    {
        super(ventana, club, invitado.getRol() + ": " + invitado.getNombre());
        this.invitado = invitado;
        this.comunes = new AccionesComunes(club, resultado, this);
        this.torneos = new AccionesTorneos(club, resultado, this, invitado);

        agregarSeccion("Torneos internos");
        agregarOpcion("Ver torneos (RF-S-17)", "VER_TORNEOS");
        agregarOpcion("Ver historial de un torneo (RF-S-17)", "HISTORIAL_TORNEO");
        agregarOpcion("Inscribirme en un torneo (RF-S-15)", "INSCRIBIR_TORNEO");
        agregarOpcion("Retirarme de un torneo (RF-S-16)", "RETIRAR_TORNEO");
        agregarOpcion("Mis bonos de descuento (RF-S-18)", "BONOS_TORNEO");
        agregarSeccion("Tienda y cafetería");
        agregarOpcion("Comprar en la tienda (RF-S-12)", "TIENDA");
        agregarOpcion("Comprar en la cafetería (RF-S-13)", "CAFETERIA");

        resultado.titulo("Bienvenido, " + invitado.getNombre());
        resultado.linea("Escoja una opción a la izquierda.");
    }

    @Override
    protected void ejecutarOpcion(String comando)
    {
        switch (comando)
        {
            case "VER_TORNEOS": torneos.verTorneos(); break;
            case "HISTORIAL_TORNEO": torneos.verHistorial(); break;
            case "INSCRIBIR_TORNEO": torneos.inscribirse(); break;
            case "RETIRAR_TORNEO": torneos.retirarse(); break;
            case "BONOS_TORNEO": torneos.verBonos(); break;
            case "TIENDA": comunes.comprarEnTienda(invitado); break;
            case "CAFETERIA": comunes.comprarEnCafeteria(invitado); break;
        }
    }
}
