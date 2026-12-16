package model;

public class Marque {
    private int idMarque;
    private String marque;

    public Marque() {}

    public Marque(int idMarque, String marque) {
        this.idMarque = idMarque;
        this.marque = marque;
    }

    public Marque(String marque) {
        this.marque = marque;
    }

    public int getIdMarque() { return idMarque; }
    public void setIdMarque(int idMarque) { this.idMarque = idMarque; }

    public String getMarque() { return marque; }
    public void setMarque(String marque) { this.marque = marque; }

    @Override
    public String toString() {
        return "Marque{id=" + idMarque + ", marque='" + marque + "'}";
    }
}