package com.example.myflamiingoapp;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myflamiingoapp.services.MQTTService;

public class BrokerActivity extends AppCompatActivity {

    private static final String TAG = "BrokerActivity";

    AutoCompleteTextView txtBroker;
    EditText txtPuerto;

    Button btnConectar;
    ProgressBar progreso;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_broker);

        txtBroker = findViewById(R.id.txtBroker);
        txtPuerto = findViewById(R.id.txtPuerto);

        btnConectar = findViewById(R.id.btnConectar);
        progreso = findViewById(R.id.progreso);

        String[] brokers = {

                "192.168.1.104",
                "192.168.0.112",
                "192.168.0.150",
                "broker.hivemq.com"

        };

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_dropdown_item_1line,
                        brokers);

        txtBroker.setAdapter(adapter);

        txtBroker.setText("192.168.1.104", false);

        txtPuerto.setText("1883");

        btnConectar.setOnClickListener(v -> conectar());

    }

    private void conectar() {

        String ip = txtBroker.getText().toString();

        ip = ip.trim();
        ip = ip.replace(" ", "");

        if (!validarIP(ip)) {

            txtBroker.setError("Dirección IP inválida");

            return;

        }

        int puerto;

        try {

            puerto = Integer.parseInt(
                    txtPuerto.getText().toString().trim());

        }
        catch (Exception e) {

            txtPuerto.setError("Puerto inválido");

            return;

        }

        if (puerto < 1 || puerto > 65535) {

            txtPuerto.setError("Puerto fuera de rango");

            return;

        }

        btnConectar.setEnabled(false);

        progreso.setVisibility(ProgressBar.VISIBLE);

        String finalIp = ip;
        int finalPuerto = puerto;

        new Thread(() -> {

            Log.d(TAG,
                    "Intentando conectar a tcp://"
                            + finalIp
                            + ":"
                            + finalPuerto);

            boolean conectado =
                    MQTTService.getInstance().connect(finalIp, finalPuerto);

            runOnUiThread(() -> {

                progreso.setVisibility(ProgressBar.GONE);

                btnConectar.setEnabled(true);

                if (conectado) {

                    Log.d(TAG, "Broker conectado.");

                    Intent intent =
                            new Intent(BrokerActivity.this,
                                    LoginActivity.class);

                    startActivity(intent);

                    finish();

                } else {

                    Log.e(TAG, "No fue posible conectar.");

                    txtBroker.setError("No fue posible conectar al Broker");

                }

            });

        }).start();

    }

    private boolean validarIP(String ip) {

        String[] partes = ip.split("\\.");

        if (partes.length != 4)
            return false;

        try {

            for (String parte : partes) {

                int numero = Integer.parseInt(parte);

                if (numero < 0 || numero > 255)
                    return false;

            }

        } catch (NumberFormatException e) {

            return false;

        }

        return true;

    }

}