package ro.ase.lab;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

// Cerinta 7: operatiile SQL
@Dao
public interface ZborDAO {

    // INSERT - intoarce id-ul generat
    @Insert
    long insertZbor(Zbor zbor);

    // SELECT fara parametri
    @Query("SELECT * FROM zboruri")
    List<Zbor> getZboruri();

    // SELECT cu parametru
    @Query("SELECT * FROM zboruri WHERE pret < :pretMax")
    List<Zbor> getZboruriMaiIeftineDe(double pretMax);

    // UPDATE fara parametri (pe obiect) - folosit la editare
    @Update
    void updateZbor(Zbor zbor);

    // UPDATE cu parametri - intoarce numarul de randuri modificate
    @Query("UPDATE zboruri SET pret = pret * (1 + :procent / 100.0) WHERE companie = :companie")
    int majorarePret(double procent, String companie);

    // DELETE pe obiect
    @Delete
    void deleteZbor(Zbor zbor);

    // DELETE cu parametru - intoarce numarul de randuri sterse
    @Query("DELETE FROM zboruri WHERE nrLocuri < :n")
    int deleteZboruriCuLocuriSub(int n);
}
