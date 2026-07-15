package com.example.myflamiingoapp.database;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface ConexionDAO {

    @Insert
    void insertar(Conexion conexion);

    @Update
    void actualizar(Conexion conexion);

    @Delete
    void eliminar(Conexion conexion);

    @Query("SELECT * FROM conexion ORDER BY id DESC LIMIT 1")
    Conexion obtenerUltimaConexion();

    @Query("SELECT * FROM conexion WHERE ultimaConexion = 1 LIMIT 1")
    Conexion obtenerConexionActual();

    @Query("DELETE FROM conexion")
    void borrarTodo();

    @Query("UPDATE conexion SET ultimaConexion = 0")
    void resetUltimaConexion();
}