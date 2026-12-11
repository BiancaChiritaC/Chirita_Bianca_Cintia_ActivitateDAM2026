package com.example.myapplication;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface BicicletaDAO {
    @Insert
    long insert(Bicicleta bicicleta);

    @Query("SELECT * FROM biciclete")
    List<Bicicleta> getAllBiciclete();

    @Query("SELECT * FROM biciclete WHERE marca = :marca LIMIT 1")
    Bicicleta getBicicletaByMarca(String marca);

    @Update
    void update(Bicicleta bicicleta);

    @Delete
    void delete(Bicicleta bicicleta);

    @Query("DELETE FROM biciclete")
    void deleteAll();
}
