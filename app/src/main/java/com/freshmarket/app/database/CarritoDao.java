package com.freshmarket.app.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.freshmarket.app.model.ItemCarrito;
import com.freshmarket.app.model.Producto;

import java.util.ArrayList;
import java.util.List;

/** Operaciones CRUD sobre la tabla local "carrito_local". */
public class CarritoDao {

    private final FreshMarketDbHelper helper;

    public CarritoDao(Context context) {
        this.helper = FreshMarketDbHelper.getInstance(context);
    }

    /**
     * INSERT si el producto no estaba en el carrito, o UPDATE sumando cantidad si ya estaba.
     * La cantidad resultante nunca supera el stock conocido del producto.
     *
     * @return la cantidad total que queda en el carrito para ese producto
     */
    public int anadir(Producto p, int cantidad) {
        SQLiteDatabase db = helper.getWritableDatabase();
        int existente = cantidadDe(db, p.getId());
        int nueva = existente + cantidad;
        if (p.getStock() > 0 && nueva > p.getStock()) {
            nueva = p.getStock();
        }

        ContentValues cv = new ContentValues();
        cv.put("cantidad", nueva);
        cv.put("precio", p.getPrecio()); // refresca el precio por si ha cambiado en el servidor
        cv.put("stock", p.getStock());

        if (existente > 0) {
            db.update(FreshMarketDbHelper.TABLA_CARRITO, cv, "producto_id = ?",
                    new String[]{String.valueOf(p.getId())});
        } else {
            cv.put("producto_id", p.getId());
            cv.put("nombre", p.getNombre());
            cv.put("imagen_url", p.getImagenUrl());
            db.insert(FreshMarketDbHelper.TABLA_CARRITO, null, cv);
        }
        return nueva;
    }

    /** Vuelve a insertar una línea completa (se usa para «Deshacer» tras borrar con swipe). */
    public void insertar(ItemCarrito item) {
        ContentValues cv = new ContentValues();
        cv.put("producto_id", item.getProductoId());
        cv.put("nombre", item.getNombre());
        cv.put("precio", item.getPrecio());
        cv.put("cantidad", item.getCantidad());
        cv.put("imagen_url", item.getImagenUrl());
        cv.put("stock", item.getStock());
        helper.getWritableDatabase().insertWithOnConflict(FreshMarketDbHelper.TABLA_CARRITO, null, cv,
                SQLiteDatabase.CONFLICT_REPLACE);
    }

    /** SELECT * para pintar el carrito. */
    public List<ItemCarrito> obtenerTodos() {
        List<ItemCarrito> lista = new ArrayList<>();
        try (Cursor c = helper.getReadableDatabase().rawQuery(
                "SELECT id_local, producto_id, nombre, precio, cantidad, imagen_url, stock FROM "
                        + FreshMarketDbHelper.TABLA_CARRITO + " ORDER BY id_local", null)) {
            while (c.moveToNext()) {
                lista.add(new ItemCarrito(c.getLong(0), c.getInt(1), c.getString(2),
                        c.getDouble(3), c.getInt(4), c.getString(5), c.getInt(6)));
            }
        }
        return lista;
    }

    /** UPDATE de la cantidad de una línea. */
    public void actualizarCantidad(int productoId, int cantidad) {
        ContentValues cv = new ContentValues();
        cv.put("cantidad", cantidad);
        helper.getWritableDatabase().update(FreshMarketDbHelper.TABLA_CARRITO, cv, "producto_id = ?",
                new String[]{String.valueOf(productoId)});
    }

    /** DELETE de una línea concreta. */
    public void eliminar(int productoId) {
        helper.getWritableDatabase().delete(FreshMarketDbHelper.TABLA_CARRITO, "producto_id = ?",
                new String[]{String.valueOf(productoId)});
    }

    /** DELETE global: se ejecuta cuando el pedido se confirma con éxito. */
    public void vaciar() {
        helper.getWritableDatabase().delete(FreshMarketDbHelper.TABLA_CARRITO, null, null);
    }

    /** Número total de unidades en el carrito (valor del badge del menú). */
    public int contarUnidades() {
        try (Cursor c = helper.getReadableDatabase().rawQuery(
                "SELECT COALESCE(SUM(cantidad), 0) FROM " + FreshMarketDbHelper.TABLA_CARRITO, null)) {
            return c.moveToFirst() ? c.getInt(0) : 0;
        }
    }

    private int cantidadDe(SQLiteDatabase db, int productoId) {
        try (Cursor c = db.rawQuery("SELECT cantidad FROM " + FreshMarketDbHelper.TABLA_CARRITO
                + " WHERE producto_id = ?", new String[]{String.valueOf(productoId)})) {
            return c.moveToFirst() ? c.getInt(0) : 0;
        }
    }
}
