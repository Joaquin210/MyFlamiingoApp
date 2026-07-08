package com.example.myflamiingoapp.database;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "conexion")
public class Conexion {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private String broker;
    private int puerto;
    private boolean ultimaConexion;

    // NUEVOS CAMPOS
    private String ssidWifi;
    private String passwordWifi;

    public Conexion(String broker,
                    int puerto,
                    boolean ultimaConexion,
                    String ssidWifi,
                    String passwordWifi) {

        this.broker = broker;
        this.puerto = puerto;
        this.ultimaConexion = ultimaConexion;
        this.ssidWifi = ssidWifi;
        this.passwordWifi = passwordWifi;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getBroker() {
        return broker;
    }

    public void setBroker(String broker) {
        this.broker = broker;
    }

    public int getPuerto() {
        return puerto;
    }

    public void setPuerto(int puerto) {
        this.puerto = puerto;
    }

    public boolean isUltimaConexion() {
        return ultimaConexion;
    }

    public void setUltimaConexion(boolean ultimaConexion) {
        this.ultimaConexion = ultimaConexion;
    }

    public String getSsidWifi() {
        return ssidWifi;
    }

    public void setSsidWifi(String ssidWifi) {
        this.ssidWifi = ssidWifi;
    }

    public String getPasswordWifi() {
        return passwordWifi;
    }

    public void setPasswordWifi(String passwordWifi) {
        this.passwordWifi = passwordWifi;
    }
}