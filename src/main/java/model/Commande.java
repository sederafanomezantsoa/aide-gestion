package model;

public class Commande{
	private int idCommande;
	private String lieu;
	private String date;
	private String statut="attente";
	private int total_avec_frais;
	private int  idUser;
	
	public void setLieu(String lieu) throws CommandeException {
		if(lieu.isBlank() || lieu.length()<=0 || lieu.isEmpty() || lieu == null) {
			throw new CommandeException("l action ajouter lieu n est pas réussi ,le lieu n est pas valide");
		}else {
			this.lieu = lieu;
		}
	}
	public void setDate(String date) throws CommandeException {
		if(date.isBlank() || date.length()<=0 || date.isEmpty() || date == null) {
			throw new CommandeException("l action ajouter date n est pas réussi ,le date n est pas valide");
		}else {
			this.date = date;
		}
	}
	public void setStatut(String statut) throws CommandeException {
		if(!statut.equals("attente") && !statut.equals("Ok") && !statut.equals("annulé")) {
			throw new CommandeException("l action ajouter statut n est pas réussi ,le statut n est pas valide");
		}else {
			this.statut = statut;
		}
	}
	
	public void setTotal(int total) throws CommandeException {
		if(total<=0) {
			throw new CommandeException("l action ajouter total n est pas réussi ,le total n est pas valide");
		}else {
			this.total_avec_frais = total;
		}
	}
	public void setIdCommande(int id) {
		if(id>0) {
			this.idCommande = id;
		}
	}
	
	public void setIdUser(int idUser) throws CommandeException {
		if(idUser < 0 ){
			throw new CommandeException("l action ajouter user n est pas réussi ,le user n est pas valide");
		}else {
			this.idUser = idUser;
		}
	}
	
	public int getIdCommande() {
		return this.idCommande;
	}
	public String getLieu() {
		return this.lieu;
	}
	public String getDate() {
		return this.date;
	}
	public String getStatut() {
		return this.statut;
	}
	public int getTotalAvecFrais() {
		return this.total_avec_frais;
	}
	public int getIdUser() {
		return this.idUser;
	}
	
	public Commande(String lieu,String date,int total_avec_frais,int idUser) {
		try {
			setLieu(lieu);
			setDate(date);
			setTotal(total_avec_frais);
			setIdUser(idUser);
		}catch(CommandeException e) {
			e.printStackTrace();
		}
	}
}


