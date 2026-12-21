package com.freshmarket.app.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.freshmarket.app.R;
import com.freshmarket.app.database.CarritoDao;
import com.freshmarket.app.database.FavoritosDao;
import com.freshmarket.app.databinding.FragmentFavoritosBinding;
import com.freshmarket.app.model.Producto;
import com.freshmarket.app.ui.CartViewModel;
import com.freshmarket.app.ui.adapters.FavoritoAdapter;
import com.freshmarket.app.util.Mensajes;
import com.google.android.material.snackbar.Snackbar;

/** Favoritos guardados en SQLite (favoritos_local): se consultan sin conexión y se añaden al carrito de un toque. */
public class FavoritosFragment extends Fragment implements FavoritoAdapter.Listener {

    private FragmentFavoritosBinding b;
    private FavoritoAdapter adapter;
    private FavoritosDao favoritosDao;
    private CarritoDao carritoDao;
    private CartViewModel cartVm;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        b = FragmentFavoritosBinding.inflate(inflater, container, false);
        return b.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        favoritosDao = new FavoritosDao(requireContext());
        carritoDao = new CarritoDao(requireContext());
        cartVm = new ViewModelProvider(requireActivity()).get(CartViewModel.class);

        adapter = new FavoritoAdapter(this);
        b.recyclerFavoritos.setLayoutManager(new LinearLayoutManager(requireContext()));
        b.recyclerFavoritos.setAdapter(adapter);
        recargar();
    }

    private void recargar() {
        adapter.setProductos(favoritosDao.obtenerTodos());
        b.tvVacio.setVisibility(adapter.getItemCount() == 0 ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onAnadirAlCarrito(Producto producto) {
        carritoDao.anadir(producto, 1);
        cartVm.refrescar();
        Mensajes.crear(b.getRoot(), getString(R.string.anadido_1_carrito, producto.getNombre()), Snackbar.LENGTH_SHORT).show();
    }

    @Override
    public void onQuitarFavorito(Producto producto) {
        favoritosDao.eliminar(producto.getId());
        recargar();
        Mensajes.crear(b.getRoot(), R.string.favorito_quitado, Snackbar.LENGTH_SHORT).show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        b = null;
    }
}
