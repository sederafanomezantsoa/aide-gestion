package model;

import java.sql.SQLException;
import dao.CommandeDAO;

public class Livraison {
    private int frais;
    private int idCommande;        // ← id de la COMMANDE
    private int id;                // ← id de la LIVRAISON
    private String dateLivraison;
    private Commande commande;

    // ❌ SUPPRIMÉ : private CommandeDAO comDao = new CommandeDAO();
    //    → cause du "Too many connections"

    public Livraison(int frais, int commande) {
        try {
            setFrais(frais);
            setIdCommande(commande);
        } catch (LivraisonException e) {
            e.printStackTrace();
        }
    }

    public void setFrais(int frais) throws LivraisonException {
        if ((3000 > frais) && !(frais > 7000)) {
            throw new LivraisonException("frais incompatible");
        } else {
            this.frais = frais;
        }
    }

    /* ✅ FIX 1 : le DAO est créé localement, pas en champ.
       ✅ FIX 2 : on utilise this.idCommande (pas this.id). */
    public void setCommande() throws SQLException, CommandeException {
        CommandeDAO dao = new CommandeDAO();
        try {
            this.commande = dao.trouverParId(this.idCommande);   // ← idCommande, PAS id
        } finally {
            dao.fermer();   // ferme la connexion après usage
        }
    }

    public String getDateLivraison() {
        return this.dateLivraison;
    }

    public void setDateLivraison(String dateLivraison) throws LivraisonException {
        if (dateLivraison == null || dateLivraison.isBlank()) {
            throw new LivraisonException("date de livraison invalide");
        }
        this.dateLivraison = dateLivraison;
    }

    public Commande getCommande() {
        return this.commande;
    }

    public void setIdLivraison(int id) {
        this.id = id;
    }

    public void setIdCommande(int commande) {
        this.idCommande = commande;
    }

    public int getIdLivraison() {
        return this.id;
    }

    public int getIdCommande() {
        return this.idCommande;
    }

    public int getFrais() {
        return this.frais;
    }
}