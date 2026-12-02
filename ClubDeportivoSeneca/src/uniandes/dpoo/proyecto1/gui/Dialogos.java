package uniandes.dpoo.proyecto1.gui;

import java.awt.Component;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import javax.swing.JOptionPane;

/**
 * Las preguntas cortas que la aplicación le hace al usuario, en ventanas emergentes (JOptionPane). Es lo
 * que en la consola hacía la clase Entrada.
 *
 * Todas devuelven null (o -1 al escoger de una lista) si la persona cancela, y así cada opción sabe que
 * tiene que parar. Si escriben algo que no sirve, se avisa y se vuelve a preguntar.
 */
public class Dialogos
{
    public static String texto(Component padre, String pregunta)
    {
        String respuesta = JOptionPane.showInputDialog(padre, pregunta);
        if (respuesta == null)
        {
            return null;
        }
        return respuesta.trim();
    }

    /**
     * Pide un número entero entre minimo y maximo.
     */
    public static Integer entero(Component padre, String pregunta, int minimo, int maximo)
    {
        while (true)
        {
            String texto = texto(padre, pregunta + " (" + minimo + " a " + maximo + ")");
            if (texto == null)
            {
                return null;
            }
            try
            {
                int numero = Integer.parseInt(texto);
                if (numero >= minimo && numero <= maximo)
                {
                    return numero;
                }
            }
            catch (NumberFormatException e)
            {
                // No era un número; se avisa abajo y se vuelve a pedir
            }
            error(padre, "Escriba un número entre " + minimo + " y " + maximo + ".");
        }
    }

    /**
     * Un número que se puede dejar vacío, como la nota de desempeño. Vacío o cancelar devuelven null.
     */
    public static Integer enteroOpcional(Component padre, String pregunta, int minimo, int maximo)
    {
        while (true)
        {
            String texto = texto(padre, pregunta + " (" + minimo + " a " + maximo + ", vacío si no aplica)");
            if (texto == null || texto.isEmpty())
            {
                return null;
            }
            try
            {
                int numero = Integer.parseInt(texto);
                if (numero >= minimo && numero <= maximo)
                {
                    return numero;
                }
            }
            catch (NumberFormatException e)
            {
                // Se vuelve a pedir
            }
            error(padre, "Escriba un número entre " + minimo + " y " + maximo + ", o déjelo vacío.");
        }
    }

    /**
     * Pide una fecha AAAA-MM-DD. El campo aparece con la fecha de hoy para no tener que escribirla.
     */
    public static LocalDate fecha(Component padre, String pregunta)
    {
        while (true)
        {
            String texto = (String) JOptionPane.showInputDialog(padre, pregunta + " (AAAA-MM-DD)", "Fecha", JOptionPane.QUESTION_MESSAGE, null,
                    null, LocalDate.now().toString());
            if (texto == null)
            {
                return null;
            }
            try
            {
                return LocalDate.parse(texto.trim());
            }
            catch (DateTimeParseException e)
            {
                error(padre, "Fecha no válida. Ejemplo: " + LocalDate.now());
            }
        }
    }

    /**
     * Pide una hora HH:MM, por ejemplo 07:30.
     */
    public static LocalTime hora(Component padre, String pregunta)
    {
        while (true)
        {
            String texto = texto(padre, pregunta + " (HH:MM)");
            if (texto == null)
            {
                return null;
            }
            try
            {
                return LocalTime.parse(texto);
            }
            catch (DateTimeParseException e)
            {
                error(padre, "Hora no válida. Ejemplo: 07:30");
            }
        }
    }

    /**
     * Muestra una lista desplegable y devuelve la posición escogida, o -1 si cancelan o la lista está vacía.
     */
    public static int escoger(Component padre, String pregunta, List<String> opciones)
    {
        if (opciones.isEmpty())
        {
            JOptionPane.showMessageDialog(padre, "No hay nada para escoger.");
            return -1;
        }
        Object escogida = JOptionPane.showInputDialog(padre, pregunta, "Escoger", JOptionPane.QUESTION_MESSAGE, null,
                opciones.toArray(), opciones.get(0));
        if (escogida == null)
        {
            return -1;
        }
        return opciones.indexOf(escogida);
    }

    /**
     * Escoger entre unos pocos botones, por ejemplo "Aprobar" o "Rechazar". Devuelve -1 si cierran la ventana.
     */
    public static int escogerBoton(Component padre, String pregunta, String[] botones)
    {
        return JOptionPane.showOptionDialog(padre, pregunta, "Escoger", JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null,
                botones, botones[0]);
    }

    public static boolean confirmar(Component padre, String pregunta)
    {
        return JOptionPane.showConfirmDialog(padre, pregunta, "Confirmar", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    public static void error(Component padre, String mensaje)
    {
        JOptionPane.showMessageDialog(padre, mensaje, "Atención", JOptionPane.WARNING_MESSAGE);
    }
}
