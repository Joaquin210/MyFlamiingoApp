package com.example.myflamiingoapp;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myflamiingoapp.R;

import java.util.ArrayList;

public class ONOFFActivity extends AppCompatActivity {

    private Spinner spinnerReferencePort;
    private Button btnUpload;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_onoffactivity);

        spinnerReferencePort = findViewById(R.id.spinnerReferencePort);
        btnUpload = findViewById(R.id.btnUploadProgram);

        ArrayList<Integer> ports = new ArrayList<>();

        for(int i=1;i<=4;i++)
            ports.add(i);

        spinnerReferencePort.setAdapter(
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_dropdown_item,
                        ports));

        btnUpload.setOnClickListener(v->{

            // TODO MQTT
            // Enviar programa ON/OFF
            // Esperar respuesta
            // Regresar al menú principal

        });

    }

}