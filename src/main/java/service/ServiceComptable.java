package service;

import model.*;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import dao.*;
public class ServiceComptable{
	ServiceStock sStock = new ServiceStock();
	
	ServiceLivraison sLiv = new ServiceLivraison();
	CommandeDAO comDao = new CommandeDAO();
	DetailsDAO detDao = new DetailsDAO();
	public void ajouterCommande(Commande commande,List<Details> details) throws ServiceComptableException, CommandeException, DetailsException, ServiceStockException, StockException {
		try {
			comDao.ajouter(commande);
			boolean detailsAjouter = false;
			Commande dernierCommande = comDao.trouverDernierAjouter();
			for(Details d : details) {
				d.setIdCommande(dernierCommande.getIdCommande());
				List<Stock> stock = sStock.getStock(d.getCouleur(), d.getTaille(), 0);
				if(stock.size()==0) {
					throw new StockException("stock n est plus disponnible pour "+d.getCouleur() + " de taille "+d.getTaille());
				}
				for(Stock s:stock) {
					if(s.getNombre()>0) {
						s.setNombre((s.getNombre()-1));
						sStock.updateStock(s);
						detDao.ajouter(d);
						detailsAjouter = true;
					}else {
						throw new StockException("erreur !! stock epuisée");
					}
				}
				if(!detailsAjouter) {
					comDao.supprimer(d.getIdCommande());
				}else{
					System.out.println("Ajouter reussi");
				}
			}

		} catch (SQLException e) {
			e.printStackTrace();
			throw new ServiceComptableException("erreur lors de l ajouter commande");
			
		}
	 }
}