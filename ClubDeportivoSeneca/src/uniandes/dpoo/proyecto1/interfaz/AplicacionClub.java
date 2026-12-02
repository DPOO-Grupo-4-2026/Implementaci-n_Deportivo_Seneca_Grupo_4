package uniandes.dpoo.proyecto1.interfaz;

import java.io.File;
import java.io.IOException;
import uniandes.dpoo.proyecto1.administracion.Club;
import uniandes.dpoo.proyecto1.excepciones.ReglaDominioException;
import uniandes.dpoo.proyecto1.persistencia.PersistenciaClub;
import uniandes.dpoo.proyecto1.persistencia.PersistenciaTorneos;
import uniandes.dpoo.proyecto1.usuarios.Usuario;

/**
 * Lo que tienen en común las tres aplicaciones del club (socio/jugador, empleado y administrador).
 *
 * Al arrancar carga el club de datos/club.txt. Si ese archivo todavía no existe, carga el club de ejemplo de
 * datos/club_ejemplo.txt. Luego da la bienvenida y pide el login. Cada aplicación dice quién puede entrar y qué
 * menú le abre (AplicacionSocio, AplicacionEmpleado, AplicacionAdministrador, cada una con su main). Cada vez
 * que alguien cierra sesión, el club se guarda en datos/club.txt, así que lo que se haga queda para la próxima
 * vez.
 */
public abstract class AplicacionClub
{
    private static final File ARCHIVO = new File("datos/club.txt");
    private static final File ARCHIVO_EJEMPLO = new File("datos/club_ejemplo.txt");
    private static final File ARCHIVO_TORNEOS = new File("datos/torneos.txt");

    private Club club;
    private PersistenciaClub persistencia;
    private PersistenciaTorneos persistenciaTorneos;

    protected AplicacionClub()
    {
        persistencia = new PersistenciaClub();
        persistenciaTorneos = new PersistenciaTorneos();
    }

    /**
     * Nombre de la aplicación, para el título de bienvenida. Ej: "Aplicacion de socios y jugadores".
     */
    protected abstract String getNombreAplicacion();

    /**
     * Dice si este tipo de usuario puede usar esta aplicación.
     */
    protected abstract boolean puedeEntrar(Usuario usuario);

    /**
     * Abre el menú que le corresponde al usuario que acaba de entrar.
     */
    protected abstract void abrirMenu(Club club, Usuario usuario);

    /**
     * Si en la bienvenida aparece la opción de volver al club de ejemplo. Borra todo lo hecho, así que por
     * defecto no aparece; solo la aplicación del administrador la muestra.
     */
    protected boolean permiteReiniciar()
    {
        return false;
    }

    /**
     * Lo que hace cada main: cargar el club y, si se pudo, mostrar la bienvenida.
     */
    protected void ejecutar()
    {
        if (cargarClub())
        {
            iniciar();
        }
    }

    /**
     * Carga el club guardado, o el de ejemplo si todavía no hay nada guardado. Devuelve false si no pudo
     * cargar ninguno de los dos.
     */
    private boolean cargarClub()
    {
        File archivo = ARCHIVO;
        if (!archivo.exists())
        {
            archivo = ARCHIVO_EJEMPLO;
        }
        try
        {
            club = persistencia.cargar(archivo);
            // Los torneos se cargan después del club: buscan equipos y jugadores que ya deben existir.
            // Solo se cargan si se cargó el club guardado (club.txt); con el club de ejemplo se empieza sin
            // torneos. En reiniciar() no hace falta borrar torneos.txt: guardarClub() lo escribe vacío.
            if (archivo == ARCHIVO)
            {
                persistenciaTorneos.cargar(club, ARCHIVO_TORNEOS);
            }
            Entrada.aviso("Se cargo el club de " + archivo.getPath() + ".");
            return true;
        }
        catch (IOException e)
        {
            Entrada.aviso("No se pudo cargar el club: " + e.getMessage());
            return false;
        }
    }

    private void guardarClub()
    {
        try
        {
            persistencia.guardar(club, ARCHIVO);
            persistenciaTorneos.guardar(club, ARCHIVO_TORNEOS);
            Entrada.aviso("Cambios guardados en " + ARCHIVO.getPath() + ".");
        }
        catch (IOException e)
        {
            Entrada.aviso("No se pudo guardar el club: " + e.getMessage());
        }
    }

    private void iniciar()
    {
        boolean seguir = true;
        while (seguir)
        {
            Entrada.titulo("Bienvenido al " + club.getNombre() + " - " + getNombreAplicacion());
            Entrada.linea("Horario: " + club.getHoraApertura() + " a " + club.getHoraCierre());
            String[] opciones;
            if (permiteReiniciar())
            {
                opciones = new String[] { "Iniciar sesion", "Ver los usuarios de ejemplo", "Volver a empezar con el club de ejemplo" };
            }
            else
            {
                opciones = new String[] { "Iniciar sesion", "Ver los usuarios de ejemplo" };
            }
            int opcion = Entrada.menu(opciones, "Salir");

            if (opcion == 1)
            {
                iniciarSesion();
            }
            else if (opcion == 2)
            {
                mostrarUsuariosDeEjemplo();
            }
            else if (opcion == 3)
            {
                reiniciar();
            }
            else
            {
                seguir = false;
            }
        }
        guardarClub();
        Entrada.aviso("Hasta pronto.");
    }

    /**
     * RF-S-01, RF-E-01, RF-A-01 - Autenticarse
     *
     * Pide login y clave. Si el club los acepta y el usuario puede usar esta aplicación, le abre su menú.
     */
    private void iniciarSesion()
    {
        Entrada.subtitulo("Iniciar sesion");
        String login = Entrada.texto("Login");
        String clave = Entrada.texto("Clave");
        Usuario usuario;
        try
        {
            usuario = club.autenticar(login, clave);
        }
        catch (ReglaDominioException e)
        {
            Entrada.rechazo(e);
            Entrada.pausa();
            return;
        }

        if (!puedeEntrar(usuario))
        {
            Entrada.aviso("Un usuario de tipo " + usuario.getRol() + " no puede usar la " + getNombreAplicacion() + ".");
            Entrada.pausa();
            return;
        }

        Entrada.exito("Hola, " + usuario.getNombre() + ". Entraste como " + usuario.getRol() + ".");
        abrirMenu(club, usuario);
        guardarClub();
    }

    private void mostrarUsuariosDeEjemplo()
    {
        Entrada.subtitulo("Usuarios de ejemplo (login / clave)");
        Entrada.linea("Socios:          sofia / sofia123      valentina / vale123");
        Entrada.linea("                 mateo / mateo123      andres / andres123");
        Entrada.linea("Entrenadores:    ent1 / ent123 (Carlos)   ent2 / ent123 (Diana)   ent3 / ent123 (Felipe)");
        Entrada.linea("Fisioterapeutas: fis1 / fis123 (Paula)   fis2 / fis123 (Jorge)");
        Entrada.linea("Administradora:  admin / admin123 (Laura)");
        Entrada.linea("Jugadores de los equipos de futbol: jugA1 ... jugA12 y jugB1 ... jugB12, clave: clave");
        Entrada.pausa();
    }

    /**
     * Vuelve al club de ejemplo y lo guarda encima de lo que había.
     */
    private void reiniciar()
    {
        if (Entrada.confirmar("Se pierde todo lo que se ha hecho y se vuelve al club de ejemplo. Seguro?"))
        {
            try
            {
                club = persistencia.cargar(ARCHIVO_EJEMPLO);
                guardarClub();
            }
            catch (IOException e)
            {
                Entrada.aviso("No se pudo cargar el club de ejemplo: " + e.getMessage());
            }
        }
    }
}
