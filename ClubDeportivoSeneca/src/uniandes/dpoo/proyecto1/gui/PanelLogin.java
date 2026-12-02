package uniandes.dpoo.proyecto1.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/**
 * La pantalla de entrada: login, clave y tres botones. El panel no autentica a nadie; le pasa los datos a
 * la ventana, que se los pasa al club.
 */
public class PanelLogin extends JPanel implements ActionListener
{
    private static final String ENTRAR = "ENTRAR";
    private static final String USUARIOS = "USUARIOS";
    private static final String EJEMPLO = "EJEMPLO";
    private static final String PRUEBAS = "PRUEBAS";

    private VentanaPrincipal ventana;
    private JTextField campoLogin;
    private JPasswordField campoClave;

    public PanelLogin(VentanaPrincipal ventana)
    {
        this.ventana = ventana;
        // GridBagLayout sin restricciones deja el formulario centrado en la ventana
        setLayout(new GridBagLayout());

        JPanel caja = new JPanel(new BorderLayout(10, 10));
        caja.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(30, 60, 110), 2),
                BorderFactory.createEmptyBorder(20, 30, 20, 30)));

        JLabel titulo = new JLabel("Club Deportivo Séneca", JLabel.CENTER);
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 22f));
        caja.add(titulo, BorderLayout.NORTH);

        JPanel formulario = new JPanel(new GridLayout(2, 2, 8, 8));
        formulario.add(new JLabel("Login:"));
        campoLogin = new JTextField(15);
        formulario.add(campoLogin);
        formulario.add(new JLabel("Clave:"));
        campoClave = new JPasswordField(15);
        campoClave.setActionCommand(ENTRAR);
        campoClave.addActionListener(this); // Enter en la clave también entra
        formulario.add(campoClave);
        caja.add(formulario, BorderLayout.CENTER);

        JPanel botones = new JPanel(new GridLayout(2, 1, 5, 5));
        JPanel fila1 = new JPanel(new FlowLayout());
        fila1.add(crearBoton("Entrar", ENTRAR));
        fila1.add(crearBoton("Usuarios de ejemplo", USUARIOS));
        JPanel fila2 = new JPanel(new FlowLayout());
        fila2.add(crearBoton("Volver al club de ejemplo", EJEMPLO));
        fila2.add(crearBoton("Cargar datos de prueba", PRUEBAS));
        botones.add(fila1);
        botones.add(fila2);
        caja.add(botones, BorderLayout.SOUTH);

        add(caja);
    }

    private JButton crearBoton(String texto, String comando)
    {
        JButton boton = new JButton(texto);
        boton.setActionCommand(comando);
        boton.addActionListener(this);
        return boton;
    }

    public void limpiar()
    {
        campoLogin.setText("");
        campoClave.setText("");
    }

    @Override
    public void actionPerformed(ActionEvent e)
    {
        String comando = e.getActionCommand();
        if (comando.equals(ENTRAR))
        {
            ventana.iniciarSesion(campoLogin.getText().trim(), new String(campoClave.getPassword()));
        }
        else if (comando.equals(USUARIOS))
        {
            mostrarUsuariosDeEjemplo();
        }
        else if (comando.equals(EJEMPLO))
        {
            ventana.reiniciar(false);
        }
        else if (comando.equals(PRUEBAS))
        {
            ventana.reiniciar(true);
        }
    }

    private void mostrarUsuariosDeEjemplo()
    {
        String texto = "Socios:  sofia / sofia123   valentina / vale123   mateo / mateo123   andres / andres123\n"
                + "Entrenadores:  ent1 / ent123   ent2 / ent123   ent3 / ent123\n"
                + "Fisioterapeutas:  fis1 / fis123   fis2 / fis123\n"
                + "Administradora:  admin / admin123\n"
                + "Jugadores de fútbol: jugA1 ... jugA12 y jugB1 ... jugB12, clave: clave";
        JOptionPane.showMessageDialog(this, texto, "Usuarios de ejemplo (login / clave)", JOptionPane.INFORMATION_MESSAGE);
    }
}
