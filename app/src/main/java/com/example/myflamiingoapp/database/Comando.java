package com.example.myflamiingoapp.database;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "comandos")
public class Comando {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private String nombre;

    private String programa;

    private String fecha;

    public Comando(String nombre,
                   String programa,
                   String fecha) {

        this.nombre = nombre;
        this.programa = programa;
        this.fecha = fecha;

    }

    public int getId() {

        return id;

    }

    public void setId(int id) {

        this.id = id;

    }

    public String getNombre() {

        return nombre;

    }

    public void setNombre(String nombre) {

        this.nombre = nombre;

    }

    public String getPrograma() {

        return programa;

    }

    public void setPrograma(String programa) {

        this.programa = programa;

    }

    public String getFecha() {

        return fecha;

    }

    public void setFecha(String fecha) {

        this.fecha = fecha;

    }

}