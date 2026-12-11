package com.example.myapplication;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(entities = {Bicicleta.class}, version = 1, exportSchema = false)
public abstract class BazaDate extends RoomDatabase {
    private static BazaDate instanta=null;
    public abstract BicicletaDAO bicicletaDAO();
    public static synchronized BazaDate getInstance(Context context) {
        if (instanta == null) {
            instanta = Room.databaseBuilder(context.getApplicationContext(), BazaDate.class, "baza_biciclete").build();
        }
        return instanta;
    }
}
