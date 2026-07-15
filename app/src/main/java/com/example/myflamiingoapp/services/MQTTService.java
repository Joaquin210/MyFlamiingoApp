package com.example.myflamiingoapp.services;

import android.util.Log;

import com.example.myflamiingoapp.database.AppDatabase;
import com.example.myflamiingoapp.database.Conexion;

import org.eclipse.paho.client.mqttv3.IMqttDeliveryToken;
import org.eclipse.paho.client.mqttv3.MqttCallbackExtended;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.json.JSONObject;

import java.util.concurrent.Executors;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

public class MQTTService {

    private static final String TAG = "MQTT";

    private static MQTTService instance;

    private MqttClient client;

    private AppDatabase database;

    // Dispositivos detectados por MQTT
    private final Set<Integer> devices = new TreeSet<>();

    private static final String CMD_DATOS_CONEXION =
            "DatosConexion";
    // Topics
    private static final String TOPIC_REQUEST =
            "hvac/myflamingo/request";

    private static final String TOPIC_RESPONSE =
            "hvac/myflamingo/response";

    private MQTTService() {
    }

    public static synchronized MQTTService getInstance() {

        if (instance == null) {
            instance = new MQTTService();
        }

        return instance;

    }

    public void initialize(AppDatabase database){

        this.database = database;

        Log.d(TAG,"Base de datos enlazada correctamente.");

    }

    public boolean connect(String ip,int puerto){

        try{

            if(client!=null && client.isConnected()){

                Log.d(TAG,"MQTT ya estaba conectado.");

                return true;

            }

            String serverURI =
                    "tcp://" + ip + ":" + puerto;

            Log.d(TAG,"Conectando a " + serverURI);

            client = new MqttClient(
                    serverURI,
                    MqttClient.generateClientId(),
                    null);

            MqttConnectOptions options =
                    new MqttConnectOptions();

            options.setAutomaticReconnect(true);
            options.setCleanSession(true);

            client.setCallback(new MqttCallbackExtended() {

                @Override
                public void connectComplete(boolean reconnect,
                                            String serverURI) {

                    Log.d(TAG,"================================");
                    Log.d(TAG,"MQTT conectado.");
                    Log.d(TAG,"Servidor: " + serverURI);

                    try{

                        client.subscribe(TOPIC_RESPONSE);
                        client.subscribe("hvac/all/+");

                        Log.d(TAG, "Suscrito a hvac/all/+");
                        Log.d(TAG, "Suscrito a " + TOPIC_RESPONSE);

                    }
                    catch(Exception e){

                        Log.e(TAG, "Error al suscribirse", e);

                    }

                }

                @Override
                public void connectionLost(Throwable cause) {

                    Log.e(TAG,
                            "Conexión perdida",
                            cause);

                }

                @Override
                public void deliveryComplete(
                        IMqttDeliveryToken token) {

                    Log.d(TAG,
                            "Mensaje enviado.");

                }

                @Override
                public void messageArrived(
                        String topic,
                        MqttMessage message)
                        throws Exception {

                    String payload =
                            new String(message.getPayload());

                    Log.d(TAG,"==============================");
                    Log.d(TAG,"Mensaje recibido");
                    Log.d(TAG,"Topic: " + topic);
                    Log.d(TAG,"Payload: " + payload);

                    if(topic.equals(TOPIC_RESPONSE)){guardarConexion(payload);}
                    else if(topic.startsWith("hvac/all/")){
                        try{
                            String[] partes = topic.split("/");
                            int id = Integer.parseInt(partes[2]);
                            addDevice(id);
                        }
                        catch(Exception e){
                            Log.e(TAG, "Error detectando dispositivo", e);
                        }

                    }

                }

            });

            client.connect(options);

            return true;

        }
        catch(Exception e){

            Log.e(TAG,
                    "Error conectando MQTT",
                    e);

            return false;

        }

    }

    public void disconnect(){

        try{

            if(client!=null && client.isConnected()){

                client.disconnect();

                Log.d(TAG,
                        "MQTT desconectado.");

            }

        }
        catch(Exception e){

            Log.e(TAG,
                    "Error al desconectar",
                    e);

        }

    }

    public boolean isConnected(){

        return client!=null &&
                client.isConnected();

    }

    private void guardarConexion(String payload){

        Executors.newSingleThreadExecutor().execute(() -> {

            try{

                Log.d(TAG,"--------------------------------");
                Log.d(TAG,"Procesando configuración recibida...");

                JSONObject json = new JSONObject(payload);

                String broker =
                        json.getString("broker");

                int puerto =
                        json.getInt("puerto");

                String ssid =
                        json.getString("ssid");

                String password =
                        json.getString("password");

                Log.d(TAG,"Broker : " + broker);
                Log.d(TAG,"Puerto : " + puerto);
                Log.d(TAG,"SSID   : " + ssid);
                Log.d(TAG,"PASS   : " + password);

                if(database == null){

                    Log.e(TAG,
                            "La base de datos no fue inicializada.");

                    return;

                }

                Log.d(TAG,
                        "Borrando conexiones anteriores...");

                database.conexionDAO().borrarTodo();

                Conexion conexion =
                        new Conexion(
                                broker,
                                puerto,
                                true,
                                ssid,
                                password
                        );

                Log.d(TAG,
                        "Insertando nueva conexión...");

                database.conexionDAO().insertar(conexion);

                Log.d(TAG,
                        "Configuración guardada correctamente.");

                imprimirConexionActual();

                Log.d(TAG,"================================");
                Log.d(TAG,"Configuración guardada en Room.");
                Log.d(TAG,"================================");

            }
            catch(Exception e){

                Log.e(TAG,
                        "Error guardando configuración",
                        e);

            }

        });

    }
    public void solicitarDatosConexion(){

        Log.d(TAG,"================================");
        Log.d(TAG,"Solicitando datos de conexión...");
        Log.d(TAG,"Topic : " + TOPIC_REQUEST);

        publish(
                TOPIC_REQUEST,
                CMD_DATOS_CONEXION
        );

    }
    public void publish(String topic,String mensaje){

        try{

            if(client==null || !client.isConnected()){

                Log.e(TAG,
                        "No hay conexión MQTT.");

                return;

            }

            Log.d(TAG,"Publicando...");
            Log.d(TAG,"Topic : " + topic);
            Log.d(TAG,"Mensaje : " + mensaje);

            MqttMessage mqttMessage =
                    new MqttMessage(mensaje.getBytes());

            mqttMessage.setQos(1);

            client.publish(topic,mqttMessage);

        }
        catch(Exception e){

            Log.e(TAG,
                    "Error publicando",
                    e);

        }

    }
    public Conexion obtenerConexionActual(){

        if(database==null){

            Log.e(TAG,
                    "Base de datos no inicializada.");

            return null;

        }

        return database
                .conexionDAO()
                .obtenerConexionActual();

    }
    public boolean databaseReady(){

        return database!=null;

    }
    public void imprimirConexionActual(){

        Executors.newSingleThreadExecutor().execute(() -> {

            try{

                Conexion conexion =
                        database
                                .conexionDAO()
                                .obtenerConexionActual();

                if(conexion==null){

                    Log.d(TAG,
                            "No existe ninguna conexión.");

                    return;

                }

                Log.d(TAG,"============== ROOM ==============");
                Log.d(TAG,
                        "Broker : "
                                + conexion.getBroker());

                Log.d(TAG,
                        "Puerto : "
                                + conexion.getPuerto());

                Log.d(TAG,
                        "SSID : "
                                + conexion.getSsidWifi());

                Log.d(TAG,
                        "PASS : "
                                + conexion.getPasswordWifi());

                Log.d(TAG,"==================================");

            }
            catch(Exception e){

                Log.e(TAG,
                        "Error leyendo Room",
                        e);

            }

        });

    }
    public void addDevice(int id){

        if(id <= 0)
            return;

        synchronized (devices){

            devices.add(id);

        }

        Log.d(TAG,
                "Dispositivo detectado: " + id);

    }
    public List<Integer> getDevices(){

        synchronized (devices){

            return new ArrayList<>(devices);

        }

    }
}


