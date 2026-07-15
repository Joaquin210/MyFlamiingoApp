package com.example.myflamiingoapp;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TableLayout;

import androidx.appcompat.app.AppCompatActivity;

public class HistoryActivity extends AppCompatActivity {

    private TableLayout tableHistory;

    private Button btnRegresar;
    private Button btnReset;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        tableHistory = findViewById(R.id.tableHistory);

        btnRegresar = findViewById(R.id.btnRegresar);
        btnReset = findViewById(R.id.btnReset);

        /*
         ================================
         Backend
         ================================

         Aquí se consultará la base de datos
         Room y se agregará una TableRow por
         cada registro almacenado.

         Cada fila contendrá:

         Fecha/Hora
         Descripción del evento

         */

        btnRegresar.setOnClickListener(v -> finish());

        btnReset.setOnClickListener(v -> {

            /*
             Backend

             Mostrar un AlertDialog:

             ¿Desea borrar todo el historial?

             Si acepta:

                 historyDao.deleteAll();

                 tableHistory.removeViews(1,
                 tableHistory.getChildCount()-1);

             */

        });

    }

}