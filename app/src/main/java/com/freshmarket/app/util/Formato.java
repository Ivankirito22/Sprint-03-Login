package com.freshmarket.app.util;

import java.text.NumberFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Formateo de precios (2,45 €) y fechas (30/11/2026 15:47) para la interfaz. */
public final class Formato {

    private static final Locale ES = Locale.forLanguageTag("es-ES");

    private Formato() {
    }

    public static String precio(double valor) {
        return NumberFormat.getCurrencyInstance(ES).format(valor);
    }

    /** Convierte "2026-11-30 15:47:20" (MySQL DATETIME) a "30/11/2026 15:47". */
    public static String fecha(String fechaMysql) {
        try {
            Date d = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", ES).parse(fechaMysql);
            return new SimpleDateFormat("dd/MM/yyyy HH:mm", ES).format(d);
        } catch (ParseException | NullPointerException e) {
            return fechaMysql;
        }
    }

    /** Redondea a 2 decimales (evita 5.1899999 al sumar doubles). */
    public static double redondear(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }
}
