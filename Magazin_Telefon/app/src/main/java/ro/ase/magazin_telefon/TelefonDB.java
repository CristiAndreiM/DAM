package ro.ase.magazin_telefon;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Entity;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(entities = {Telefon.class}, version = 1, exportSchema = false)
public abstract class TelefonDB extends RoomDatabase {
    private static TelefonDB instance;
    public static final String databaseName = "telefoane.db";

    public static TelefonDB getInstance(Context context) {
        if(instance == null) {
            instance = Room.databaseBuilder(context, TelefonDB.class, databaseName)
                    .allowMainThreadQueries()
                    .fallbackToDestructiveMigration(true)
                    .build();
        }
        return instance;
    }

    public abstract TelefonDAO getTelefonDAO();
}
