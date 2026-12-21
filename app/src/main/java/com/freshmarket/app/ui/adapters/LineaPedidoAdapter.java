package com.freshmarket.app.ui.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.freshmarket.app.R;
import com.freshmarket.app.databinding.ItemLineaPedidoBinding;
import com.freshmarket.app.model.LineaPedido;
import com.freshmarket.app.util.Formato;

import java.util.List;

/** Adaptador del desglose de productos dentro del detalle de un pedido. */
public class LineaPedidoAdapter extends RecyclerView.Adapter<LineaPedidoAdapter.LineaViewHolder> {

    private final List<LineaPedido> lineas;

    public LineaPedidoAdapter(List<LineaPedido> lineas) {
        this.lineas = lineas;
    }

    @NonNull
    @Override
    public LineaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new LineaViewHolder(ItemLineaPedidoBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull LineaViewHolder h, int position) {
        LineaPedido l = lineas.get(position);
        android.content.Context ctx = h.b.getRoot().getContext();
        h.b.tvNombre.setText(l.getNombre());
        h.b.tvDetalle.setText(ctx.getString(R.string.linea_detalle, l.getCantidad(), Formato.precio(l.getPrecioUnitario())));
        h.b.tvSubtotal.setText(Formato.precio(l.getSubtotal()));
        Glide.with(h.b.ivProducto)
                .load(l.getImagenUrl())
                .placeholder(R.drawable.ic_placeholder)
                .error(R.drawable.ic_placeholder)
                .centerCrop()
                .into(h.b.ivProducto);
    }

    @Override
    public int getItemCount() {
        return lineas.size();
    }

    static class LineaViewHolder extends RecyclerView.ViewHolder {
        final ItemLineaPedidoBinding b;

        LineaViewHolder(ItemLineaPedidoBinding b) {
            super(b.getRoot());
            this.b = b;
        }
    }
}
