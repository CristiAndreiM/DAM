package ro.ase.magazin_telefon;

import java.io.Serializable;

public class Telefon implements Serializable {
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

    @Override
    public String toString() {
        String result;
        result = marca +  " | " + model +  " | " + stoc +  " | " + second;
        return result;
    }
}
