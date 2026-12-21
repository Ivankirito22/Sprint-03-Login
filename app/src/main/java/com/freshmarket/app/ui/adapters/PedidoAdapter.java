package com.freshmarket.app.ui.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.freshmarket.app.R;
import com.freshmarket.app.databinding.ItemPedidoBinding;
import com.freshmarket.app.model.Pedido;
import com.freshmarket.app.util.Formato;

import java.util.ArrayList;
import java.util.List;

/** Adaptador del historial de pedidos. Al pulsar una fila se abre el detalle. */
public class PedidoAdapter extends RecyclerView.Adapter<PedidoAdapter.PedidoViewHolder> {

    public interface Listener {
        void onPedidoPulsado(Pedido pedido);
    }

    private final List<Pedido> pedidos = new ArrayList<>();
    private final Listener listener;

    public PedidoAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setPedidos(List<Pedido> nuevos) {
        pedidos.clear();
        pedidos.addAll(nuevos);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public PedidoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new PedidoViewHolder(ItemPedidoBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull PedidoViewHolder h, int position) {
        Pedido p = pedidos.get(position);
        android.content.Context ctx = h.b.getRoot().getContext();
        h.b.tvPedidoId.setText(ctx.getString(R.string.pedido_numero, p.getId()));
        h.b.tvFecha.setText(Formato.fecha(p.getFechaPedido()));
        h.b.tvCliente.setText(ctx.getString(R.string.pedido_cliente, p.getClienteNombre()));
        h.b.tvArticulos.setText(ctx.getString(R.string.pedido_articulos, p.getNumArticulos()));
        h.b.tvTotal.setText(Formato.precio(p.getTotal()));
    }

    @Override
    public int getItemCount() {
        return pedidos.size();
    }

    class PedidoViewHolder extends RecyclerView.ViewHolder {
        final ItemPedidoBinding b;

        PedidoViewHolder(ItemPedidoBinding b) {
            super(b.getRoot());
            this.b = b;
            b.getRoot().setOnClickListener(v -> {
                int pos = getBindingAdapterPosition();
                if (pos != RecyclerView.NO_POSITION) listener.onPedidoPulsado(pedidos.get(pos));
            });
        }
    }
}
