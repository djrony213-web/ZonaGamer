package com.example.zonagamer.Dao;

import com.example.zonagamer.Clases.Juego;
import java.util.List;

public interface ZonaDAO {
    List<Juego> obtenerTodo() throws PersistenciaException;

    void insertar(Juego juego) throws PersistenciaException;

    void actualizar(Juego juego) throws PersistenciaException;

    void eliminar(String codigoVenta) throws PersistenciaException;
}
