package ro.ase.magazin_telefon;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.io.Serializable;
@Entity(tableName = "telefoane")
public class Telefon implements Serializable {
    @PrimaryKey(autoGenerate = true)
    private Long id;
    private String marca;
    private String model;
    private double pret;
    private int stoc;
    private boolean second;

    public Telefon(String marca, String model, double pret, int stoc, boolean second) {
        this.marca = marca;
        this.model = model;
        this.pret = pret;
        this.stoc = stoc;
        this.second = second;
    }

    public String writeInFile() {
        return marca + ", " + model + ", " + pret + ", " + stoc +  ", " + second;
    }
    public boolean isSecond() {
        return second;
    }

    public void setSecond(boolean second) {
        this.second = second;
    }

    public int getStoc() {
        return stoc;
    }

    public void setStoc(int stoc) {
        this.stoc = stoc;
    }

    public double getPret() {
        return pret;
    }

    public void setPret(double pret) {
        this.pret = pret;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = marca;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }
    @Override
    public String toString() {
        String result;
        result = marca +  " | " + model +  " | " + stoc +  " | " + second;
        return result;
    }
}
