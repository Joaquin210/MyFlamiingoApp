package com.example.myflamiingoapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myflamiingoapp.R;

import java.util.ArrayList;

public class ProgramActivity extends AppCompatActivity {

    private Spinner spinnerDevice;
    private Spinner spinnerOutput;
    private Spinner spinnerMode;
    private Button btnStartProgramming;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_program);

        spinnerDevice = findViewById(R.id.spinnerDevice);
        spinnerOutput = findViewById(R.id.spinnerOutput);
        spinnerMode = findViewById(R.id.spinnerMode);
        btnStartProgramming = findViewById(R.id.btnStartProgramming);

        loadSpinners();

        btnStartProgramming.setOnClickListener(v -> {

            String mode = spinnerMode.getSelectedItem().toString();

            switch (mode){

                case "ON/OFF":
                    startActivity(new Intent(this, ONOFFActivity.class));
                    break;

                case "PID":
                    startActivity(new Intent(this, PidActivity.class));
                    break;

                case "FUNCIÓN":
                    startActivity(new Intent(this, FuncionActivity.class));
                    break;
            }

        });

    }

    private void loadSpinners(){

        //---------------------------
        // Dispositivos (Pendiente MQTT)
        //---------------------------

        ArrayList<String> devices = new ArrayList<>();
        devices.add("Buscando dispositivos...");

        // TODO MQTT
        // Solicitar lista de dispositivos disponibles.

        spinnerDevice.setAdapter(new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                devices));

        //---------------------------
        // Outputs
        //---------------------------

        ArrayList<Integer> outputs = new ArrayList<>();

        for(int i=1;i<=16;i++)
            outputs.add(i);

        spinnerOutput.setAdapter(new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                outputs));

        //---------------------------
        // Modo
        //---------------------------

        ArrayList<String> modes = new ArrayList<>();

        modes.add("ON/OFF");
        modes.add("PID");
        modes.add("FUNCIÓN");

        spinnerMode.setAdapter(new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                modes));

    }

}