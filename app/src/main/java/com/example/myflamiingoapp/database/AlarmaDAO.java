package com.example.myflamiingoapp.database;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface AlarmaDAO {

    @Insert
    void insertar(Alarma alarma);

    @Delete
    void eliminar(Alarma alarma);

    @Query("SELECT * FROM alarmas ORDER BY id DESC")
    List<Alarma> obtenerTodas();

}