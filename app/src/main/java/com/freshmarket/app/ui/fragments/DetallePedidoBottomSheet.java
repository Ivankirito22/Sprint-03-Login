package com.freshmarket.app.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.freshmarket.app.R;
import com.freshmarket.app.databinding.BottomSheetPedidoBinding;
import com.freshmarket.app.model.Pedido;
import com.freshmarket.app.ui.adapters.LineaPedidoAdapter;
import com.freshmarket.app.util.Formato;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

/** Cuadro de diálogo inferior con el desglose de productos de un pedido. */
public class DetallePedidoBottomSheet extends BottomSheetDialogFragment {

    private static final String ARG_PEDIDO = "pedido";

    public static DetallePedidoBottomSheet nuevo(Pedido pedido) {
        DetallePedidoBottomSheet f = new DetallePedidoBottomSheet();
        Bundle args = new Bundle();
        args.putSerializable(ARG_PEDIDO, pedido);
        f.setArguments(args);
        return f;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        BottomSheetPedidoBinding b = BottomSheetPedidoBinding.inflate(inflater, container, false);

        @SuppressWarnings("deprecation")
        Pedido pedido = (Pedido) requireArguments().getSerializable(ARG_PEDIDO);

        b.tvTitulo.setText(getString(R.string.detalle_pedido_titulo, pedido.getId()));
        b.tvSubtitulo.setText(getString(R.string.pedido_fecha_cliente, Formato.fecha(pedido.getFechaPedido()),
                pedido.getClienteNombre()));
        String direccion = pedido.getDireccion();
        b.tvDireccion.setText(direccion == null ? "" : direccion);
        b.tvDireccion.setVisibility(direccion == null || direccion.isEmpty() ? View.GONE : View.VISIBLE);

        b.recyclerLineas.setLayoutManager(new LinearLayoutManager(requireContext()));
        b.recyclerLineas.setAdapter(new LineaPedidoAdapter(pedido.getLineas()));
        b.tvTotal.setText(Formato.precio(pedido.getTotal()));
        return b.getRoot();
    }
}
