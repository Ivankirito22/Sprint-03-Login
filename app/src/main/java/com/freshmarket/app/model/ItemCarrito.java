package com.freshmarket.app.model;

/** Línea del carrito guardada en SQLite (tabla "carrito_local"). */
public class ItemCarrito {
    private long idLocal;
    private final int productoId;
    private final String nombre;
    private final double precio;
    private int cantidad;
    private final String imagenUrl;

    public ItemCarrito(long idLocal, int productoId, String nombre, double precio, int cantidad, String imagenUrl) {
        this.idLocal = idLocal;
        this.productoId = productoId;
        this.nombre = nombre;
        this.precio = precio;
        this.cantidad = cantidad;
        this.imagenUrl = imagenUrl;
    }

    public long getIdLocal() { return idLocal; }
    public int getProductoId() { return productoId; }
    public String getNombre() { return nombre; }
    public double getPrecio() { return precio; }
    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }
    public String getImagenUrl() { return imagenUrl; }

    /** Precio unitario × cantidad. */
    public double getSubtotal() {
        return precio * cantidad;
    }
}
