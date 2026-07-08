package com.example.myflamiingoapp;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.Description;
import com.github.mikephil.charting.data.LineData;

public class GraphicsActivity extends AppCompatActivity {

    private Spinner spDispositivos;
    private Spinner spPuerto;
    private Button btnIniciar;
    private LineChart lineChart;
    private TextView txtValor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_graphics);

        spDispositivos = findViewById(R.id.spDispositivos);
        spPuerto = findViewById(R.id.spPuerto);
        btnIniciar = findViewById(R.id.btnIniciar);
        lineChart = findViewById(R.id.lineChart);
        txtValor = findViewById(R.id.txtValor);

        configurarSpinners();
        configurarGrafica();

        btnIniciar.setOnClickListener(v -> {

            /*
             Aquí posteriormente:

             1. Obtener dispositivo seleccionado.

             2. Obtener puerto seleccionado.

             3. Iniciar recepción de datos.

             4. Agregar puntos a la gráfica.

             */

        });

    }

    private void configurarSpinners() {

        String[] dispositivos = {
                "Dispositivo 1",
                "Dispositivo 2"
        };

        ArrayAdapter<String> adapterDispositivo =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_dropdown_item,
                        dispositivos);

        spDispositivos.setAdapter(adapterDispositivo);


        String[] puertos = {
                "Puerto 1",
                "Puerto 2",
                "Puerto 3",
                "Puerto 4"
        };

        ArrayAdapter<String> adapterPuerto =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_dropdown_item,
                        puertos);

        spPuerto.setAdapter(adapterPuerto);

    }

    private void configurarGrafica() {

        Description description = new Description();
        description.setText("Lecturas en tiempo real");

        lineChart.setDescription(description);

        lineChart.setTouchEnabled(true);

        lineChart.setDragEnabled(true);

        lineChart.setScaleEnabled(true);

        lineChart.setPinchZoom(true);

        lineChart.setData(new LineData());

        lineChart.invalidate();

    }

}