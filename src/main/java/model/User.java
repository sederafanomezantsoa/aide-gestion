package model;

public class User{
	private int id;
	private String nom;
	private String email;
	private String role="client";
	private String pass="00000";
	private String contact;
	private String status;
	
	
	
	public void setId(int id) throws UserException {
		if(id>0) {
			this.id=id;
		}else {
			throw new UserException("Erreur !!!!!, id non validé");
		}
	}
	public int getIdUser() {
		return this.id;
	}
	public void setNom(String nom) throws UserException {
		if(nom.isBlank() || nom.length()<=0 || nom.isEmpty() || nom == null) {
			throw new UserException("l action ajouter nom n est pas réussi ,le nom n est pas valide");
		}else {
			this.nom = nom;
		}
	}
	
	public void setEmail(String email) throws UserException {
		if(email.isBlank() || email.length()<=0 || email.isEmpty()  || !email.contains("@") || email ==null) {
			throw new UserException("l action ajouter email n est pas réussi ,l email n est pas valide");
		}else {
			this.email = email;
		}
	}
	
	public void setRole(String role) throws UserException {
		if(!role.equals("client") && !role.equals("admin")&& !role.equals("assistant")) {
			throw new UserException("l action ajouter role n est pas réussi ,le role n est pas valide");
		}else {
			this.role = role;
		}
	}
	
	public void setPass(String pass) throws UserException {
		if(pass.isBlank() || pass.length()<=3 || pass.isEmpty() || pass==null) {
			throw new UserException("l action ajouter pass n est pas réussi ,le mot de pass n est pas valide");
		}else {
			this.pass = pass;
		}
	}
	
	public void setContact(String nom) throws UserException {
		if(nom.isBlank() || nom.trim().length()<10 || nom.isEmpty()) {
			throw new UserException("l action ajouter contact n est pas réussi ,le contact n est pas valide");
		}else {
			this.nom = nom;
		}
	}
	public void setStatus(String status) throws UserException{
		if((status.equals("active")) || (status.equals("inactive"))) {
			this.status = status;
		}else {
			throw new UserException("tena tsy tafiditra ny user-status");
		}
	}
	
	public String getEmail() {
		return this.email;
	}
	public String getNom() {
		return this.nom;
	}
	public String getPass() {
		return this.pass;
	}
	public String getContact(){
		return this.contact;
	}
	public String getRole() {
		return this.role;
	}
	public String getStatus() {
		return this.status;
	}
	
	public User(String nom,String contact) {
		try{
			this.setContact(contact);
			this.setNom(nom);
		}catch (UserException e) {
			e.printStackTrace();
		}
	}
}














