package com.freshmarket.app.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;

import com.freshmarket.app.model.Producto;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Operaciones sobre la tabla local "favoritos_local". */
public class FavoritosDao {

    private final FreshMarketDbHelper helper;

    public FavoritosDao(Context context) {
        this.helper = FreshMarketDbHelper.getInstance(context);
    }

    public void insertar(Producto p) {
        ContentValues cv = new ContentValues();
        cv.put("producto_id", p.getId());
        cv.put("nombre", p.getNombre());
        cv.put("precio", p.getPrecio());
        cv.put("categoria", p.getCategoria());
        cv.put("imagen_url", p.getImagenUrl());
        helper.getWritableDatabase().insertWithOnConflict(FreshMarketDbHelper.TABLA_FAVORITOS, null, cv,
                android.database.sqlite.SQLiteDatabase.CONFLICT_REPLACE);
    }

    public void eliminar(int productoId) {
        helper.getWritableDatabase().delete(FreshMarketDbHelper.TABLA_FAVORITOS, "producto_id = ?",
                new String[]{String.valueOf(productoId)});
    }

    /** Ids de todos los productos favoritos (para pintar el corazón en el catálogo). */
    public Set<Integer> obtenerIds() {
        Set<Integer> ids = new HashSet<>();
        try (Cursor c = helper.getReadableDatabase().rawQuery(
                "SELECT producto_id FROM " + FreshMarketDbHelper.TABLA_FAVORITOS, null)) {
            while (c.moveToNext()) {
                ids.add(c.getInt(0));
            }
        }
        return ids;
    }

    /** SELECT * para FavoritosFragment. Se devuelven como Producto (sin stock ni descripción). */
    public List<Producto> obtenerTodos() {
        List<Producto> lista = new ArrayList<>();
        try (Cursor c = helper.getReadableDatabase().rawQuery(
                "SELECT producto_id, nombre, precio, categoria, imagen_url FROM "
                        + FreshMarketDbHelper.TABLA_FAVORITOS + " ORDER BY nombre", null)) {
            while (c.moveToNext()) {
                lista.add(Producto.desdeFavorito(c.getInt(0), c.getString(1), c.getDouble(2),
                        c.getString(3), c.getString(4)));
            }
        }
        return lista;
    }
}
