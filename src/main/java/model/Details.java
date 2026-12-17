package model;

public class Details{
	private String couleur;
	private String taille;
	private int nombre;
	private String marque;
	private int idCommande;
	private int idDetails;
	private int prixUnitaire;
	
	public Details(String couleur,String taille,int nombre,String marque,int idCommande) throws DetailsException {
		if(couleur.isEmpty() || taille.isEmpty() || nombre <=0 || marque.isEmpty()) {
			throw new DetailsException("Erreur !!!, erreur dans les parametres de Details(...) ");
		}
		else {
			setIdCommande(idCommande);
			setCouleur(couleur);
			setTaille(taille);
			setMarque(marque);
			setNombre(nombre);
		}

	}
	public void setCouleur(String couleur) throws DetailsException {
		if(couleur.isBlank() || couleur.length()<=0 || couleur.isEmpty() || couleur == null) {
			throw new DetailsException("l action ajouter couleur n est pas réussi ,le couleur n est pas valide");
		}else {
			this.couleur = couleur;
		}
	}
	public void setTaille(String taille) throws DetailsException {
		if(taille.isBlank() || taille.length()<=0 || taille.isEmpty() || taille == null) {
			throw new DetailsException("Erreur sur le taille ajouté");
		}else {
			this.taille = taille;
		}
	}
	public void setNombre(int nb) throws DetailsException {
		if(nb <= 0){
			throw new DetailsException("Erreur sur le nombre ajouté");
		}else {
			this.nombre = nb;
		}
	}
	public void setMarque(String marque) throws DetailsException {
		if(marque.isBlank() || marque.length()<=0 || marque.isEmpty() || marque == null) {
			throw new DetailsException("Erreur sur le marque ajouté");
		}else {
			this.marque = marque;
		}
	}
	public void setIdCommande(int id) throws DetailsException {
		this.idCommande = id;
	}
	public void setIdDetails(int id) throws DetailsException {
		if(id>0) {
			this.idDetails=id;
		}else {
			throw new DetailsException("ERREUR !!! insert id details fail");
		}
		
	}
	public void setPrixUnitaire(int prix) {
		if(prix>0) {
			this.prixUnitaire=prix;
		}
	}
	public int getPrixUnitaire(){
		return this.prixUnitaire;
	}
	
	public int getIdDetails() {
		return this.idDetails;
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
	public String getMarque() {
		return this.marque;
	}
	public int getIdCommande() {
		return this.idCommande;
	}
}