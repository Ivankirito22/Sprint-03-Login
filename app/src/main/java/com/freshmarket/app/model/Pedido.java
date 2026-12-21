package com.freshmarket.app.model;

import com.google.gson.annotations.SerializedName;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/** Pedido confirmado (cabecera + líneas) devuelto por historial_pedidos.php. */
public class Pedido implements Serializable {
    private int id;
    @SerializedName("cliente_nombre")
    private String clienteNombre;
    private String direccion;
    private double total;
    @SerializedName("fecha_pedido")
    private String fechaPedido;
    @SerializedName("num_articulos")
    private int numArticulos;
    private List<LineaPedido> lineas = new ArrayList<>();

    public int getId() { return id; }
    public String getClienteNombre() { return clienteNombre; }
    public String getDireccion() { return direccion; }
    public double getTotal() { return total; }
    public String getFechaPedido() { return fechaPedido; }
    public int getNumArticulos() { return numArticulos; }
    public List<LineaPedido> getLineas() { return lineas; }
}
