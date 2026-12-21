package com.freshmarket.app.network;

import com.freshmarket.app.model.Pedido;

import java.util.ArrayList;
import java.util.List;

/** {"estado":"ok","pedidos":[...]} */
public class HistorialResponse {
    private String estado;
    private List<Pedido> pedidos = new ArrayList<>();

    public boolean esOk() { return "ok".equals(estado); }
    public List<Pedido> getPedidos() { return pedidos; }
}
