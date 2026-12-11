package ro.ase.lab;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

// Cerinta 7: baza de date (singleton, ca la Seminar09)
@Database(entities = {Zbor.class}, version = 1, exportSchema = false)
public abstract class ZborDB extends RoomDatabase {
    private static ZborDB instance;
    public static final String DATABASE_NAME = "zboruri.db";

    public static ZborDB getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(context, ZborDB.class, DATABASE_NAME)
                    .allowMainThreadQueries()
                    .fallbackToDestructiveMigration(true)
                    .build();
        }
        return instance;
    }

    public abstract ZborDAO getZborDAO();
}
