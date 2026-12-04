package uniandes.dpoo.proyecto1.tienda;

import uniandes.dpoo.proyecto1.excepciones.ReglaDominioException;

/**
 * Bono que se gana en un torneo recreativo. Se guarda en el usuario y se usa una sola vez en una compra de la
 * tienda o la cafetería. No se puede usar junto con un código de descuento.
 */
public class BonoDescuento
{
    private String codigo;
    private double porcentaje;
    private String nombreTorneo;
    private boolean usado;

    public BonoDescuento(String codigo, double porcentaje, String nombreTorneo)
    {
        this.codigo = codigo;
        this.porcentaje = porcentaje;
        this.nombreTorneo = nombreTorneo;
        this.usado = false;
    }

    public String getCodigo()
    {
        return codigo;
    }

    public double getPorcentaje()
    {
        return porcentaje;
    }

    public String getNombreTorneo()
    {
        return nombreTorneo;
    }

    public boolean isUsado()
    {
        return usado;
    }

    /**
     * Pone el estado sin revisar reglas. Solo la usa la persistencia al cargar.
     */
    public void setUsado(boolean usado)
    {
        this.usado = usado;
    }

    /**
     * RF-S-18 - Usar un bono en una compra
     *
     * Marca el bono como usado. Un bono que ya se usó no se puede volver a usar.
     *
     * Reglas: RN-48
     */
    public void usar() throws ReglaDominioException
    {
        if (usado)
        {
            throw new ReglaDominioException("RN-48", "El bono " + codigo + " ya fue usado");
        }
        usado = true;
    }
}
