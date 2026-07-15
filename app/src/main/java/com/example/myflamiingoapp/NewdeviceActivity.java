package com.example.myflamiingoapp;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.myflamiingoapp.database.Conexion;
import com.example.myflamiingoapp.services.AppInitializer;
import com.example.myflamiingoapp.services.WifiProvisiongManager;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

import java.util.concurrent.Executors;

public class NewdeviceActivity extends AppCompatActivity {
    private static final String TAG = "NewDevice";
    //====================================================
    // UI
    //===================================================
    private TextView txtEstado;
    private TextView txtDescripcion;
    private View viewLed;
    private boolean configuracionFinalizada = false;
    private Button btnCancelar;
    private ProgressBar progressProvision;
    //====================================================
    // Datos
    //====================================================
    private Conexion conexion;
    private WifiProvisiongManager wifiManager;
    //====================================================
    // Estados
    //====================================================
    private enum EstadoProvision{
        CARGANDO,
        BUSCANDO,
        CONECTANDO,
        ENVIANDO,
        FINALIZADO,
        ERROR
    }
    @Override
    protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_newdevice);
        txtEstado=findViewById(R.id.txtEstado);
        txtDescripcion=findViewById(R.id.txtDescripcion);
        viewLed=findViewById(R.id.viewLed);
        btnCancelar=findViewById(R.id.btnCancelar);
        progressProvision=findViewById(
                R.id.progressProvision);
        wifiManager =
                new WifiProvisiongManager(this);
        progressProvision.setVisibility(View.GONE);
        btnCancelar.setOnClickListener(v -> {
            if(configuracionFinalizada){
                finish();
                return;
            }
            new AlertDialog.Builder(this)
                    .setTitle("Cancelar")
                    .setMessage("¿Desea cancelar la configuración del dispositivo?")
                    .setPositiveButton("Sí",(dialog,which)->{
                        wifiManager.cancelarProvisionamiento();
                        finish();
                    })
                    .setNegativeButton("No",null)
                    .show();
        });
        cambiarEstado(
                EstadoProvision.CARGANDO,
                "Preparando...",
                "Obteniendo la configuración del sistema.",
                R.drawable.led_gray
        );
        cargarConfiguracion();
    }
    //====================================================
    // Room
    //====================================================
    private void cargarConfiguracion(){
        Executors.newSingleThreadExecutor().execute(() -> {
            try{
                conexion =
                        AppInitializer
                                .getDatabase()
                                .conexionDAO()
                                .obtenerConexionActual();
                runOnUiThread(() -> {
                    if(conexion==null){
                        cambiarEstado(
                                EstadoProvision.ERROR,
                                "Error",
                                "No existe una configuración guardada.",
                                R.drawable.led_red
                        );
                        return;
                    }
                    iniciarProvisionamiento();
                });
            }
            catch(Exception e){
                Log.e(TAG,
                        "Error leyendo Room",
                        e);
            }
        });
    }
    //====================================================
    // Provisionamiento
    //====================================================
    private void iniciarProvisionamiento(){
        progressProvision.setVisibility(View.VISIBLE);
        new android.os.Handler().postDelayed(() -> {
            if(progressProvision.getVisibility()==View.VISIBLE){
                progressProvision.setVisibility(View.GONE);
                wifiManager.cancelarProvisionamiento();
                cambiarEstado(
                        EstadoProvision.ERROR,
                        "Tiempo agotado",
                        "No se encontró ningún dispositivo en modo configuración.",
                        R.drawable.led_red
                );
            }
        },30000);
        wifiManager.iniciarProvisionamiento(
                conexion,
                new WifiProvisiongManager.ProvisionListener() {
                    @Override
                    public void onBuscando() {
                        cambiarEstado(
                                EstadoProvision.BUSCANDO,
                                "Buscando...",
                                "Buscando HVAC_Config...",
                                R.drawable.led_red
                        );
                    }
                    @Override
                    public void onConectando() {
                        cambiarEstado(
                                EstadoProvision.CONECTANDO,
                                "Conectando...",
                                "Conectando con el ESP32...",
                                R.drawable.led_yelow
                        );
                    }
                    @Override
                    public void onConectado() {
                        Log.d(TAG,
                                "ESP32 conectado.");
                        cambiarEstado(
                                EstadoProvision.ENVIANDO,
                                "Configurando...",
                                "Enviando configuración...",
                                R.drawable.led_yelow
                        );
                        enviarConfiguracionESP32();
                    }
                    @Override
                    public void onEnviando() {
                    }
                    @Override
                    public void onExito() {
                    }
                    @Override
                    public void onError(String mensaje) {
                        progressProvision.setVisibility(
                                View.GONE);
                        cambiarEstado(
                                EstadoProvision.ERROR,
                                "Error",
                                mensaje,
                                R.drawable.led_red
                        );
                    }
                }
        );
    }
    private void cambiarEstado(
            EstadoProvision estado,
            String titulo,
            String descripcion,
            int led){
        txtEstado.setText(titulo);
        txtDescripcion.setText(descripcion);
        viewLed.setBackgroundResource(led);
    }
    @Override
    protected void onDestroy(){
        super.onDestroy();
        wifiManager.liberar();
    }
    private void enviarConfiguracionESP32(){
        Executors.newSingleThreadExecutor().execute(() -> {
            HttpURLConnection connection = null;
            try{
                Log.d(TAG,"================================");
                Log.d(TAG,"Enviando configuración al ESP32");
                URL url =
                        new URL("http://192.168.4.1/config");
                connection =
                        (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("POST");
                connection.setConnectTimeout(10000);
                connection.setReadTimeout(10000);
                connection.setDoOutput(true);
                String parametros =
                        "ssid=" + conexion.getSsidWifi()
                                + "&pass=" + conexion.getPasswordWifi()
                                + "&broker=" + conexion.getBroker();
                Log.d(TAG,"POST:");
                Log.d(TAG,parametros);
                OutputStream os =
                        connection.getOutputStream();
                os.write(parametros.getBytes());
                os.flush();
                os.close();
                int responseCode =
                        connection.getResponseCode();
                Log.d(TAG,
                        "HTTP " + responseCode);
                BufferedReader reader =
                        new BufferedReader(
                                new InputStreamReader(
                                        connection.getInputStream()
                                )
                        );
                StringBuilder respuesta =
                        new StringBuilder();
                String linea;
                while((linea = reader.readLine()) != null){
                    respuesta.append(linea);
                }
                reader.close();
                Log.d(TAG,
                        "Respuesta ESP32: "
                                + respuesta);
                runOnUiThread(() -> {
                    progressProvision.setVisibility(
                            View.GONE);
                    if(responseCode == 200){
                        cambiarEstado(
                                EstadoProvision.FINALIZADO,
                                "Configurado",
                                "Dispositivo configurado correctamente.",
                                R.drawable.led_green
                        );
                        configuracionFinalizada = true;
                        btnCancelar.setText("Volver al menú");
                    }
                    else{
                        cambiarEstado(
                                EstadoProvision.ERROR,
                                "Error",
                                "El ESP32 respondió con error.",
                                R.drawable.led_red
                        );
                    }
                });
            }
            catch(Exception e){
                Log.e(TAG,
                        "Error enviando configuración",
                        e);
                runOnUiThread(() -> {
                    progressProvision.setVisibility(
                            View.GONE);
                    cambiarEstado(
                            EstadoProvision.ERROR,
                            "Error",
                            "No fue posible configurar el dispositivo.",
                            R.drawable.led_red
                    );
                });
            }
            finally{
                if(connection!=null){
                    connection.disconnect();
                }
                wifiManager.liberar();
            }
        });
    }
}
