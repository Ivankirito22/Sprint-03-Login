package com.freshmarket.app.model;

import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;
import java.util.List;

/** Cuerpo JSON que se envía por POST a crear_pedido.php. */
public class PedidoRequest {
    @SerializedName("cliente_nombre")
    private final String clienteNombre;
    private final String direccion;
    private final double total;
    private final List<Linea> lineas = new ArrayList<>();

    public PedidoRequest(String clienteNombre, String direccion, double total, List<ItemCarrito> items) {
        this.clienteNombre = clienteNombre;
        this.direccion = direccion;
        this.total = total;
        for (ItemCarrito i : items) {
            lineas.add(new Linea(i.getProductoId(), i.getCantidad(), i.getPrecio()));
        }
    }

    /** Una línea del pedido: {"producto_id":1,"cantidad":2,"precio_unitario":1.15} */
    public static class Linea {
        @SerializedName("producto_id")
        private final int productoId;
        private final int cantidad;
        @SerializedName("precio_unitario")
        private final double precioUnitario;

        Linea(int productoId, int cantidad, double precioUnitario) {
            this.productoId = productoId;
            this.cantidad = cantidad;
            this.precioUnitario = precioUnitario;
        }
    }
}
