package com.freshmarket.app.model;

import com.google.gson.annotations.SerializedName;

import java.io.Serializable;

/** Línea de un pedido ya registrado (viene de historial_pedidos.php). */
public class LineaPedido implements Serializable {
    @SerializedName("producto_id")
    private int productoId;
    private String nombre;
    @SerializedName("imagen_url")
    private String imagenUrl;
    private int cantidad;
    @SerializedName("precio_unitario")
    private double precioUnitario;
    private double subtotal;

    public int getProductoId() { return productoId; }
    public String getNombre() { return nombre; }
    public String getImagenUrl() { return imagenUrl; }
    public int getCantidad() { return cantidad; }
    public double getPrecioUnitario() { return precioUnitario; }
    public double getSubtotal() { return subtotal; }
}
