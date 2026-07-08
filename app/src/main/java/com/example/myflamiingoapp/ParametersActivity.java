package com.example.myflamiingoapp;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import com.example.myflamiingoapp.services.MQTTService;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.HashMap;
public class ParametersActivity extends AppCompatActivity {
    private Spinner spDispositivo;
    private Spinner spPuerto;
    private Spinner spParametro;
    private Spinner spValor;
    private EditText etValor;
    private Button btnAceptar;
    private Button btnCancelar;
    private final HashMap<String, String> comandos = new HashMap<>();
@Override
protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    setContentView(R.layout.activity_parameters);
    spDispositivo = findViewById(R.id.spDispositivo);
    spPuerto = findViewById(R.id.spPuerto);
    spParametro = findViewById(R.id.spParametro);
    spValor = findViewById(R.id.spValor);
    etValor = findViewById(R.id.etValor);
    btnAceptar = findViewById(R.id.btnAceptar);
    btnCancelar = findViewById(R.id.btnCancelar);
    inicializarComandos();
    cargarSpinners();
    // Detectar cuando cambia el parámetro seleccionado
    spParametro.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
        @Override
        public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
            String parametro = parent.getItemAtPosition(position).toString();
            onParametroChanged(parametro);
        }
        @Override
        public void onNothingSelected(AdapterView<?> parent) {
        }
    });
    btnAceptar.setOnClickListener(v -> enviarParametro());
    btnCancelar.setOnClickListener(v -> finish());
}
private void inicializarComandos() {
    comandos.put("SETPOINT", "SP");
    comandos.put("DIFERENCIAL", "DIF");
    comandos.put("HISTERESIS", "HYS");
    comandos.put("OFFSET", "OFFSET");
    comandos.put("TIPO DE LECTURA", "TIPO");
    comandos.put("UNIDAD", "UNIDAD");
    comandos.put("RANGO MINIMO", "RMIN");
    comandos.put("RANGO MAXIMO", "RMAX");
    comandos.put("FILTRO", "FILTRO");
    comandos.put("ALARMA SUPERIOR", "ALSUP");
    comandos.put("ALARMA INFERIOR", "ALINF");
}
private void onParametroChanged(String parametro) {
    if (parametro.equals("TIPO DE LECTURA")) {
        etValor.setVisibility(View.GONE);
        spValor.setVisibility(View.VISIBLE);
        cargarTiposLectura();
    }
    else if (parametro.equals("UNIDAD")) {
        etValor.setVisibility(View.GONE);
        spValor.setVisibility(View.VISIBLE);
        try {
            // Por ahora usaremos TEMPERATURA como valor por defecto.
            // Después lo cambiaremos para leer el tipo real del dispositivo.
            int tipo = 0;
            cargarEscalas(tipo);
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }
    else {
        spValor.setVisibility(View.GONE);
        etValor.setVisibility(View.VISIBLE);
    }
}
private void cargarTiposLectura() {
    ArrayList<String> lista = new ArrayList<>();
    lista.add("TEMPERATURA");
    lista.add("HUMEDAD");
    lista.add("PRESION");
    lista.add("CAUDAL");
    lista.add("VELOCIDAD");
    lista.add("DISTANCIA");
    lista.add("NIVEL");
    lista.add("GAS / CONCENTRACION");
    lista.add("ENERGIA TERMICA");
    lista.add("PH");
    lista.add("SALINIDAD");
    lista.add("AMPERES");
    ArrayAdapter<String> adapter = new ArrayAdapter<>(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            lista);
    spValor.setAdapter(adapter);
}
private void cargarEscalas(int tipo) {
    ArrayList<String> lista = new ArrayList<>();
    switch (tipo) {
        case 0: // TEMPERATURA
            lista.add("C");
            lista.add("F");
            lista.add("K");
            break;
        case 1: // HUMEDAD
            lista.add("%RH");
            lista.add("g/m3");
            lista.add("kg/kg");
            break;
        case 2: // PRESION
            lista.add("Pa");
            lista.add("kPa");
            lista.add("MPa");
            lista.add("bar");
            lista.add("mbar");
            lista.add("psi");
            lista.add("atm");
            lista.add("mmHg");
            lista.add("inHg");
            break;
        case 3: // CAUDAL
            lista.add("m3/s");
            lista.add("L/min");
            lista.add("L/s");
            lista.add("m3/h");
            lista.add("CFM");
            break;
        case 4: // VELOCIDAD
            lista.add("m/s");
            lista.add("km/h");
            lista.add("RPM");
            break;
        case 5: // DISTANCIA
            lista.add("m");
            lista.add("mm");
            lista.add("cm");
            lista.add("in");
            lista.add("ft");
            break;
        case 6: // NIVEL
            lista.add("m");
            lista.add("mm");
            lista.add("cm");
            lista.add("in");
            lista.add("ft");
            lista.add("%");
            break;
        case 7: // GAS / CONCENTRACION
            lista.add("ppm");
            lista.add("%");
            lista.add("mg/m3");
            break;
        case 8: // ENERGIA TERMICA
            lista.add("J");
            lista.add("kJ");
            lista.add("kcal");
            break;
        case 9: // PH
            lista.add("pH");
            break;
        case 10: // SALINIDAD
            lista.add("ppt");
            lista.add("%");
            break;
        case 11: // AMPERES
            lista.add("mA");
            lista.add("A");
            break;
    }
    ArrayAdapter<String> adapter = new ArrayAdapter<>(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            lista);
    spValor.setAdapter(adapter);
}
private void enviarParametro() {
    try {
        String dispositivo = spDispositivo.getSelectedItem().toString();
        String puerto = spPuerto.getSelectedItem().toString().replace("Puerto ", "");
        String parametro = spParametro.getSelectedItem().toString();
        String comando = comandos.get(parametro);
        if (comando == null) {
            return;
        }
        String valor;
        if (parametro.equals("TIPO DE LECTURA")) {
            valor = String.valueOf(
                    spValor.getSelectedItemPosition()
            );
        }
        else if (parametro.equals("UNIDAD")) {
            valor = obtenerCodigoUnidad();
        }
        else {
            valor = etValor.getText().toString().trim();
            if (valor.isEmpty()) {
                etValor.setError("Ingrese un valor");
                return;
            }
        }
        String topic =
                "hvac/control/" + dispositivo;
        String mensaje =
                comando + puerto + ":" + valor;
        MQTTService
                .getInstance()
                .publish(topic, mensaje);
        Toast.makeText(
                this,
                "Mensaje enviado correctamente.",
                Toast.LENGTH_SHORT
        ).show();
    }
    catch (Exception e) {
        e.printStackTrace();
    }
}
    private void cargarSpinners() {
// ===========================
// Dispositivos detectados por MQTT
// ===========================
        ArrayList<String> dispositivos = new ArrayList<>();
        for (Integer id : MQTTService
                .getInstance()
                .getDevices()) {
            dispositivos.add(String.valueOf(id));
        }
        ArrayAdapter<String> adDispositivo =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_dropdown_item,
                        dispositivos);
        spDispositivo.setAdapter(adDispositivo);
        // ===========================
        // Puertos
        // ===========================
        String[] puertos = {
                "Puerto 1",
                "Puerto 2",
                "Puerto 3",
                "Puerto 4"
        };
        ArrayAdapter<String> adPuerto =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_dropdown_item,
                        puertos);
        spPuerto.setAdapter(adPuerto);
        // ===========================
        // Parámetros
        // ===========================
        String[] parametros = {

                "SETPOINT",
                "DIFERENCIAL",
                "HISTERESIS",
                "OFFSET",
                "TIPO DE LECTURA",
                "UNIDAD",
                "RANGO MINIMO",
                "RANGO MAXIMO",
                "FILTRO",
                "ALARMA SUPERIOR",
                "ALARMA INFERIOR"
        };
        ArrayAdapter<String> adParametro =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_dropdown_item,
                        parametros);
        spParametro.setAdapter(adParametro);
    }
    private String obtenerCodigoUnidad() {
        return String.valueOf(
                spValor.getSelectedItemPosition() + 1
        );
    }
}
