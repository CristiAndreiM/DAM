package ro.ase.magazin_telefon;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface TelefonDAO {
    @Insert
    void insertTelefon(Telefon telefon);

    @Query("SELECT * FROM telefoane")
    List<Telefon> getTelefoane();

    @Query("SELECT * FROM telefoane WHERE marca = :marca AND pret < :pret_MAX")
    List<Telefon> getTelefoaneDupaMarca_Pret(String marca, double pret_MAX);

    @Query("UPDATE telefoane " +
            "set pret = (1 - :procent/100) * pret " +
            "Where second = 1")
    int scadePretSecond(double procent);

    @Query("DELETE FROM telefoane WHERE stoc < :stocinput")
    int stergeTelefoaneDupaStoc(int stocinput);
}
