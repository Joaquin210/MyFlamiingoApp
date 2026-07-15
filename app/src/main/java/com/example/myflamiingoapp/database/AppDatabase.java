package com.example.myflamiingoapp.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(
        entities = {
                Usuario.class,
                Conexion.class,
                Alarma.class,
                Comando.class
        },
        version = 1,
        exportSchema = false
)

public abstract class AppDatabase extends RoomDatabase {

    private static AppDatabase instancia;

    public abstract UsuarioDAO usuarioDAO();
    public abstract ConexionDAO conexionDAO();
    public abstract AlarmaDAO alarmaDAO();
    public abstract ComandoDAO comandoDAO();

    public static synchronized AppDatabase getInstance(Context context) {

        if (instancia == null) {

            instancia = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class,
                            "MyFlamingo.db"
                    )

                    .fallbackToDestructiveMigration()

                    .build();
        }

        return instancia;
    }

}