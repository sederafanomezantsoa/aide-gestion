package model;

public class User{
	private int id;
	private String nom;
	private String email;
	private String role="client";
	private String pass;
	private String contact;
	
	
	public User(int id,String nom,String email,String role,String pass,String contact) throws UserException {
		setId(id);
		setNom(nom);
		setEmail(email);
		setRole(role);
		setPass(pass);
		setContact(contact);
	}
	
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
	
	public void setContact(String num) throws UserException {
		if(num.isBlank() || num.trim().length()<10 || num.isEmpty()) {
			throw new UserException("l action ajouter contact n est pas réussi ,le contact n est pas valide");
		}else {
			this.nom = nom;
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
	public String getContact() {
		return this.contact;
	}
	public String getRole() {
		return this.role;
	}
	
	public User(String nom,String contact) {
		try{
			setContact(contact);
			setNom(nom);
		}catch (UserException e) {
			e.printStackTrace();
		}
	}
}





























