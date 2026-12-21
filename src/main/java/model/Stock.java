package model;

public class Stock {
    private String couleur;
    private String taille;
    private int nombre;
    private int prix_unitaire;
    private int idStock;

    public void setCouleur(String couleur) throws StockException {
        if (couleur == null || couleur.isBlank()) {
            throw new StockException("couleur invalide");
        }
        this.couleur = couleur;
    }

    public void setTaille(String taille) throws StockException {
        if (taille == null || taille.isBlank()) {
            throw new StockException("taille invalide");
        }
        this.taille = taille;
    }

    /* FIX : autoriser 0 (rupture de stock) — avant ça refusait <= 0 */
    public void setNombre(int nb) throws StockException {
        if (nb < 0) {
            throw new StockException("nombre négatif");
        }
        this.nombre = nb;
    }

    public void setPrixUnitaire(int nb) throws StockException {
        if (nb <= 0) {
            throw new StockException("prix unitaire <= 0");
        }
        this.prix_unitaire = nb;
    }

    public void setIdStock(int id) {
        this.idStock = id;
    }

    public int getIdStock()        { return this.idStock; }
    public String getCouleur()     { return this.couleur; }
    public String getTaille()      { return this.taille; }
    public int getNombre()         { return this.nombre; }
    public int getPrixUnitaire()   { return this.prix_unitaire; }

    public Stock() {}

    public Stock(int idStock, String couleur, String taille, int nombre, int prix_unitaire) {
        try { setCouleur(couleur); }       catch (StockException e) { e.printStackTrace(); }
        try { setTaille(taille); }         catch (StockException e) { e.printStackTrace(); }
        try { setNombre(nombre); }         catch (StockException e) { e.printStackTrace(); }
        setIdStock(idStock);
        try { setPrixUnitaire(prix_unitaire); } catch (StockException e) { e.printStackTrace(); }
    }

    @Override
    public String toString() {
        return "Stock{id=" + idStock + ", couleur='" + couleur + "', taille='" + taille
             + "', nombre=" + nombre + ", prix=" + prix_unitaire + "}";
    }
}