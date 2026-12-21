package com.freshmarket.app.network;

import android.content.Context;

import com.freshmarket.app.R;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * Cliente Retrofit único para toda la app + utilidades para convertir errores en mensajes legibles.
 */
public final class ApiClient {

    /**
     * URL base de la API.
     *  - Emulador de Android Studio con XAMPP en el mismo PC: 10.0.2.2 (alias del localhost del PC).
     *  - Móvil físico por Wi-Fi: la IP local del PC, p. ej. "http://192.168.1.X/freshmarket_api/".
     * Debe terminar siempre en "/".
     */
    public static final String BASE_URL = "http://10.0.2.2/freshmarket_api/";

    private static ApiService servicio;

    private ApiClient() {
    }

    public static synchronized ApiService getServicio() {
        if (servicio == null) {
            OkHttpClient http = new OkHttpClient.Builder()
                    .connectTimeout(8, TimeUnit.SECONDS)
                    .readTimeout(10, TimeUnit.SECONDS)
                    .writeTimeout(10, TimeUnit.SECONDS)
                    .build();

            servicio = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(http)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build()
                    .create(ApiService.class);
        }
        return servicio;
    }

    /** Mensaje para una respuesta HTTP no exitosa: usa el campo "mensaje" del JSON de error si existe. */
    public static String mensajeDeError(Context ctx, Response<?> respuesta) {
        try {
            if (respuesta.errorBody() != null) {
                JsonObject o = JsonParser.parseString(respuesta.errorBody().string()).getAsJsonObject();
                if (o.has("mensaje")) {
                    return o.get("mensaje").getAsString();
                }
            }
        } catch (Exception ignorada) {
            // el cuerpo no era JSON (p. ej. página de error de Apache): se usa el mensaje genérico
        }
        return ctx.getString(R.string.error_servidor_http, respuesta.code());
    }

    /** Mensaje para un fallo de red o de parseo (el servidor apagado, sin Internet, JSON inválido...). */
    public static String mensajeDeFallo(Context ctx, Throwable t) {
        if (t instanceof IOException) {
            return ctx.getString(R.string.error_conexion);
        }
        return ctx.getString(R.string.error_respuesta);
    }
}
