package uniandes.dpoo.proyecto1.gui.graficas;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JPanel;

/**
 * Gráfica complementaria dibujada a mano con Java2D: un mapa de calor de la ocupación del club.
 *
 * Cada fila es un día de la semana y cada columna una hora. Entre más reservas y sesiones haya en una
 * casilla, más oscuro es el azul. Ninguna gráfica de JFreeChart que vimos hace exactamente esto, así que se
 * dibuja con fillRect y drawString, como en la clase de Java2D.
 *
 * Este panel solo dibuja: recibe la tabla ya calculada por GeneradorReportes.ocupacionPorDiaYHora.
 */
public class MapaOcupacion extends JPanel
{
    private static final String[] DIAS = { "Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado", "Domingo" };
    private static final Color VACIO = new Color(245, 247, 252);
    private static final Color LLENO = new Color(20, 60, 140);

    private static final int MARGEN_IZQUIERDO = 85;
    private static final int MARGEN_ARRIBA = 30;
    private static final int MARGEN_DERECHO = 20;
    private static final int MARGEN_ABAJO = 60;

    private int[][] ocupacion;
    private int horaApertura;
    private int maximo;

    public MapaOcupacion(int[][] ocupacion, int horaApertura)
    {
        this.ocupacion = ocupacion;
        this.horaApertura = horaApertura;
        setBackground(Color.WHITE);

        // El máximo sirve para saber qué tan oscura pintar cada casilla
        maximo = 0;
        for (int[] dia : ocupacion)
        {
            for (int valor : dia)
            {
                if (valor > maximo)
                {
                    maximo = valor;
                }
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g)
    {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int columnas = ocupacion[0].length;
        int ancho = (getWidth() - MARGEN_IZQUIERDO - MARGEN_DERECHO) / columnas;
        int alto = (getHeight() - MARGEN_ARRIBA - MARGEN_ABAJO) / 7;

        // Horas arriba
        g2.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
        g2.setColor(Color.DARK_GRAY);
        for (int c = 0; c < columnas; c++)
        {
            String hora = (horaApertura + c) + "h";
            int x = MARGEN_IZQUIERDO + c * ancho + (ancho - g2.getFontMetrics().stringWidth(hora)) / 2;
            g2.drawString(hora, x, MARGEN_ARRIBA - 8);
        }

        // Una fila por día
        for (int f = 0; f < 7; f++)
        {
            int y = MARGEN_ARRIBA + f * alto;
            g2.setColor(Color.DARK_GRAY);
            g2.drawString(DIAS[f], 10, y + alto / 2 + 4);

            for (int c = 0; c < columnas; c++)
            {
                int x = MARGEN_IZQUIERDO + c * ancho;
                int valor = ocupacion[f][c];
                Color color = colorPara(valor);
                g2.setColor(color);
                g2.fillRect(x, y, ancho, alto);
                g2.setColor(Color.WHITE);
                g2.drawRect(x, y, ancho, alto);

                if (valor > 0)
                {
                    // Texto blanco sobre las casillas oscuras para que se pueda leer
                    if (valor * 2 > maximo)
                    {
                        g2.setColor(Color.WHITE);
                    }
                    else
                    {
                        g2.setColor(Color.BLACK);
                    }
                    String texto = String.valueOf(valor);
                    FontMetrics medidas = g2.getFontMetrics();
                    g2.drawString(texto, x + (ancho - medidas.stringWidth(texto)) / 2, y + alto / 2 + 4);
                }
            }
        }

        dibujarConvencion(g2, MARGEN_ARRIBA + 7 * alto + 20);
    }

    /**
     * Mezcla el color vacío y el lleno según qué tan cerca está el valor del máximo.
     */
    private Color colorPara(int valor)
    {
        if (maximo == 0)
        {
            return VACIO;
        }
        double proporcion = (double) valor / maximo;
        int rojo = (int) (VACIO.getRed() + proporcion * (LLENO.getRed() - VACIO.getRed()));
        int verde = (int) (VACIO.getGreen() + proporcion * (LLENO.getGreen() - VACIO.getGreen()));
        int azul = (int) (VACIO.getBlue() + proporcion * (LLENO.getBlue() - VACIO.getBlue()));
        return new Color(rojo, verde, azul);
    }

    /**
     * La barra de abajo que explica los colores: de 0 al máximo.
     */
    private void dibujarConvencion(Graphics2D g2, int y)
    {
        int x = MARGEN_IZQUIERDO;
        int pasos = 10;
        g2.setColor(Color.DARK_GRAY);
        g2.drawString("Menos", x - 45, y + 12);
        for (int i = 0; i <= pasos; i++)
        {
            g2.setColor(colorPara(maximo * i / pasos));
            g2.fillRect(x + i * 20, y, 20, 15);
        }
        g2.setColor(Color.DARK_GRAY);
        g2.drawString("Más (" + maximo + " reservas o sesiones en la misma hora)", x + (pasos + 1) * 20 + 8, y + 12);
    }
}
