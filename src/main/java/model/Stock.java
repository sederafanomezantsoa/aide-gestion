package model;

public class Stock{
	private String couleur;
	private String taille;
	private int nombre;
	private int prix_unitaire;
	private int idStock;
	
	public void setCouleur(String couleur) throws StockException {
		if(couleur.isBlank() || couleur.length()<=0 || couleur.isEmpty() || couleur == null) {
			throw new StockException("l action ajouter couleur n est pas réussi ,le couleur n est pas valide");
		}else {
			this.couleur = couleur;
		}
	}
	
	public void setTaille(String taille) throws StockException {
		if(taille.isBlank() || taille.length()<=0 || taille.isEmpty() || taille == null) {
			throw new StockException("l action ajouter taille n est pas réussi ,le taille n est pas valide");
		}else {
			this.taille = taille;
		}
	}
	
	public void setNombre(int nb) throws StockException {
		if(nb <= 0){
			throw new StockException("l action ajouter nombre n est pas réussi ,le nombre n est pas valide");
		}else {
			this.nombre = nb;
		}
	}
	
	public void setPrixUnitaire(int nb) throws StockException {
		if(nb <= 0){
			throw new StockException("l action ajouter prix unitaire n est pas réussi ,le prix n est pas valide");
		}else {
			this.prix_unitaire = nb;
		}
	}
	public void setIdStock(int id) {
		this.idStock = id;
	}
	public int getIdStock() {
		return this.idStock;
	}
	
	public String getCouleur() {	
		return this.couleur;
	}
	public String getTaille() {	
		return this.taille;
	}
	public int getNombre() {	
		return this.nombre;
	}
	public int getPrixUnitaire(){	
		return this.prix_unitaire;
	}
	
	
	
	
	
	public Stock() {}
	public Stock(int idStock,String couleur,String taille,int nombre) {
		try {
			setCouleur(couleur);
			setTaille(taille);
			setNombre(nombre);
			setIdStock(idStock);
			int prix_unitaire=0;
			if(taille =="M"|| taille=="L") {
				prix_unitaire = 20000;
			}
			else if(taille=="XL") {
				prix_unitaire = 22000;
			}
			setPrixUnitaire(prix_unitaire);
		}catch (StockException e) {
			e.printStackTrace();
		}
	}
}
















