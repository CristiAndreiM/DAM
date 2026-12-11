package ro.ase.lab;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

import java.io.Serializable;

// Cerinta 1 + Cerinta 7: clasa model, folosita si ca entitate Room
@Entity(tableName = "zboruri")
public class Zbor implements Serializable {
    @PrimaryKey(autoGenerate = true)
    private Long id;
    private String cod;
    private String destinatie;
    private String companie;
    private int nrLocuri;
    private double pret;
    private boolean international;

    // constructorul folosit de Room
    public Zbor() {
    }

    @Ignore
    public Zbor(String cod, String destinatie, String companie, int nrLocuri, double pret, boolean international) {
        this.cod = cod;
        this.destinatie = destinatie;
        this.companie = companie;
        this.nrLocuri = nrLocuri;
        this.pret = pret;
        this.international = international;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCod() {
        return cod;
    }

    public void setCod(String cod) {
        this.cod = cod;
    }

    public String getDestinatie() {
        return destinatie;
    }

    public void setDestinatie(String destinatie) {
        this.destinatie = destinatie;
    }

    public String getCompanie() {
        return companie;
    }

    public void setCompanie(String companie) {
        this.companie = companie;
    }

    public int getNrLocuri() {
        return nrLocuri;
    }

    public void setNrLocuri(int nrLocuri) {
        this.nrLocuri = nrLocuri;
    }

    public double getPret() {
        return pret;
    }

    public void setPret(double pret) {
        this.pret = pret;
    }

    public boolean isInternational() {
        return international;
    }

    public void setInternational(boolean international) {
        this.international = international;
    }

    // Cerinta 8: linia scrisa in fisierul txt
    public String scrieInFisier() {
        return cod + "," + destinatie + "," + companie + "," + pret;
    }

    // Cerinta 3: ArrayAdapter cu simple_list_item_1 afiseaza ce returneaza toString()
    @NonNull
    @Override
    public String toString() {
        return cod + " | " + destinatie + " | " + companie + " | " + pret + " lei | "
                + (international ? "Internațional" : "Intern");
    }
}
