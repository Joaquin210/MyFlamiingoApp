package com.example.myflamiingoapp.database;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface UsuarioDAO {

    // Insertar un usuario
    @Insert
    void insertar(Usuario usuario);

    // Obtener todos los usuarios
    @Query("SELECT * FROM Usuarios")
    List<Usuario> obtenerTodos();

    // Buscar usuario por nombre
    @Query("SELECT * FROM Usuarios WHERE usuario = :usuario LIMIT 1")
    Usuario buscarUsuario(String usuario);

    // Buscar por usuario y contraseña
    @Query("SELECT * FROM Usuarios WHERE usuario = :usuario AND password = :password LIMIT 1")
    Usuario login(String usuario, String password);

    // Actualizar
    @Update
    void actualizar(Usuario usuario);

    // Eliminar
    @Delete
    void eliminar(Usuario usuario);

    // Contar usuarios
    @Query("SELECT COUNT(*) FROM Usuarios")
    int contarUsuarios();
}