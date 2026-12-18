package service;

import model.*;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import dao.*;
public class ServiceComptable{
	ServiceStock sStock = new ServiceStock();
	
	
	ServiceLivraison sLiv = new ServiceLivraison();
	LivraisonDAO livDao = new LivraisonDAO();
	CommandeDAO comDao = new CommandeDAO();
	DetailsDAO detDao = new DetailsDAO();
	ServiceUtilisateur userService = new ServiceUtilisateur();
	public void ajouterCommande(Commande commande,List<Details> details) throws ServiceComptableException, CommandeException, DetailsException, ServiceStockException, StockException {
		try {
			comDao.ajouter(commande);
			boolean detailsAjouter = false;
			Commande dernierCommande = comDao.trouverDernierAjouter();
			Livraison L = new Livraison(3000,dernierCommande.getIdCommande()); //3000 par default
			livDao.ajouter(L);
			for(Details d : details) {
				d.setIdCommande(dernierCommande.getIdCommande());
				List<Stock> stock = sStock.getStock(d.getCouleur(), d.getTaille(), 0);
				if(stock.size()==0) {
					throw new StockException("stock n est plus disponnible pour "+d.getCouleur() + " de taille "+d.getTaille());
				}
				for(Stock s:stock) {
					if(s.getNombre()>0) {
						try {
						    s.setNombre(s.getNombre() - d.getNombre());
						} catch (StockException ignored) {
						}
						sStock.updateStock(s);
						detDao.ajouter(d);
						detailsAjouter = true;
					}else {
						throw new StockException("erreur !! stock epuisée");
					}
				}
				if(!detailsAjouter) {
					comDao.supprimer(d.getIdCommande());
					try {
						livDao.supprimer(livDao.trouverDernierAjouter().getIdLivraison());
					} catch (LivraisonException e) {
						e.printStackTrace();
					}
					
				}else{
					System.out.println("Ajouter reussi");
				}
			}

		} catch (SQLException e) {
			e.printStackTrace();
			throw new ServiceComptableException("erreur lors de l ajouter commande");
		}
	 }
	
	public void modifierCommande(Commande com,List<Details> details) throws ServiceComptableException, SQLException{
		comDao.modifier(com);
		for(Details d:details) {
			detDao.modifier(d);
		}
	}
	public void modifierCommande(Commande com) throws ServiceComptableException, SQLException{
		comDao.modifier(com);
	}
	public void supprimerCommande(Commande com,List<Details> details) throws ServiceComptableException,SQLException{
		comDao.supprimer(com.getIdCommande());
		for(Details d:details) {
			detDao.supprimer(d.getIdDetails());
		}
	}
	public int trouverNombreCommandeDuClient(int idClient) throws ServiceComptableException, SQLException{
		return comDao.trouverNombreCommandeDuClient(idClient);
	}
	public Map<Integer,Map<String ,String>> trouverTous() throws SQLException, CommandeException, UserException{
		Map<Integer,Map<String,String>> tousCommandes = new HashMap<>();
		List<Commande> commandes = comDao.trouverTous();
		for(Commande c:commandes) {
			Map<String,String> contenueCommande = new HashMap<>();
			String idCommande = Integer.toString(c.getIdCommande());
			User u = userService.trouverParId(c.getIdUser());
			String lieu = c.getLieu();
			String date = c.getDate();
			String statut = c.getStatut();
			String totalAvecFrais = Integer.toString(c.getTotalAvecFrais());
			contenueCommande.put("idCommande",idCommande);
			contenueCommande.put("nom", u.getNom());
			contenueCommande.put("email", u.getEmail());
			contenueCommande.put("contact", u.getContact());
			contenueCommande.put("lieu", lieu);
			contenueCommande.put("date", date);
			contenueCommande.put("statut", statut);
			contenueCommande.put("idUser",Integer.toString(u.getIdUser()) );
			contenueCommande.put("totalAvecFrais", totalAvecFrais);
			tousCommandes.put(c.getIdCommande(),contenueCommande);
		}
		return tousCommandes;
		
	}
	public Commande trouverCommandeParId(int idCommande) throws ServiceComptableException, SQLException, CommandeException{
		if(idCommande>0) {
			return comDao.trouverParId(idCommande);
		}
		else {
			return null;
		}
	}
	public List<Details> trouverDetaisDuCommande(int idCommande) throws DetailsException{
		List<Details> details = new ArrayList<>();
		if(idCommande <=0) {
			throw new DetailsException("Erreur, id commande dans trouverDetaisDuCommande n est pas validé");
		}
		try {
			details = detDao.trouverParCommande(idCommande);
		} catch (SQLException | DetailsException e) {
			e.printStackTrace();
		}
		
		return details;
	}
	public Details trouverDetail(int idDetail) throws SQLException, DetailsException {
		Details detail = detDao.trouverParId(idDetail);
		return detail;
	}
	public void modifierDetail(Details detail){
		try {
			detDao.modifier(detail);
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}
	
}