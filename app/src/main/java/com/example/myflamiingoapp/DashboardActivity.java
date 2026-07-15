package com.example.myflamiingoapp;
import com.example.myflamiingoapp.services.MQTTService;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.NumberPicker;
import android.widget.Spinner;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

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

    public void abrirFormularioPruebas(View view)
    {
        formularioPruebas();
    }

    private void formularioPruebas()
    {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);

        android.view.LayoutInflater inflater = getLayoutInflater();
        android.view.View dialogView = inflater.inflate(R.layout.dialog_probe, null);

        // Obtener los NumberPicker desde la vista del diálogo
        NumberPicker npHoras = dialogView.findViewById(R.id.npHoras);
        NumberPicker npMinutos = dialogView.findViewById(R.id.npMinutos);
        NumberPicker npSegundos = dialogView.findViewById(R.id.npSegundos);

        // Configurar horas
        npHoras.setMinValue(0);
        npHoras.setMaxValue(99);
        npHoras.setValue(0);

        // Configurar minutos
        npMinutos.setMinValue(0);
        npMinutos.setMaxValue(59);
        npMinutos.setValue(0);

        // Configurar segundos
        npSegundos.setMinValue(0);
        npSegundos.setMaxValue(59);
        npSegundos.setValue(0);

        Spinner device = dialogView.findViewById(R.id.spDevice);

        List<Integer> dispositivos = MQTTService.getInstance().getDevices();

        List<String> dispositivosSpinner = new ArrayList<>();

        for (Integer id : dispositivos) {
            dispositivosSpinner.add("Dispositivo " + id);
        }

        ArrayAdapter<String> adapterDispositivos =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        dispositivosSpinner
                );

        adapterDispositivos.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        device.setAdapter(adapterDispositivos);

        Spinner port = dialogView.findViewById(R.id.spPort);
        String[] puertos = {"PORT1", "PORT2", "PORT3", "CURRENT"};
        ArrayAdapter<String> adapterPort = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                puertos
        );
        port.setAdapter(adapterPort);
        Spinner spPeriodoMuestreo = dialogView.findViewById(R.id.spPeriodoMuestreo);
        String[] periodosMuestreo = {"1 min", "5 min", "10 min", "15 min"};
        ArrayAdapter<String> adapterPeriodo = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                periodosMuestreo
        );

        // Diseño de la lista desplegable
        adapterPeriodo.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spPeriodoMuestreo.setAdapter(adapterPeriodo);


        builder.setView(dialogView);
        builder.setTitle("INICIAR PRUEBA");

        builder.setPositiveButton("SIGUIENTE", null);
        builder.setNegativeButton("CANCELAR",
                (dialog, which) -> dialog.dismiss());

        AlertDialog dialog = builder.create();
        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, GraphicsActivity.class);
            startActivity(intent);
        });
    }
}