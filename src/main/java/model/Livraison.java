package model;

public class Livraison{
	private int frais;
	private int idCommande;
	private int id;
	
	public Livraison(int id,int frais,int commande) {
		try {
			setFrais(frais);
			setIdCommande(commande);
			setIdLivraison(id);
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