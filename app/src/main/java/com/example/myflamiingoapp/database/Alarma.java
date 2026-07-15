package com.example.myflamiingoapp.database;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "alarmas")
public class Alarma {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private String fecha;

    private String descripcion;

    public Alarma(String fecha,
                  String descripcion) {

        this.fecha = fecha;
        this.descripcion = descripcion;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {

        this.id = id;

    }

    public String getFecha() {

        return fecha;

    }

    public void setFecha(String fecha) {

        this.fecha = fecha;

    }

    public String getDescripcion() {

        return descripcion;

    }

    public void setDescripcion(String descripcion) {

        this.descripcion = descripcion;

    }

}