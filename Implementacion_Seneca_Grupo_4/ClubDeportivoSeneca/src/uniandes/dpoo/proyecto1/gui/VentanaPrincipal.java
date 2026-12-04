package uniandes.dpoo.proyecto1.gui;

import java.awt.CardLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.io.IOException;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import uniandes.dpoo.proyecto1.administracion.Club;
import uniandes.dpoo.proyecto1.excepciones.ReglaDominioException;
import uniandes.dpoo.proyecto1.gui.administrador.PanelAdministrador;
import uniandes.dpoo.proyecto1.gui.empleado.PanelEmpleado;
import uniandes.dpoo.proyecto1.gui.invitado.PanelInvitado;
import uniandes.dpoo.proyecto1.gui.socio.PanelSocio;
import uniandes.dpoo.proyecto1.persistencia.PersistenciaClub;
import uniandes.dpoo.proyecto1.persistencia.PersistenciaTorneos;
import uniandes.dpoo.proyecto1.usuarios.Administrador;
import uniandes.dpoo.proyecto1.usuarios.Empleado;
import uniandes.dpoo.proyecto1.usuarios.Invitado;
import uniandes.dpoo.proyecto1.usuarios.Socio;
import uniandes.dpoo.proyecto1.usuarios.Usuario;

/**
 * La ventana de la aplicación gráfica. Aquí empieza todo en el Proyecto 3.
 *
 * Igual que la consola, al arrancar carga datos/club.txt o, si no existe, datos/club_ejemplo.txt. La ventana
 * tiene un CardLayout con dos tarjetas: el login y la pantalla del rol de quien entró. Cada vez que alguien
 * cierra sesión o se cierra la ventana, el club se guarda en datos/club.txt.
 *
 * La ventana no conoce las reglas del club: solo carga, guarda y decide qué panel mostrar.
 */
public class VentanaPrincipal extends JFrame
{
    private static final File ARCHIVO = new File("datos/club.txt");
    private static final File ARCHIVO_EJEMPLO = new File("datos/club_ejemplo.txt");
    private static final File ARCHIVO_PRUEBAS = new File("datos/club_pruebas.txt");
    private static final File ARCHIVO_TORNEOS = new File("datos/torneos.txt");

    private static final String TARJETA_LOGIN = "LOGIN";
    private static final String TARJETA_ROL = "ROL";

    private Club club;
    private PersistenciaClub persistencia;
    private PersistenciaTorneos persistenciaTorneos = new PersistenciaTorneos();

    private CardLayout tarjetas;
    private JPanel contenido;
    private PanelLogin panelLogin;
    private PanelRol panelRol;

    public VentanaPrincipal(Club club, PersistenciaClub persistencia)
    {
        this.club = club;
        this.persistencia = persistencia;

        setTitle("Club Deportivo Séneca");
        setSize(1150, 720);
        setLocationRelativeTo(null);

        tarjetas = new CardLayout();
        contenido = new JPanel(tarjetas);
        panelLogin = new PanelLogin(this);
        contenido.add(panelLogin, TARJETA_LOGIN);
        add(contenido);

        // Al cerrar la ventana se guarda antes de salir
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter()
        {
            @Override
            public void windowClosing(WindowEvent e)
            {
                guardarClub();
                System.exit(0);
            }
        });
    }

    public static void main(String[] args)
    {
        PersistenciaClub persistencia = new PersistenciaClub();
        PersistenciaTorneos persistenciaTorneos = new PersistenciaTorneos();

        File archivo = ARCHIVO;

        if (!archivo.exists())
        {
            archivo = ARCHIVO_EJEMPLO;
        }

        try
        {
            Club club = persistencia.cargar(archivo);

            if (ARCHIVO_TORNEOS.exists())
            {
                persistenciaTorneos.cargar(club, ARCHIVO_TORNEOS);
            }

            VentanaPrincipal ventana = new VentanaPrincipal(club, persistencia);
            ventana.persistenciaTorneos = persistenciaTorneos;
            ventana.setVisible(true);
        }
        catch (IOException e)
        {
            JOptionPane.showMessageDialog(null, "No se pudo cargar el club: " + e.getMessage());
        }
    }

    public Club getClub()
    {
        return club;
    }

    /**
     * RF-S-01, RF-E-01, RF-A-01 - Autenticarse
     *
     * El club revisa login y clave. Si los acepta, se arma el panel del rol que le toca y se muestra.
     */
    public void iniciarSesion(String login, String clave)
    {
        Usuario usuario;
        try
        {
            usuario = club.autenticar(login, clave);
        }
        catch (ReglaDominioException e)
        {
            Dialogos.error(this, e.getMessage());
            return;
        }

        // Se decide el panel por la clase real del usuario, no solo por el texto del rol, para no convertir
        // un Invitado en Empleado (antes los estudiantes y externos caían en el último else).
        if (usuario instanceof Socio)
        {
            panelRol = new PanelSocio(this, club, (Socio) usuario);
        }
        else if (usuario instanceof Administrador)
        {
            panelRol = new PanelAdministrador(this, club, (Administrador) usuario);
        }
        else if (usuario instanceof Empleado)
        {
            // Entrenador o fisioterapeuta: los dos son empleados
            panelRol = new PanelEmpleado(this, club, (Empleado) usuario);
        }
        else if (usuario instanceof Invitado)
        {
            // Estudiante o externo
            panelRol = new PanelInvitado(this, club, (Invitado) usuario);
        }
        else
        {
            Dialogos.error(this, "El rol \"" + usuario.getRol() + "\" no tiene una pantalla en la aplicación.");
            return;
        }
        contenido.add(panelRol, TARJETA_ROL);
        tarjetas.show(contenido, TARJETA_ROL);
    }

    public void cerrarSesion()
    {
        guardarClub();
        contenido.remove(panelRol);
        panelRol = null;
        panelLogin.limpiar();
        tarjetas.show(contenido, TARJETA_LOGIN);
    }

    private void guardarClub()
    {
        try
        {
            persistencia.guardar(club, ARCHIVO);

            persistenciaTorneos.guardar(club, ARCHIVO_TORNEOS);
        }
        catch (IOException e)
        {
            Dialogos.error(this, "No se pudieron guardar los datos: " + e.getMessage());
        }
    }

    /**
     * Solo la sesión del administrador puede reiniciar el club (igual que en la consola, donde únicamente
     * AplicacionAdministrador lo permite). El PanelAdministrador es quien ofrece la opción.
     */
    public void reiniciar(boolean conDatosDePrueba, Usuario quien)
    {
        if (!(quien instanceof Administrador))
        {
            Dialogos.error(this, "Solo el administrador puede reiniciar el club.");
            return;
        }
        reiniciar(conDatosDePrueba);
    }

    /**
     * Vuelve a empezar con el club de ejemplo o con el de pruebas (el que tiene datos para las gráficas)
     * y lo guarda encima de lo que había.
     */
    private void reiniciar(boolean conDatosDePrueba)
    {
        File archivo = ARCHIVO_EJEMPLO;

        if (conDatosDePrueba)
        {
            archivo = ARCHIVO_PRUEBAS;
        }

        if (!Dialogos.confirmar(this, "Se pierde lo que se ha hecho y se carga " + archivo.getPath() + ". ¿Seguro?"))
        {
            return;
        }

        try
        {
            club = persistencia.cargar(archivo);

            guardarClub();

            JOptionPane.showMessageDialog(this, "Se cargó " + archivo.getPath() + ". Vuelva a iniciar sesión.");

            // Los paneles de la sesión actual siguen apuntando al club anterior: se vuelve al login
            if (panelRol != null)
            {
                cerrarSesion();
            }
        }
        catch (IOException e)
        {
            Dialogos.error(this, "No se pudo cargar " + archivo.getPath() + ": " + e.getMessage());
        }
    }
}
