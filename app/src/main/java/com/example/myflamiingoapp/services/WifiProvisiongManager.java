package com.example.myflamiingoapp.services;

import android.app.Activity;
import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkRequest;
import android.net.NetworkSpecifier;
import android.net.wifi.WifiNetworkSpecifier;
import android.os.Build;
import android.util.Log;

import androidx.annotation.NonNull;

import com.example.myflamiingoapp.database.Conexion;

public class WifiProvisiongManager {

    private static final String TAG = "WifiProvision";

    //====================================================
    // Datos del Access Point del ESP32
    //====================================================

    private static final String ESP32_SSID = "HVAC_Config";

    private static final String ESP32_PASSWORD = "12345678";

    private static final int NETWORK_READY_DELAY = 500;

    //====================================================
    // Variables
    //====================================================

    private final Activity activity;

    private final ConnectivityManager connectivityManager;

    private ConnectivityManager.NetworkCallback networkCallback;

    //====================================================
    // Listener
    //====================================================

    public interface ProvisionListener {

        void onBuscando();

        void onConectando();

        void onConectado();

        void onEnviando();

        void onExito();

        void onError(String mensaje);

    }

    //====================================================
    // Constructor
    //====================================================

    public WifiProvisiongManager(Activity activity) {

        this.activity = activity;

        connectivityManager =

                (ConnectivityManager)

                        activity.getSystemService(
                                Context.CONNECTIVITY_SERVICE);

    }

    //====================================================
    // Método principal
    //====================================================

    public void iniciarProvisionamiento(

            Conexion conexion,

            ProvisionListener listener) {

        Log.d(TAG, "=================================");
        Log.d(TAG, "Iniciando Provisionamiento");
        Log.d(TAG, "=================================");

        Log.d(TAG,
                "Broker : "
                        + conexion.getBroker());

        Log.d(TAG,
                "Puerto : "
                        + conexion.getPuerto());

        Log.d(TAG,
                "SSID : "
                        + conexion.getSsidWifi());

        listener.onBuscando();

        conectarESP32(

                conexion,

                listener

        );

    }

    //====================================================
    // Conexión al ESP32
    //====================================================

    private void conectarESP32(

            Conexion conexion,

            ProvisionListener listener){

        listener.onConectando();

        Log.d(TAG,"=================================");
        Log.d(TAG,"Solicitando conexión al ESP32...");
        Log.d(TAG,"SSID : " + ESP32_SSID);

        WifiNetworkSpecifier wifiNetworkSpecifier =

                new WifiNetworkSpecifier.Builder()

                        .setSsid(ESP32_SSID)

                        .setWpa2Passphrase(
                                ESP32_PASSWORD)

                        .build();


        NetworkRequest networkRequest =

                new NetworkRequest.Builder()

                        .addTransportType(
                                NetworkCapabilities.TRANSPORT_WIFI)

                        .setNetworkSpecifier(
                                wifiNetworkSpecifier)

                        .build();


        networkCallback =
                new ConnectivityManager.NetworkCallback(){

                    @Override
                    public void onAvailable(@NonNull Network network){

                        super.onAvailable(network);

                        Log.d(TAG,"ESP32 conectado correctamente.");

                        connectivityManager.bindProcessToNetwork(network);

                        Log.d(TAG,"Proceso asociado a la red HVAC_Config.");

                        // Esperamos un momento para que Android
                        // termine de enrutar el tráfico.
                        activity.runOnUiThread(() -> {

                            new android.os.Handler(
                                    android.os.Looper.getMainLooper())
                                    .postDelayed(() -> {

                                        Log.d(TAG,
                                                "Red lista. Iniciando configuración del ESP32.");

                                        listener.onConectado();

                                    }, NETWORK_READY_DELAY);

                        });

                    }

                    @Override
                    public void onUnavailable(){

                        super.onUnavailable();

                        Log.e(TAG,
                                "No fue posible encontrar HVAC_Config.");

                        activity.runOnUiThread(() -> {

                            listener.onError(
                                    "No se encontró HVAC_Config.");

                        });

                    }


                    @Override
                    public void onLost(
                            @NonNull Network network){

                        super.onLost(network);

                        Log.d(TAG,
                                "Conexión con ESP32 perdida.");

                    }

                };


        connectivityManager.requestNetwork(

                networkRequest,

                networkCallback

        );

    }
    //====================================================
    // Cancelar Provisionamiento
    //====================================================

    public void cancelarProvisionamiento(){

        try{

            if(networkCallback != null){

                connectivityManager.unregisterNetworkCallback(
                        networkCallback);

                Log.d(TAG,
                        "NetworkCallback eliminado.");

            }

            connectivityManager.bindProcessToNetwork(null);

            Log.d(TAG,
                    "Proceso liberado de la red HVAC_Config.");

        }
        catch(Exception e){

            Log.e(TAG,
                    "Error liberando NetworkCallback",
                    e);

        }

    }

    //====================================================
    // Finalizar
    //====================================================

    public void liberar(){

        cancelarProvisionamiento();

    }

    //====================================================
    // Estado de conexión
    //====================================================

    public boolean estaConectado(){

        Network network =
                connectivityManager.getActiveNetwork();

        if(network == null){

            return false;

        }

        NetworkCapabilities capabilities =
                connectivityManager
                        .getNetworkCapabilities(network);

        if(capabilities == null){

            return false;

        }

        return capabilities.hasTransport(
                NetworkCapabilities.TRANSPORT_WIFI);

    }

}