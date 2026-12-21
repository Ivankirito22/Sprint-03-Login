package com.freshmarket.app.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SearchView;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.freshmarket.app.MainActivity;
import com.freshmarket.app.R;
import com.freshmarket.app.database.CarritoDao;
import com.freshmarket.app.database.FavoritosDao;
import com.freshmarket.app.databinding.FragmentCatalogoBinding;
import com.freshmarket.app.model.Producto;
import com.freshmarket.app.network.ApiClient;
import com.freshmarket.app.network.ProductosResponse;
import com.freshmarket.app.ui.CartViewModel;
import com.freshmarket.app.ui.adapters.ProductoAdapter;
import com.google.android.material.chip.Chip;
import com.freshmarket.app.util.Mensajes;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Pantalla inicial. Pide el catálogo a la API PHP (GET productos.php), lo muestra en un RecyclerView
 * y permite buscar por nombre, filtrar por categoría, marcar favoritos y añadir al carrito (SQLite).
 */
public class CatalogoFragment extends Fragment implements ProductoAdapter.Listener {

    private FragmentCatalogoBinding b;
    private ProductoAdapter adapter;
    private CarritoDao carritoDao;
    private FavoritosDao favoritosDao;
    private CartViewModel cartVm;
    private Call<ProductosResponse> llamada;

    private String textoBusqueda = "";
    private String categoriaSeleccionada = null; // null = todas
    private boolean hayCatalogo = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        b = FragmentCatalogoBinding.inflate(inflater, container, false);
        return b.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        carritoDao = new CarritoDao(requireContext());
        favoritosDao = new FavoritosDao(requireContext());
        cartVm = new ViewModelProvider(requireActivity()).get(CartViewModel.class);

        adapter = new ProductoAdapter(this);
        b.recyclerProductos.setLayoutManager(new LinearLayoutManager(requireContext()));
        b.recyclerProductos.setAdapter(adapter);

        b.searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                b.searchView.clearFocus();
                return true;
            }

            @Override
            public boolean onQueryTextChange(String nuevoTexto) {
                textoBusqueda = nuevoTexto;
                aplicarFiltro();
                return true;
            }
        });

        b.btnReintentar.setOnClickListener(v -> cargarCatalogo());
        cargarCatalogo();
    }

    /** Petición GET asíncrona (Retrofit enqueue): nunca bloquea el hilo principal. */
    private void cargarCatalogo() {
        mostrarCargando(true);
        llamada = ApiClient.getServicio().getProductos(null, null);
        llamada.enqueue(new Callback<ProductosResponse>() {
            @Override
            public void onResponse(@NonNull Call<ProductosResponse> call, @NonNull Response<ProductosResponse> response) {
                if (b == null) return; // la vista ya no existe
                mostrarCargando(false);
                ProductosResponse cuerpo = response.body();
                if (response.isSuccessful() && cuerpo != null && cuerpo.esOk()) {
                    hayCatalogo = true;
                    adapter.setProductos(cuerpo.getProductos());
                    adapter.setFavoritos(favoritosDao.obtenerIds());
                    construirChipsCategorias(cuerpo.getProductos());
                    aplicarFiltro();
                } else {
                    mostrarError(ApiClient.mensajeDeError(requireContext(), response));
                }
            }

            @Override
            public void onFailure(@NonNull Call<ProductosResponse> call, @NonNull Throwable t) {
                if (b == null || call.isCanceled()) return;
                mostrarCargando(false);
                mostrarError(ApiClient.mensajeDeFallo(requireContext(), t));
            }
        });
    }

    private void construirChipsCategorias(List<Producto> productos) {
        Set<String> categorias = new LinkedHashSet<>();
        for (Producto p : productos) {
            categorias.add(p.getCategoria());
        }
        b.chipGroupCategorias.setOnCheckedStateChangeListener(null);
        b.chipGroupCategorias.removeAllViews();

        Chip todas = crearChip(getString(R.string.categoria_todas), null);
        b.chipGroupCategorias.addView(todas);
        for (String c : categorias) {
            b.chipGroupCategorias.addView(crearChip(c, c));
        }
        todas.setChecked(true);
        categoriaSeleccionada = null;

        b.chipGroupCategorias.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            Chip elegido = group.findViewById(checkedIds.get(0));
            categoriaSeleccionada = (String) elegido.getTag();
            aplicarFiltro();
        });
    }

    private Chip crearChip(String texto, @Nullable String categoria) {
        Chip chip = (Chip) getLayoutInflater().inflate(R.layout.item_chip_categoria, b.chipGroupCategorias, false);
        chip.setId(View.generateViewId());
        chip.setText(texto);
        chip.setTag(categoria);
        return chip;
    }

    private void aplicarFiltro() {
        if (b == null) return;
        adapter.filtrar(textoBusqueda, categoriaSeleccionada);
        b.tvVacio.setVisibility(hayCatalogo && adapter.getItemCount() == 0 ? View.VISIBLE : View.GONE);
    }

    private void mostrarCargando(boolean cargando) {
        b.progressBar.setVisibility(cargando ? View.VISIBLE : View.GONE);
        if (cargando) {
            b.layoutError.setVisibility(View.GONE);
            b.tvVacio.setVisibility(View.GONE);
        }
    }

    private void mostrarError(String detalle) {
        b.tvError.setText(getString(R.string.error_con_detalle, getString(R.string.error_catalogo), detalle,
                getString(R.string.sigue_consultando_carrito)));
        b.layoutError.setVisibility(View.VISIBLE);
    }

    // ---- ProductoAdapter.Listener ----

    @Override
    public void onAnadir(Producto producto, int cantidad) {
        int enCarrito = carritoDao.anadir(producto, cantidad);
        cartVm.refrescar();
        if (enCarrito < cantidad || enCarrito >= producto.getStock()) {
            // se ha llegado al stock: avisamos de que no se pueden añadir más unidades
            Mensajes.crear(b.getRoot(), getString(R.string.limite_stock, producto.getNombre(), enCarrito), Snackbar.LENGTH_LONG).show();
            return;
        }
        Mensajes.crear(b.getRoot(), getString(R.string.anadido_carrito, cantidad, producto.getNombre()), Snackbar.LENGTH_LONG)
                .setAction(R.string.ver_carrito, v -> ((MainActivity) requireActivity()).irA(R.id.nav_carrito))
                .show();
    }

    @Override
    public void onToggleFavorito(Producto producto) {
        Set<Integer> ids = favoritosDao.obtenerIds();
        if (ids.contains(producto.getId())) {
            favoritosDao.eliminar(producto.getId());
            Mensajes.crear(b.getRoot(), R.string.favorito_quitado, Snackbar.LENGTH_SHORT).show();
        } else {
            favoritosDao.insertar(producto);
            Mensajes.crear(b.getRoot(), R.string.favorito_anadido, Snackbar.LENGTH_SHORT).show();
        }
        adapter.setFavoritos(favoritosDao.obtenerIds());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (llamada != null) llamada.cancel();
        b = null;
    }
}
