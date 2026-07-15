package com.example.myflamiingoapp;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myflamiingoapp.R;

public class PidActivity extends AppCompatActivity {

    private EditText txtKp;
    private EditText txtKd;
    private EditText txtKi;
    private EditText txtTiempo1;
    private EditText txtTiempo2;

    private Button btnUpload;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pid);

        txtKp = findViewById(R.id.txtKp);
        txtKd = findViewById(R.id.txtKd);
        txtKi = findViewById(R.id.txtKi);
        txtTiempo1 = findViewById(R.id.txtTiempo1);
        txtTiempo2 = findViewById(R.id.txtTiempo2);

        btnUpload = findViewById(R.id.btnUploadPID);

        requestCurrentValues();

        btnUpload.setOnClickListener(v -> {

            // TODO MQTT

            // Leer valores

            float kp = Float.parseFloat(txtKp.getText().toString());
            float kd = Float.parseFloat(txtKd.getText().toString());
            float ki = Float.parseFloat(txtKi.getText().toString());
            float t1 = Float.parseFloat(txtTiempo1.getText().toString());
            float t2 = Float.parseFloat(txtTiempo2.getText().toString());

            // Enviar parámetros al ESP32

        });

    }

    private void requestCurrentValues(){

        // TODO MQTT
        // Solicitar parámetros actuales

        txtKp.setText("0.00");
        txtKd.setText("0.00");
        txtKi.setText("0.00");
        txtTiempo1.setText("0.00");
        txtTiempo2.setText("0.00");

    }

}