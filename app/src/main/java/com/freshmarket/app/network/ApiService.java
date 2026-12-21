package com.freshmarket.app.network;

import com.freshmarket.app.model.PedidoRequest;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Query;

/** Endpoints REST de la API PHP. Todas las llamadas se ejecutan con enqueue() (fuera del hilo principal). */
public interface ApiService {

    @GET("productos.php")
    Call<ProductosResponse> getProductos(@Query("categoria") String categoria, @Query("q") String q);

    @POST("crear_pedido.php")
    Call<PedidoCreadoResponse> crearPedido(@Body PedidoRequest pedido);

    @GET("historial_pedidos.php")
    Call<HistorialResponse> getHistorial(@Query("cliente") String cliente);
}
