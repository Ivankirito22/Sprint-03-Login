package com.freshmarket.app.ui.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.freshmarket.app.R;
import com.freshmarket.app.databinding.ItemFavoritoBinding;
import com.freshmarket.app.model.Producto;
import com.freshmarket.app.util.Formato;

import java.util.ArrayList;
import java.util.List;

/** Adaptador de la lista de favoritos (leída de SQLite, funciona sin conexión). */
public class FavoritoAdapter extends RecyclerView.Adapter<FavoritoAdapter.FavoritoViewHolder> {

    public interface Listener {
        void onAnadirAlCarrito(Producto producto);

        void onQuitarFavorito(Producto producto);
    }

    private final List<Producto> productos = new ArrayList<>();
    private final Listener listener;

    public FavoritoAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setProductos(List<Producto> nuevos) {
        productos.clear();
        productos.addAll(nuevos);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public FavoritoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new FavoritoViewHolder(ItemFavoritoBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull FavoritoViewHolder h, int position) {
        Producto p = productos.get(position);
        h.b.tvNombre.setText(p.getNombre());
        h.b.tvCategoria.setText(p.getCategoria());
        h.b.tvPrecio.setText(Formato.precio(p.getPrecio()));
        Glide.with(h.b.ivProducto)
                .load(p.getImagenUrl())
                .placeholder(R.drawable.ic_placeholder)
                .error(R.drawable.ic_placeholder)
                .centerCrop()
                .into(h.b.ivProducto);
    }

    @Override
    public int getItemCount() {
        return productos.size();
    }

    class FavoritoViewHolder extends RecyclerView.ViewHolder {
        final ItemFavoritoBinding b;

        FavoritoViewHolder(ItemFavoritoBinding b) {
            super(b.getRoot());
            this.b = b;
            b.btnAnadir.setOnClickListener(v -> {
                int pos = getBindingAdapterPosition();
                if (pos != RecyclerView.NO_POSITION) listener.onAnadirAlCarrito(productos.get(pos));
            });
            b.btnQuitar.setOnClickListener(v -> {
                int pos = getBindingAdapterPosition();
                if (pos != RecyclerView.NO_POSITION) listener.onQuitarFavorito(productos.get(pos));
            });
        }
    }
}
