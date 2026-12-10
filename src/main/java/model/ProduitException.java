package model;
public class ProduitException extends Exception{
	public ProduitException(String msg) {
		super("ERREUR DANS LE PRODUIT !!!!! " + msg);
	}
}