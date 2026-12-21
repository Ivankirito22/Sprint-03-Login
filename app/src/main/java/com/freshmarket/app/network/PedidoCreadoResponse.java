package com.freshmarket.app.network;

import com.google.gson.annotations.SerializedName;

/** {"estado":"ok","pedido_id":7,"total":5.19} */
public class PedidoCreadoResponse {
    private String estado;
    @SerializedName("pedido_id")
    private int pedidoId;
    private double total;

    public boolean esOk() { return "ok".equals(estado); }
    public int getPedidoId() { return pedidoId; }
    public double getTotal() { return total; }
}
