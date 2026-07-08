package com.example.myflamiingoapp.database;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface ComandoDAO {

    @Insert
    void insertar(Comando comando);

    @Update
    void actualizar(Comando comando);

    @Delete
    void eliminar(Comando comando);

    @Query("SELECT * FROM comandos ORDER BY nombre")
    List<Comando> obtenerTodos();

}