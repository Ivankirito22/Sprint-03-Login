package com.freshmarket.app.util;

import android.view.View;

import androidx.annotation.StringRes;

import com.freshmarket.app.R;
import com.google.android.material.snackbar.Snackbar;

/** Crea Snackbars ancladas encima del menú inferior para que no lo tapen. */
public final class Mensajes {

    private Mensajes() {
    }

    public static Snackbar crear(View vista, @StringRes int texto, int duracion) {
        return anclar(vista, Snackbar.make(vista, texto, duracion));
    }

    public static Snackbar crear(View vista, CharSequence texto, int duracion) {
        return anclar(vista, Snackbar.make(vista, texto, duracion));
    }

    private static Snackbar anclar(View vista, Snackbar snackbar) {
        View nav = vista.getRootView().findViewById(R.id.bottom_nav);
        if (nav != null) {
            snackbar.setAnchorView(nav);
        }
        return snackbar;
    }
}
