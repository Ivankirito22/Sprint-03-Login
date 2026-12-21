package com.freshmarket.app.model;

import com.google.gson.annotations.SerializedName;

/** Producto del catálogo (tabla MySQL "productos"), deserializado con Gson. */
public class Producto {
    private int id;
    private String nombre;
    private String descripcion;
    private String categoria;
    private double precio;
    private int stock;
    @SerializedName("imagen_url")
    private String imagenUrl;

    /** Cantidad elegida en la tarjeta antes de pulsar «Añadir». Solo vive en la app (Gson ignora los transient). */
    private transient int cantidadSeleccionada = 1;

    public Producto() {
    }

    /** Reconstruye un producto a partir de una fila de favoritos_local (stock 0 = desconocido). */
    public static Producto desdeFavorito(int id, String nombre, double precio, String categoria, String imagenUrl) {
        Producto p = new Producto();
        p.id = id;
        p.nombre = nombre;
        p.precio = precio;
        p.categoria = categoria;
        p.imagenUrl = imagenUrl;
        return p;
    }

    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public String getDescripcion() { return descripcion; }
    public String getCategoria() { return categoria; }
    public double getPrecio() { return precio; }
    public int getStock() { return stock; }
    public String getImagenUrl() { return imagenUrl; }

    public int getCantidadSeleccionada() { return cantidadSeleccionada; }
    public void setCantidadSeleccionada(int cantidadSeleccionada) { this.cantidadSeleccionada = cantidadSeleccionada; }
}
