package com.freshmarket.app.ui;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.freshmarket.app.database.CarritoDao;

/**
 * ViewModel compartido entre la Activity y todos los Fragments.
 * Mantiene el número de unidades del carrito para que el badge del menú inferior
 * se actualice al instante desde cualquier pantalla.
 */
public class CartViewModel extends AndroidViewModel {

    private final CarritoDao carritoDao;
    private final MutableLiveData<Integer> unidades = new MutableLiveData<>(0);

    public CartViewModel(@NonNull Application application) {
        super(application);
        carritoDao = new CarritoDao(application);
        refrescar();
    }

    public LiveData<Integer> getUnidades() {
        return unidades;
    }

    /** Vuelve a leer SQLite y notifica el nuevo total. Llamar tras cualquier cambio en el carrito. */
    public void refrescar() {
        unidades.setValue(carritoDao.contarUnidades());
    }
}
