package com.example.myflamiingoapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class DashboardActivity extends AppCompatActivity {

    private Button btnCargarPrueba;
    private Button btnParametros;
    private Button btnNuevoDispositivo;
    private Button btnHistorial;
    private Button btnProgramar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        btnCargarPrueba = findViewById(R.id.btnCargarPrueba);
        btnParametros = findViewById(R.id.btnParametros);
        btnNuevoDispositivo = findViewById(R.id.btnNuevoDispositivo);
        btnHistorial = findViewById(R.id.btnHistorial);
        btnProgramar = findViewById(R.id.btnProgramar);

        // Cargar prueba
        btnCargarPrueba.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, GraphicsActivity.class);
            startActivity(intent);
        });

        // Ajustar parámetros
        btnParametros.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, ParametersActivity.class);
            startActivity(intent);
        });

        // Conectar nuevo dispositivo
        btnNuevoDispositivo.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, NewdeviceActivity.class);
            startActivity(intent);
        });

        // Historial
        btnHistorial.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, HistoryActivity.class);
            startActivity(intent);
        });

        // Programar dispositivo
        btnProgramar.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, ProgramActivity.class);
            startActivity(intent);
        });
    }
}