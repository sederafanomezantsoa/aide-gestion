package service;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import dao.Connector;
import model.Commande;
import model.Details;
import model.Livraison;

public class ServiceLivraison {
	public void ajouterLivraison(Livraison livraison) throws ClassNotFoundException {
		int frais = livraison.getFrais();
		int commande = livraison.getIdCommande();
		List<Details>details = new ArrayList<>();
		
		try(Connection con = Connector.getConnection()){
			
		}catch (ClassNotFoundException | SQLException e){
			e.printStackTrace();
		}
	}
}