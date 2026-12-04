package uniandes.dpoo.proyecto1.gui;

import java.awt.Component;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import uniandes.dpoo.proyecto1.administracion.Club;
import uniandes.dpoo.proyecto1.administracion.GeneradorReportes;
import uniandes.dpoo.proyecto1.conjunto.Equipo;
import uniandes.dpoo.proyecto1.conjunto.Partido;
import uniandes.dpoo.proyecto1.conjunto.PartidoInterno;
import uniandes.dpoo.proyecto1.entrenamiento.EstadoAsistencia;
import uniandes.dpoo.proyecto1.entrenamiento.RegistroAsistencia;
import uniandes.dpoo.proyecto1.entrenamiento.SesionEntrenamiento;
import uniandes.dpoo.proyecto1.excepciones.ReglaDominioException;
import uniandes.dpoo.proyecto1.tienda.Alergeno;
import uniandes.dpoo.proyecto1.tienda.BonoDescuento;
import uniandes.dpoo.proyecto1.tienda.CodigoDescuento;
import uniandes.dpoo.proyecto1.tienda.Existencia;
import uniandes.dpoo.proyecto1.tienda.LineaVenta;
import uniandes.dpoo.proyecto1.tienda.TipoUbicacion;
import uniandes.dpoo.proyecto1.tienda.UbicacionInventario;
import uniandes.dpoo.proyecto1.tienda.Venta;
import uniandes.dpoo.proyecto1.tienda.VentaCafeteria;
import uniandes.dpoo.proyecto1.tienda.VentaTienda;
import uniandes.dpoo.proyecto1.usuarios.PerfilJugador;
import uniandes.dpoo.proyecto1.usuarios.Usuario;

/**
 * Lo que hacen igual dos o tres roles: comprar, escoger un equipo, programar un partido, ver un historial y
 * consultar la asistencia de un jugador. Es la versión gráfica de OpcionesComunes de la consola.
 */
public class AccionesComunes
{
    private Club club;
    private PanelResultado salida;
    private Component padre;

    public AccionesComunes(Club club, PanelResultado salida, Component padre)
    {
        this.club = club;
        this.salida = salida;
        this.padre = padre;
    }

    // ------------------------------------------------------------------
    // Equipos y partidos
    // ------------------------------------------------------------------

    /**
     * Muestra los equipos activos del club y devuelve el escogido, o null si la persona cancela.
     */
    public Equipo escogerEquipo(String pregunta)
    {
        List<Equipo> activos = new ArrayList<Equipo>();
        List<String> nombres = new ArrayList<String>();
        for (Equipo equipo : club.getEquipos())
        {
            if (equipo.isActivo())
            {
                activos.add(equipo);
                nombres.add(Formato.nombreEquipo(equipo));
            }
        }
        int posicion = Dialogos.escoger(padre, pregunta, nombres);
        if (posicion < 0)
        {
            return null;
        }
        return activos.get(posicion);
    }

    /**
     * RF-E-05, RF-A-07 - Registrar (programar) un partido interno
     *
     * Se escogen los dos equipos y la fecha. El club revisa que sean del mismo deporte y categoría y que cada
     * uno tenga el mínimo de jugadores habilitados.
     */
    public void programarPartidoInterno()
    {
        salida.titulo("Programar un partido interno");
        Equipo local = escogerEquipo("Equipo local");
        if (local == null)
        {
            return;
        }
        Equipo visitante = escogerEquipo("Equipo visitante");
        if (visitante == null)
        {
            return;
        }
        LocalDate fecha = Dialogos.fecha(padre, "Fecha del partido");
        if (fecha == null)
        {
            return;
        }
        try
        {
            PartidoInterno partido = club.programarPartidoInterno(club.siguienteIdPartidoInterno(), local, visitante, fecha);
            salida.exito("Partido programado: " + Formato.partido(partido));
        }
        catch (ReglaDominioException e)
        {
            salida.rechazo(e);
        }
    }

    /**
     * RF-A-07 - Consultar el historial de partidos de un equipo
     */
    public void historialDeEquipo()
    {
        Equipo equipo = escogerEquipo("¿De qué equipo quiere ver los partidos?");
        if (equipo == null)
        {
            return;
        }
        List<Partido> partidos = new GeneradorReportes(club).resultadosDeEquipo(equipo);
        salida.titulo("Partidos de " + equipo.getNombre());
        if (partidos.isEmpty())
        {
            salida.linea("Todavía no tiene partidos jugados.");
        }
        for (Partido partido : partidos)
        {
            salida.linea(Formato.partido(partido));
        }
    }

    /**
     * RF-E-09, RF-A-11 - Consultar asistencia y desempeño acumulado
     *
     * Se escoge un jugador que haya sido convocado alguna vez y un periodo; el reporte cuenta cuántas veces
     * asistió, faltó o llegó tarde.
     */
    public void consultarAsistencia()
    {
        List<PerfilJugador> convocados = new ArrayList<PerfilJugador>();
        List<String> nombres = new ArrayList<String>();
        for (SesionEntrenamiento sesion : club.getSesiones())
        {
            for (RegistroAsistencia registro : sesion.getRegistros())
            {
                if (!convocados.contains(registro.getJugador()))
                {
                    convocados.add(registro.getJugador());
                    nombres.add(registro.getJugador().getUsuario().getNombre());
                }
            }
        }
        int posicion = Dialogos.escoger(padre, "¿De qué jugador?", nombres);
        if (posicion < 0)
        {
            return;
        }
        PerfilJugador jugador = convocados.get(posicion);
        LocalDate desde = Dialogos.fecha(padre, "Desde");
        LocalDate hasta = Dialogos.fecha(padre, "Hasta");
        if (desde == null || hasta == null)
        {
            return;
        }
        Map<EstadoAsistencia, Integer> conteo = new GeneradorReportes(club).asistenciaDeJugador(jugador, desde, hasta);
        salida.titulo("Asistencia de " + jugador.getUsuario().getNombre() + " del " + desde + " al " + hasta);
        for (EstadoAsistencia estado : EstadoAsistencia.values())
        {
            Integer veces = conteo.get(estado);
            if (veces == null)
            {
                veces = 0;
            }
            salida.linea(Formato.bonito(estado) + ": " + veces);
        }
        salida.subtitulo("Notas de desempeño");
        for (SesionEntrenamiento sesion : club.getSesiones())
        {
            for (RegistroAsistencia registro : sesion.getRegistros())
            {
                if (registro.getJugador() == jugador && registro.getNotaDesempeno() != null)
                {
                    salida.linea(sesion.getId() + " (" + sesion.getFecha() + "): " + registro.getNotaDesempeno());
                }
            }
        }
    }

    // ------------------------------------------------------------------
    // Compras
    // ------------------------------------------------------------------

    private UbicacionInventario buscarUbicacion(TipoUbicacion tipo)
    {
        for (UbicacionInventario ubicacion : club.getUbicaciones())
        {
            if (ubicacion.getTipo() == tipo)
            {
                return ubicacion;
            }
        }
        return null;
    }

    /**
     * RF-S-12, RF-E-12 - Comprar en la tienda
     *
     * Artículos deportivos. Se paga IVA.
     */
    public void comprarEnTienda(Usuario comprador)
    {
        UbicacionInventario tienda = buscarUbicacion(TipoUbicacion.TIENDA);
        salida.titulo("Compra en la tienda");
        VentaTienda venta = new VentaTienda(club.siguienteIdVenta(), LocalDateTime.now().withNano(0), comprador);
        if (escogerProductos(venta, tienda))
        {
            terminarCompra(venta, tienda, comprador);
        }
    }

    /**
     * RF-S-13, RF-E-12 - Comprar en la cafetería
     *
     * Bebidas y snacks. Antes de pagar se muestran los alérgenos y se pregunta por la propina. Si el
     * comprador está en una cancha donde no se permite bebida caliente, el club no deja venderle café (RN-32).
     */
    public void comprarEnCafeteria(Usuario comprador)
    {
        UbicacionInventario cafeteria = buscarUbicacion(TipoUbicacion.CAFETERIA);
        salida.titulo("Compra en la cafetería");
        VentaCafeteria venta = new VentaCafeteria(club.siguienteIdVenta(), LocalDateTime.now().withNano(0), comprador);
        if (!escogerProductos(venta, cafeteria))
        {
            return;
        }
        List<Alergeno> alergenos = venta.consultarAlergenos();
        if (!alergenos.isEmpty())
        {
            String lista = "";
            for (Alergeno alergeno : alergenos)
            {
                lista = lista + alergeno.getNombre() + " ";
            }
            Dialogos.error(padre, "Atención, su compra contiene: " + lista);
            salida.aviso("Alérgenos: " + lista);
        }
        Integer propina = Dialogos.entero(padre, "Propina en porcentaje (0, 5 o 10)", 0, 10);
        if (propina == null)
        {
            propina = 0;
        }
        venta.setPorcentajePropina(propina / 100.0);
        terminarCompra(venta, cafeteria, comprador);
    }

    /**
     * Deja agregar productos uno por uno hasta que la persona cancele la lista. Lo que lleva se va viendo en
     * el panel de resultados. Devuelve false si al final no se agregó nada.
     */
    private boolean escogerProductos(Venta venta, UbicacionInventario ubicacion)
    {
        boolean seguir = true;
        while (seguir)
        {
            List<Existencia> disponibles = new ArrayList<Existencia>();
            List<String> nombres = new ArrayList<String>();
            for (Existencia existencia : club.consultarInventario(ubicacion))
            {
                if (existencia.getCantidadDisponible() > 0)
                {
                    disponibles.add(existencia);
                    nombres.add(existencia.getProducto().getNombre() + " - " + Formato.pesos(existencia.getProducto().getPrecioBase())
                            + " (quedan " + existencia.getCantidadDisponible() + ")");
                }
            }
            int posicion = Dialogos.escoger(padre, "¿Qué quiere agregar? (Cancelar = terminar la compra)", nombres);
            if (posicion < 0)
            {
                seguir = false;
            }
            else
            {
                Existencia escogida = disponibles.get(posicion);
                Integer cantidad = Dialogos.entero(padre, "¿Cuántas unidades?", 1, escogida.getCantidadDisponible());
                if (cantidad != null)
                {
                    try
                    {
                        venta.agregarLinea(escogida.getProducto(), cantidad);
                        salida.linea(cantidad + " x " + escogida.getProducto().getNombre());
                    }
                    catch (ReglaDominioException e)
                    {
                        salida.rechazo(e);
                    }
                }
            }
        }
        if (venta.getLineas().isEmpty())
        {
            salida.aviso("No agregó nada: no se hizo la compra.");
            return false;
        }
        return true;
    }

    /**
     * El final de cualquier compra: código de descuento, puntos y registro. El club revisa existencias y
     * bebida caliente; la venta calcula descuento, impuesto, propina y puntos (RN-29 a RN-34).
     */
    private void terminarCompra(Venta venta, UbicacionInventario ubicacion, Usuario comprador)
    {
        // RF-S-18 - Usar un bono de torneo. Si se usa, ya no se pregunta por código (RN-48: no se acumulan).
        boolean usoBono = false;
        List<BonoDescuento> bonos = comprador.consultarBonosDisponibles();
        if (!bonos.isEmpty() && Dialogos.confirmar(padre, "Tiene " + bonos.size() + " bono(s) de torneos. ¿Quiere usar uno en esta compra?"))
        {
            List<String> nombresBonos = new ArrayList<String>();
            for (BonoDescuento bono : bonos)
            {
                nombresBonos.add(bono.getCodigo() + " | " + Math.round(bono.getPorcentaje() * 100) + "% | " + bono.getNombreTorneo());
            }
            int posicionBono = Dialogos.escoger(padre, "¿Qué bono desea usar?", nombresBonos);
            if (posicionBono >= 0)
            {
                try
                {
                    venta.aplicarBono(bonos.get(posicionBono));
                    usoBono = true;
                    salida.linea("Bono aplicado: " + Math.round(bonos.get(posicionBono).getPorcentaje() * 100) + "%");
                }
                catch (ReglaDominioException e)
                {
                    salida.rechazo(e);
                }
            }
        }

        String codigo = null;
        if (!usoBono)
        {
            codigo = Dialogos.texto(padre, "Código de descuento (vacío si no tiene)");
        }
        if (codigo != null && !codigo.isEmpty())
        {
            CodigoDescuento descuento = club.buscarCodigoDescuento(codigo);
            if (descuento == null)
            {
                salida.aviso("Ese código no existe; se sigue sin descuento.");
            }
            else
            {
                try
                {
                    venta.aplicarCodigoDescuento(descuento);
                    salida.linea("Descuento aplicado: " + Math.round(descuento.porcentajePara(comprador) * 100) + "%");
                }
                catch (ReglaDominioException e)
                {
                    salida.rechazo(e);
                }
            }
        }

        int puntos = 0;
        if (comprador.getSaldoPuntosFidelidad() > 0)
        {
            Integer usar = Dialogos.entero(padre, "Tiene " + comprador.getSaldoPuntosFidelidad() + " puntos (1 punto = $1). ¿Cuántos quiere usar?",
                    0, comprador.getSaldoPuntosFidelidad());
            if (usar != null)
            {
                puntos = usar;
            }
        }

        try
        {
            club.registrarVenta(venta, ubicacion, puntos);
            salida.subtitulo("Factura " + venta.getId());
            for (LineaVenta linea : venta.getLineas())
            {
                salida.linea(String.format("%-30s %s", linea.getCantidad() + " x " + linea.getProducto().getNombre(),
                        Formato.pesos(linea.getSubtotal())));
            }
            salida.linea(String.format("%-30s %s", "Subtotal", Formato.pesos(venta.getSubtotal())));
            salida.linea(String.format("%-30s %s", "Impuestos", Formato.pesos(venta.getTotalImpuestos())));
            salida.linea(String.format("%-30s %s", "Puntos usados", venta.getPuntosRedimidos()));
            salida.linea(String.format("%-30s %s", "TOTAL A PAGAR", Formato.pesos(venta.getTotal())));
            salida.linea("Puntos ganados: " + venta.getPuntosGenerados() + " (ahora tiene " + comprador.getSaldoPuntosFidelidad() + ")");
            salida.exito("Compra " + venta.getId() + " registrada.");
        }
        catch (ReglaDominioException e)
        {
            salida.rechazo(e);
        }
    }
}
