package model;

public class Produit{
	private String couleur,marque,taille;
	
	public void setCouleur(String color) throws ProduitException {
		if(!color.isEmpty()) {
			this.couleur = color;
		}else {
			throw new ProduitException("couleur null");
		}
	}
	public void setTaille(String taille) throws ProduitException {
		if(!taille.isEmpty()) {
			this.taille = taille;
		}else {
			throw new ProduitException("taille null");
		}
	}
	public void setMarque(String marque) throws ProduitException {
		if(!marque.isEmpty()) {
			this.marque = marque;
		}else {
			throw new ProduitException("marque null");
		}
	}
	public Produit(String couleur,String marque,String taille) throws ProduitException{
		this.setCouleur(couleur);
		this.setMarque(marque);
		this.setTaille(taille);
	}
}