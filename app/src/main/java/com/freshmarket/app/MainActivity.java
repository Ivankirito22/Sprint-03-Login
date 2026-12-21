package com.freshmarket.app;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.freshmarket.app.databinding.ActivityMainBinding;
import com.freshmarket.app.ui.CartViewModel;
import com.freshmarket.app.ui.fragments.CarritoFragment;
import com.freshmarket.app.ui.fragments.CatalogoFragment;
import com.freshmarket.app.ui.fragments.FavoritosFragment;
import com.freshmarket.app.ui.fragments.PedidosFragment;
import com.google.android.material.badge.BadgeDrawable;

/**
 * Única Activity: aloja el FragmentContainerView y el menú inferior (BottomNavigationView)
 * que intercambia entre Catálogo, Carrito, Pedidos y Favoritos.
 */
public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Badge del carrito: se actualiza solo cuando cambia el LiveData del ViewModel compartido
        CartViewModel cartVm = new ViewModelProvider(this).get(CartViewModel.class);
        cartVm.getUnidades().observe(this, n -> {
            BadgeDrawable badge = binding.bottomNav.getOrCreateBadge(R.id.nav_carrito);
            badge.setVisible(n > 0);
            badge.setNumber(n);
        });

        binding.bottomNav.setOnItemSelectedListener(item -> {
            mostrarSeccion(item.getItemId());
            return true;
        });

        // Pulsar la pestaña que ya está abierta no hace nada (no se recarga ni se duplica)
        binding.bottomNav.setOnItemReselectedListener(item -> { });

        if (savedInstanceState == null) {
            binding.bottomNav.setSelectedItemId(R.id.nav_catalogo); // lanza el listener y carga el catálogo
        } else {
            actualizarTitulo(binding.bottomNav.getSelectedItemId());
        }
    }

    /** Cambia a otra sección desde código (p. ej. el botón «Ver carrito» del Snackbar). */
    public void irA(int itemId) {
        binding.bottomNav.setSelectedItemId(itemId);
    }

    private void mostrarSeccion(int itemId) {
        Fragment fragment;
        if (itemId == R.id.nav_carrito) {
            fragment = new CarritoFragment();
        } else if (itemId == R.id.nav_pedidos) {
            fragment = new PedidosFragment();
        } else if (itemId == R.id.nav_favoritos) {
            fragment = new FavoritosFragment();
        } else {
            fragment = new CatalogoFragment();
        }
        getSupportFragmentManager().beginTransaction()
                .setReorderingAllowed(true)
                .replace(R.id.fragment_container, fragment)
                .commit();
        actualizarTitulo(itemId);
    }

    private void actualizarTitulo(int itemId) {
        int titulo;
        if (itemId == R.id.nav_carrito) {
            titulo = R.string.menu_carrito;
        } else if (itemId == R.id.nav_pedidos) {
            titulo = R.string.menu_pedidos;
        } else if (itemId == R.id.nav_favoritos) {
            titulo = R.string.menu_favoritos;
        } else {
            titulo = R.string.menu_catalogo;
        }
        binding.toolbar.setTitle(titulo);
    }
}
