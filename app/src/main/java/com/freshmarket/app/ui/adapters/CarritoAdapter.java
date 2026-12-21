package com.freshmarket.app.ui.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.freshmarket.app.R;
import com.freshmarket.app.databinding.ItemCarritoBinding;
import com.freshmarket.app.model.ItemCarrito;
import com.freshmarket.app.util.Formato;

import java.util.ArrayList;
import java.util.List;

/** Adaptador de las líneas del carrito (datos leídos de SQLite). */
public class CarritoAdapter extends RecyclerView.Adapter<CarritoAdapter.CarritoViewHolder> {

    public static final int CANTIDAD_MAXIMA = 99;

    public interface Listener {
        void onCantidadCambiada(ItemCarrito item, int nuevaCantidad);

        void onEliminar(ItemCarrito item);
    }

    private final List<ItemCarrito> items = new ArrayList<>();
    private final Listener listener;

    public CarritoAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setItems(List<ItemCarrito> nuevos) {
        items.clear();
        items.addAll(nuevos);
        notifyDataSetChanged();
    }

    public List<ItemCarrito> getItems() {
        return items;
    }

    public ItemCarrito getItem(int position) {
        return items.get(position);
    }

    @NonNull
    @Override
    public CarritoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new CarritoViewHolder(ItemCarritoBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull CarritoViewHolder h, int position) {
        ItemCarrito item = items.get(position);
        ItemCarritoBinding b = h.b;
        android.content.Context ctx = b.getRoot().getContext();

        b.tvNombre.setText(item.getNombre());
        b.tvPrecioUnidad.setText(ctx.getString(R.string.precio_unidad, Formato.precio(item.getPrecio())));
        b.tvSubtotal.setText(ctx.getString(R.string.subtotal_linea, Formato.precio(item.getSubtotal())));
        b.tvCantidad.setText(String.valueOf(item.getCantidad()));

        Glide.with(b.ivProducto)
                .load(item.getImagenUrl())
                .placeholder(R.drawable.ic_placeholder)
                .error(R.drawable.ic_placeholder)
                .centerCrop()
                .into(b.ivProducto);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    class CarritoViewHolder extends RecyclerView.ViewHolder {
        final ItemCarritoBinding b;

        CarritoViewHolder(ItemCarritoBinding b) {
            super(b.getRoot());
            this.b = b;

            b.btnMas.setOnClickListener(v -> {
                ItemCarrito item = actual();
                if (item == null) return;
                int limite = Math.min(CANTIDAD_MAXIMA, item.getStock());
                if (item.getCantidad() < limite) {
                    listener.onCantidadCambiada(item, item.getCantidad() + 1);
                    notifyItemChanged(getBindingAdapterPosition());
                } else {
                    Toast.makeText(v.getContext(), R.string.stock_maximo, Toast.LENGTH_SHORT).show();
                }
            });

            b.btnMenos.setOnClickListener(v -> {
                ItemCarrito item = actual();
                if (item != null && item.getCantidad() > 1) { // mínimo 1; para quitar se usa la papelera
                    listener.onCantidadCambiada(item, item.getCantidad() - 1);
                    notifyItemChanged(getBindingAdapterPosition());
                }
            });

            b.btnEliminar.setOnClickListener(v -> {
                ItemCarrito item = actual();
                if (item != null) listener.onEliminar(item);
            });
        }

        private ItemCarrito actual() {
            int pos = getBindingAdapterPosition();
            return pos == RecyclerView.NO_POSITION ? null : items.get(pos);
        }
    }
}
