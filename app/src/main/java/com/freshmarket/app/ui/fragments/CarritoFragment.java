package com.freshmarket.app.ui.fragments;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.freshmarket.app.R;
import com.freshmarket.app.database.CarritoDao;
import com.freshmarket.app.databinding.DialogPedidoBinding;
import com.freshmarket.app.databinding.FragmentCarritoBinding;
import com.freshmarket.app.model.ItemCarrito;
import com.freshmarket.app.model.PedidoRequest;
import com.freshmarket.app.network.ApiClient;
import com.freshmarket.app.network.PedidoCreadoResponse;
import com.freshmarket.app.ui.CartViewModel;
import com.freshmarket.app.ui.adapters.CarritoAdapter;
import com.freshmarket.app.util.Formato;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.freshmarket.app.util.Mensajes;
import com.google.android.material.snackbar.Snackbar;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Carrito de la compra. Lee SIEMPRE de SQLite, así que funciona sin conexión.
 * Cada cambio hace UPDATE/DELETE en la BBDD local y recalcula el resumen económico.
 * «Confirmar pedido» envía el JSON a crear_pedido.php (POST) y, si todo va bien, vacía la tabla local.
 */
public class CarritoFragment extends Fragment implements CarritoAdapter.Listener {

    private static final double TIPO_IVA = 0.10;

    private FragmentCarritoBinding b;
    private CarritoAdapter adapter;
    private CarritoDao carritoDao;
    private CartViewModel cartVm;
    private Context appContext;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        b = FragmentCarritoBinding.inflate(inflater, container, false);
        return b.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        appContext = requireContext().getApplicationContext();
        carritoDao = new CarritoDao(requireContext());
        cartVm = new ViewModelProvider(requireActivity()).get(CartViewModel.class);

        adapter = new CarritoAdapter(this);
        b.recyclerCarrito.setLayoutManager(new LinearLayoutManager(requireContext()));
        b.recyclerCarrito.setAdapter(adapter);
        activarSwipeParaBorrar();

        b.btnConfirmar.setOnClickListener(v -> pedirDatosYConfirmar());
        recargar();
    }

    /** Lee SQLite y refresca lista, resumen, estado vacío y badge. */
    private void recargar() {
        List<ItemCarrito> items = carritoDao.obtenerTodos();
        adapter.setItems(items);
        actualizarResumen();
        cartVm.refrescar();
    }

    private void actualizarResumen() {
        double total = 0;
        for (ItemCarrito i : adapter.getItems()) {
            total += i.getSubtotal();
        }
        // Los precios del catálogo NO llevan IVA: base = suma de subtotales, IVA = 10 % de la base
        double base = Formato.redondear(total);
        double iva = Formato.redondear(base * TIPO_IVA);
        double totalConIva = Formato.redondear(base + iva);

        b.tvBase.setText(Formato.precio(base));
        b.tvIva.setText(Formato.precio(iva));
        b.tvTotal.setText(Formato.precio(totalConIva));

        boolean vacio = adapter.getItemCount() == 0;
        b.tvCarritoVacio.setVisibility(vacio ? View.VISIBLE : View.GONE);
        b.recyclerCarrito.setVisibility(vacio ? View.GONE : View.VISIBLE);
    }

    // ---- CarritoAdapter.Listener ----

    @Override
    public void onCantidadCambiada(ItemCarrito item, int nuevaCantidad) {
        carritoDao.actualizarCantidad(item.getProductoId(), nuevaCantidad); // UPDATE en SQLite
        item.setCantidad(nuevaCantidad);
        actualizarResumen();
        cartVm.refrescar();
    }

    @Override
    public void onEliminar(ItemCarrito item) {
        eliminarConDeshacer(item);
    }

    private void eliminarConDeshacer(ItemCarrito item) {
        carritoDao.eliminar(item.getProductoId()); // DELETE en SQLite
        recargar();
        Mensajes.crear(b.getRoot(), getString(R.string.producto_eliminado, item.getNombre()), Snackbar.LENGTH_LONG)
                .setAction(R.string.deshacer, v -> {
                    carritoDao.insertar(item);
                    if (b != null) recargar();
                })
                .show();
    }

    private void activarSwipeParaBorrar() {
        new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override
            public boolean onMove(@NonNull RecyclerView rv, @NonNull RecyclerView.ViewHolder vh, @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder vh, int direction) {
                int pos = vh.getBindingAdapterPosition();
                if (pos != RecyclerView.NO_POSITION) {
                    eliminarConDeshacer(adapter.getItem(pos));
                }
            }
        }).attachToRecyclerView(b.recyclerCarrito);
    }

    // ---- Confirmación del pedido ----

    private void pedirDatosYConfirmar() {
        if (adapter.getItemCount() == 0) {
            Mensajes.crear(b.getRoot(), R.string.carrito_vacio_aviso, Snackbar.LENGTH_SHORT).show();
            return;
        }

        DialogPedidoBinding d = DialogPedidoBinding.inflate(getLayoutInflater());
        AlertDialog dialogo = new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.datos_pedido_titulo)
                .setView(d.getRoot())
                .setNegativeButton(R.string.cancelar, null)
                .setPositiveButton(R.string.enviar_pedido, null) // se sobreescribe para validar sin cerrar
                .create();

        dialogo.setOnShowListener(x -> dialogo.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String nombre = String.valueOf(d.etNombre.getText()).trim();
            String direccion = String.valueOf(d.etDireccion.getText()).trim();
            if (nombre.isEmpty()) {
                d.tilNombre.setError(getString(R.string.error_nombre_obligatorio));
                return;
            }
            dialogo.dismiss();
            enviarPedido(nombre, direccion);
        }));
        dialogo.show();
    }

    /** POST asíncrono a crear_pedido.php con el pedido en JSON. */
    private void enviarPedido(String nombre, String direccion) {
        List<ItemCarrito> items = adapter.getItems();
        double total = 0;
        for (ItemCarrito i : items) {
            total += i.getSubtotal();
        }
        double base = Formato.redondear(total);
        double totalConIva = Formato.redondear(base + base * TIPO_IVA);
        PedidoRequest pedido = new PedidoRequest(nombre, direccion, totalConIva, items);

        mostrarEnviando(true);
        ApiClient.getServicio().crearPedido(pedido).enqueue(new Callback<PedidoCreadoResponse>() {
            @Override
            public void onResponse(@NonNull Call<PedidoCreadoResponse> call, @NonNull Response<PedidoCreadoResponse> response) {
                PedidoCreadoResponse cuerpo = response.body();
                if (response.isSuccessful() && cuerpo != null && cuerpo.esOk()) {
                    // El pedido ya está en MySQL: vaciamos el carrito local aunque la pantalla ya no exista
                    new CarritoDao(appContext).vaciar();
                    if (b != null) {
                        mostrarEnviando(false);
                        recargar();
                        mostrarConfirmacion(cuerpo.getPedidoId(), cuerpo.getTotal());
                    } else {
                        Toast.makeText(appContext, appContext.getString(R.string.pedido_confirmado_msg,
                                cuerpo.getPedidoId(), Formato.precio(cuerpo.getTotal())), Toast.LENGTH_LONG).show();
                    }
                } else if (b != null) {
                    mostrarEnviando(false);
                    mostrarErrorPedido(ApiClient.mensajeDeError(requireContext(), response));
                }
            }

            @Override
            public void onFailure(@NonNull Call<PedidoCreadoResponse> call, @NonNull Throwable t) {
                if (b == null) return;
                mostrarEnviando(false);
                mostrarErrorPedido(ApiClient.mensajeDeFallo(requireContext(), t));
            }
        });
    }

    private void mostrarEnviando(boolean enviando) {
        b.progressBar.setVisibility(enviando ? View.VISIBLE : View.GONE);
        b.btnConfirmar.setEnabled(!enviando);
        b.btnConfirmar.setText(enviando ? R.string.enviando : R.string.confirmar_pedido);
    }

    private void mostrarConfirmacion(int pedidoId, double total) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.pedido_confirmado_titulo)
                .setMessage(getString(R.string.pedido_confirmado_msg, pedidoId, Formato.precio(total)))
                .setPositiveButton(R.string.aceptar, null)
                .show();
    }

    private void mostrarErrorPedido(String detalle) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.pedido_error_titulo)
                .setMessage(detalle + "\n\n" + getString(R.string.carrito_conservado))
                .setPositiveButton(R.string.aceptar, null)
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        b = null; // la petición POST NO se cancela: si ya salió hacia el servidor, el resultado debe procesarse
    }
}
