package com.example.myflamiingoapp.services;

import android.content.Context;
import android.util.Log;

import com.example.myflamiingoapp.database.AppDatabase;

public class AppInitializer {

    private static final String TAG = "MyFlamingo";
    private static AppDatabase database;
    private static boolean initialized = false;

    public static synchronized void initialize(Context context) {

        // Evita inicializar dos veces
        if (initialized) {
            Log.d(TAG, "La aplicación ya estaba inicializada.");
            return;
        }

        Log.d(TAG, "========================================");
        Log.d(TAG, "Iniciando MyFlamingo...");
        Log.d(TAG, "========================================");

        // ==========================
        // Base de datos
        // ==========================

        Log.d(TAG, "Inicializando Base de Datos...");

        database = AppDatabase.getInstance(context);
        MQTTService.getInstance().initialize(database);

        Log.d(TAG, "Base de Datos inicializada correctamente.");

        // ==========================
        // MQTT
        // ==========================
        if (MQTTService.getInstance().isConnected()) {
            Log.d(TAG, "Solicitando datos de conexion...");
            MQTTService.getInstance().solicitarDatosConexion();
        } else {
            Log.e(TAG, "MQTT no está conectado.");

        }
        //Log.d(TAG, "Inicializando MQTT...");

        //boolean conectado = MQTTService.getInstance().connect();

        //if (conectado) {
       //     Log.d(TAG, "MQTT conectado correctamente.");
       // } else {
        //    Log.e(TAG, "No fue posible conectar con MQTT.");
       // }

        initialized = true;

        Log.d(TAG, "========================================");
        Log.d(TAG, "Inicialización finalizada.");
        Log.d(TAG, "========================================");
    }

    public static AppDatabase getDatabase() {
        return database;
    }

}