package com.freshmarket.app.network;

import com.freshmarket.app.model.Producto;

import java.util.ArrayList;
import java.util.List;

/** {"estado":"ok","productos":[...]} */
public class ProductosResponse {
    private String estado;
    private List<Producto> productos = new ArrayList<>();

    public boolean esOk() { return "ok".equals(estado); }
    public List<Producto> getProductos() { return productos; }
}
