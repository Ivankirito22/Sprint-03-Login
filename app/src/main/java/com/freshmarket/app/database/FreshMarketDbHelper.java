package com.freshmarket.app.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/**
 * Crea y versiona la base de datos local "freshmarket_local.db".
 * Contiene el carrito (carrito_local) y la lista de favoritos (favoritos_local),
 * de forma que ambos sobreviven al cierre de la app y funcionan sin conexión.
 */
public class FreshMarketDbHelper extends SQLiteOpenHelper {

    public static final String DB_NAME = "freshmarket_local.db";
    public static final int DB_VERSION = 2;

    public static final String TABLA_CARRITO = "carrito_local";
    public static final String TABLA_FAVORITOS = "favoritos_local";

    private static FreshMarketDbHelper instancia;

    /** Singleton: una sola conexión compartida por toda la app. */
    public static synchronized FreshMarketDbHelper getInstance(Context context) {
        if (instancia == null) {
            instancia = new FreshMarketDbHelper(context.getApplicationContext());
        }
        return instancia;
    }

    private FreshMarketDbHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLA_CARRITO + " ("
                + "id_local INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "producto_id INTEGER NOT NULL UNIQUE, "
                + "nombre TEXT NOT NULL, "
                + "precio REAL NOT NULL, "
                + "cantidad INTEGER NOT NULL, "
                + "imagen_url TEXT, "
                + "stock INTEGER NOT NULL DEFAULT 99)");

        db.execSQL("CREATE TABLE " + TABLA_FAVORITOS + " ("
                + "producto_id INTEGER PRIMARY KEY, "
                + "nombre TEXT NOT NULL, "
                + "precio REAL NOT NULL, "
                + "categoria TEXT, "
                + "imagen_url TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Migración: de la versión 1 a la 2 solo se añade la columna stock (no se pierde el carrito)
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE " + TABLA_CARRITO + " ADD COLUMN stock INTEGER NOT NULL DEFAULT 99");
        }
    }
}
