package com.freshmarket.app.ui.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.freshmarket.app.R;
import com.freshmarket.app.databinding.ItemProductoBinding;
import com.freshmarket.app.model.Producto;
import com.freshmarket.app.util.Formato;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Adaptador del catálogo. Cada tarjeta tiene imagen, datos, corazón de favorito,
 * selector de cantidad (-/+) y botón «Añadir».
 */
public class ProductoAdapter extends RecyclerView.Adapter<ProductoAdapter.ProductoViewHolder> {

    public interface Listener {
        void onAnadir(Producto producto, int cantidad);

        void onToggleFavorito(Producto producto);
    }

    private final List<Producto> todos = new ArrayList<>();
    private final List<Producto> visibles = new ArrayList<>();
    private Set<Integer> favoritos = new HashSet<>();
    private final Listener listener;

    public ProductoAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setProductos(List<Producto> productos) {
        todos.clear();
        todos.addAll(productos);
        filtrar("", null);
    }

    /** Filtra en tiempo real por nombre (texto) y por categoría (null = todas). */
    public void filtrar(String texto, String categoria) {
        String t = texto == null ? "" : texto.trim().toLowerCase(Locale.getDefault());
        visibles.clear();
        for (Producto p : todos) {
            boolean coincideNombre = t.isEmpty() || p.getNombre().toLowerCase(Locale.getDefault()).contains(t);
            boolean coincideCategoria = categoria == null || categoria.equals(p.getCategoria());
            if (coincideNombre && coincideCategoria) {
                visibles.add(p);
            }
        }
        notifyDataSetChanged();
    }

    public void setFavoritos(Set<Integer> ids) {
        this.favoritos = ids;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ProductoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemProductoBinding b = ItemProductoBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new ProductoViewHolder(b);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductoViewHolder h, int position) {
        Producto p = visibles.get(position);
        ItemProductoBinding b = h.b;
        android.content.Context ctx = b.getRoot().getContext();

        b.tvNombre.setText(p.getNombre());
        b.tvCategoria.setText(p.getCategoria());
        b.tvPrecio.setText(Formato.precio(p.getPrecio()));
        b.tvCantidad.setText(String.valueOf(p.getCantidadSeleccionada()));

        if (p.getStock() <= 5) {
            b.tvStock.setText(ctx.getString(R.string.stock_bajo, p.getStock()));
            b.tvStock.setTextColor(ctx.getColor(R.color.rojo_error));
        } else {
            b.tvStock.setText(ctx.getString(R.string.stock_disponible, p.getStock()));
            b.tvStock.setTextColor(ctx.getColor(R.color.gris_texto));
        }

        b.btnFavorito.setImageResource(favoritos.contains(p.getId())
                ? R.drawable.ic_favorito : R.drawable.ic_favorito_borde);

        Glide.with(b.ivProducto)
                .load(p.getImagenUrl())
                .placeholder(R.drawable.ic_placeholder)
                .error(R.drawable.ic_placeholder)
                .centerCrop()
                .into(b.ivProducto);
    }

    @Override
    public int getItemCount() {
        return visibles.size();
    }

    class ProductoViewHolder extends RecyclerView.ViewHolder {
        final ItemProductoBinding b;

        ProductoViewHolder(ItemProductoBinding b) {
            super(b.getRoot());
            this.b = b;

            b.btnMas.setOnClickListener(v -> {
                Producto p = productoActual();
                if (p == null) return;
                if (p.getCantidadSeleccionada() < p.getStock()) {
                    p.setCantidadSeleccionada(p.getCantidadSeleccionada() + 1);
                    notifyItemChanged(getBindingAdapterPosition());
                } else {
                    Toast.makeText(v.getContext(), R.string.stock_maximo, Toast.LENGTH_SHORT).show();
                }
            });

            b.btnMenos.setOnClickListener(v -> {
                Producto p = productoActual();
                if (p == null) return;
                if (p.getCantidadSeleccionada() > 1) { // mínimo 1
                    p.setCantidadSeleccionada(p.getCantidadSeleccionada() - 1);
                    notifyItemChanged(getBindingAdapterPosition());
                }
            });

            b.btnAnadir.setOnClickListener(v -> {
                Producto p = productoActual();
                if (p == null) return;
                int cantidad = p.getCantidadSeleccionada();
                p.setCantidadSeleccionada(1);
                notifyItemChanged(getBindingAdapterPosition());
                listener.onAnadir(p, cantidad);
            });

            b.btnFavorito.setOnClickListener(v -> {
                Producto p = productoActual();
                if (p != null) listener.onToggleFavorito(p);
            });
        }

        private Producto productoActual() {
            int pos = getBindingAdapterPosition();
            return pos == RecyclerView.NO_POSITION ? null : visibles.get(pos);
        }
    }
}
