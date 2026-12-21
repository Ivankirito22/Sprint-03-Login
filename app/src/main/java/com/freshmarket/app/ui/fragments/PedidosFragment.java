package com.freshmarket.app.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.freshmarket.app.R;
import com.freshmarket.app.databinding.FragmentPedidosBinding;
import com.freshmarket.app.model.Pedido;
import com.freshmarket.app.network.ApiClient;
import com.freshmarket.app.network.HistorialResponse;
import com.freshmarket.app.ui.adapters.PedidoAdapter;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/** Historial de pedidos: GET historial_pedidos.php y detalle en un BottomSheet al pulsar un pedido. */
public class PedidosFragment extends Fragment implements PedidoAdapter.Listener {

    private FragmentPedidosBinding b;
    private PedidoAdapter adapter;
    private Call<HistorialResponse> llamada;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        b = FragmentPedidosBinding.inflate(inflater, container, false);
        return b.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        adapter = new PedidoAdapter(this);
        b.recyclerPedidos.setLayoutManager(new LinearLayoutManager(requireContext()));
        b.recyclerPedidos.setAdapter(adapter);
        b.btnReintentar.setOnClickListener(v -> cargarHistorial());
        cargarHistorial();
    }

    private void cargarHistorial() {
        b.progressBar.setVisibility(View.VISIBLE);
        b.layoutError.setVisibility(View.GONE);
        b.tvVacio.setVisibility(View.GONE);

        llamada = ApiClient.getServicio().getHistorial(null);
        llamada.enqueue(new Callback<HistorialResponse>() {
            @Override
            public void onResponse(@NonNull Call<HistorialResponse> call, @NonNull Response<HistorialResponse> response) {
                if (b == null) return;
                b.progressBar.setVisibility(View.GONE);
                HistorialResponse cuerpo = response.body();
                if (response.isSuccessful() && cuerpo != null && cuerpo.esOk()) {
                    adapter.setPedidos(cuerpo.getPedidos());
                    b.tvVacio.setVisibility(cuerpo.getPedidos().isEmpty() ? View.VISIBLE : View.GONE);
                } else {
                    mostrarError(ApiClient.mensajeDeError(requireContext(), response));
                }
            }

            @Override
            public void onFailure(@NonNull Call<HistorialResponse> call, @NonNull Throwable t) {
                if (b == null || call.isCanceled()) return;
                b.progressBar.setVisibility(View.GONE);
                mostrarError(ApiClient.mensajeDeFallo(requireContext(), t));
            }
        });
    }

    private void mostrarError(String detalle) {
        b.tvError.setText(getString(R.string.error_con_detalle, getString(R.string.error_pedidos), detalle,
                getString(R.string.sigue_consultando_carrito)));
        b.layoutError.setVisibility(View.VISIBLE);
    }

    @Override
    public void onPedidoPulsado(Pedido pedido) {
        DetallePedidoBottomSheet.nuevo(pedido).show(getChildFragmentManager(), "detalle_pedido");
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (llamada != null) llamada.cancel();
        b = null;
    }
}
