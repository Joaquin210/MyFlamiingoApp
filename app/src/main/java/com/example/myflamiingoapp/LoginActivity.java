package com.example.myflamiingoapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myflamiingoapp.database.AppDatabase;
import com.example.myflamiingoapp.database.Usuario;
import com.example.myflamiingoapp.database.UsuarioDAO;
import com.example.myflamiingoapp.services.AppInitializer;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class LoginActivity extends AppCompatActivity {

    private static final String TAG = "MyFlamingo";

    private EditText txtUsuario;
    private EditText txtPassword;

    private Button btnIngresar;
    private Button btnRegistrar;

    private UsuarioDAO usuarioDAO;

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Log.d(TAG, "Abriendo LoginActivity...");

        AppInitializer.initialize(getApplicationContext());

        setContentView(R.layout.activity_login);

        txtUsuario = findViewById(R.id.txtUsuario);
        txtPassword = findViewById(R.id.txtPassword);

        btnIngresar = findViewById(R.id.btnIngresar);
        btnRegistrar = findViewById(R.id.btnRegistrar);

        usuarioDAO = AppDatabase
                .getInstance(this)
                .usuarioDAO();

        btnIngresar.setOnClickListener(v -> ingresar());

        btnRegistrar.setOnClickListener(v -> {

            Intent intent = new Intent(
                    LoginActivity.this,
                    RegistrarseActivity.class
            );

            startActivity(intent);

        });

    }

    private void ingresar() {

        String usuario =
                txtUsuario.getText().toString().trim();

        String password =
                txtPassword.getText().toString();

        if (TextUtils.isEmpty(usuario) ||
                TextUtils.isEmpty(password)) {

            Toast.makeText(
                    this,
                    "Ingrese usuario y contraseña.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        executor.execute(() -> {

            Usuario u =
                    usuarioDAO.login(usuario, password);

            runOnUiThread(() -> {

                if (u != null) {

                    Log.d(TAG, "Login correcto.");

                    Intent intent =
                            new Intent(
                                    LoginActivity.this,
                                    DashboardActivity.class
                            );

                    startActivity(intent);

                    finish();

                } else {

                    Toast.makeText(
                            LoginActivity.this,
                            "Usuario o contraseña incorrectos.",
                            Toast.LENGTH_SHORT
                    ).show();

                }

            });

        });

    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }

}