package model;

import java.sql.SQLException;
import java.util.List;

import dao.CommandeDAO;

public class Livraison{
	private int frais;
	private int idCommande;
	private int id;
	private Commande commande;
    private CommandeDAO comDao = new CommandeDAO();
	
	public Livraison(int frais,int commande) {
		try {
			setFrais(frais);
			setIdCommande(commande);
		}catch(LivraisonException e) {
			e.printStackTrace();	
		}
	}
	public void setFrais(int frais) throws LivraisonException {
		if((3000>frais) && !(frais>7000)) {
			throw new LivraisonException("Erreur !!!!! , frais incopatible");
		}else {
			this.frais = frais;
		}
	}
	public void setCommande() throws SQLException, CommandeException {
		List<Commande> commande = comDao.trouverParId(this.id);
		this.commande = commande.getFirst();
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