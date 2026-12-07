package service;

import model.*;

import java.sql.SQLException;

import dao.*;
public class ServiceComptable{
	ServiceStock sStock = new ServiceStock();
	ServiceLivraison sLiv = new ServiceLivraison();
	CommandeDAO comDao = new CommandeDAO();
	private void ajouterCommande(Commande commande) throws ServiceComptableException {
		try {
			comDao.ajouter(commande);
			sStock.updateStock(null);
		} catch (SQLException e) {
			e.printStackTrace();
			throw new ServiceComptableException("erreur lors de l ajouter commande");
			
		}
	 }
}