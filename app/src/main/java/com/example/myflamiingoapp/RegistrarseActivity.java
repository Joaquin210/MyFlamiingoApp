package com.example.myflamiingoapp;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myflamiingoapp.database.AppDatabase;
import com.example.myflamiingoapp.database.Usuario;
import com.example.myflamiingoapp.database.UsuarioDAO;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class RegistrarseActivity extends AppCompatActivity {

    private EditText etUsuario;
    private EditText etPassword;
    private EditText etConfirmar;

    private Button btnRegistrar;
    private Button btnCancelar;

    private UsuarioDAO usuarioDAO;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registrarse);

        etUsuario = findViewById(R.id.etUsuario);
        etPassword = findViewById(R.id.etPassword);
        etConfirmar = findViewById(R.id.etConfirmar);

        //spTipo = findViewById(R.id.spTipo);

        btnRegistrar = findViewById(R.id.btnRegistrar);
        btnCancelar = findViewById(R.id.btnCancelar);

        usuarioDAO = AppDatabase
                .getInstance(this)
                .usuarioDAO();

        btnRegistrar.setOnClickListener(v -> registrar());

        btnCancelar.setOnClickListener(v -> finish());
    }

    private void registrar() {

        String usuario = etUsuario.getText().toString().trim();
        String password = etPassword.getText().toString();
        String confirmar = etConfirmar.getText().toString();
        String tipo = "OPERADOR";

        if (!validarCampos(usuario, password, confirmar))
            return;

        executor.execute(() -> {

            Usuario existente = usuarioDAO.buscarUsuario(usuario);

            if (existente != null) {

                runOnUiThread(() ->
                        Toast.makeText(
                                this,
                                "Ese usuario ya existe.",
                                Toast.LENGTH_SHORT
                        ).show());

                return;
            }

            Usuario nuevo = new Usuario(
                    usuario,
                    password,
                    tipo
            );

            usuarioDAO.insertar(nuevo);

            runOnUiThread(() -> {

                Toast.makeText(
                        this,
                        "Usuario registrado correctamente.",
                        Toast.LENGTH_SHORT
                ).show();

                finish();

            });

        });

    }

    private boolean validarCampos(String usuario,
                                  String password,
                                  String confirmar) {

        if (TextUtils.isEmpty(usuario) ||
                TextUtils.isEmpty(password) ||
                TextUtils.isEmpty(confirmar)) {

            Toast.makeText(
                    this,
                    "Complete todos los campos.",
                    Toast.LENGTH_SHORT
            ).show();

            return false;
        }

        if (usuario.contains(" ")) {

            Toast.makeText(
                    this,
                    "El usuario no debe contener espacios.",
                    Toast.LENGTH_SHORT
            ).show();

            return false;
        }

        if (password.length() < 6) {

            Toast.makeText(
                    this,
                    "La contraseña debe tener al menos 6 caracteres.",
                    Toast.LENGTH_SHORT
            ).show();

            return false;
        }

        if (!password.equals(confirmar)) {

            Toast.makeText(
                    this,
                    "Las contraseñas no coinciden.",
                    Toast.LENGTH_SHORT
            ).show();

            return false;
        }

        return true;
    }


    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }

}