package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import model.CommandeException;
import model.Livraison;
import model.Produit;
import model.ProduitException;

public class GeneralConsultorDAO{
	private Connection conn;
	public GeneralConsultorDAO() { setConnection();	}
	
	private void setConnection() {
		try{ 
			this.conn = Connector.getConnection();
		}catch (SQLException | ClassNotFoundException e) {
			e.printStackTrace();
		}
	}
	
	public List<Livraison> getLivraisonParStatut(String statut) throws SQLException, CommandeException {
		List<Livraison> livraison = new ArrayList<>();
		String sql = "CALL listerLivraisonParStatut(?)";
		PreparedStatement ps = conn.prepareStatement(sql);
		ps.setString(0, statut);
		ResultSet rs = ps.executeQuery();
		while (rs.next()) {
			int idLivraison = rs.getInt("id_livraison");
			int frais = rs.getInt("frais");
			int idCommande = rs.getInt("id_commande");
			Livraison L = new Livraison(frais,idCommande);
			L.setIdLivraison(idLivraison);
			L.setCommande();
			livraison.add(L);
		}
		return livraison;
	}
	public List<Produit> getProduitWithMostCommand() throws SQLException, ProduitException{
		List<Produit> produits = new ArrayList<>();
		String sql = "CALL listerProduitsLesPlusCommandes";
		PreparedStatement ps = conn.prepareStatement(sql);
		ResultSet rs = ps.executeQuery();
		while(rs.next()) {
			String couleur = rs.getString("couleur");
			String taille = rs.getString("taille");
			String marque = rs.getString("marque");
			produits.add(new Produit(couleur,marque,taille));
		}
		return produits;
	}
}