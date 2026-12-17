package service;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import dao.MarqueDAO;
import dao.StockDAO;
import model.Marque;
import model.Stock;

public class ServiceStock{
	private List<Stock> stock = new  ArrayList<>();
	private StockDAO stockDao = new StockDAO();
	private MarqueDAO marqueDao = new MarqueDAO();
	public ServiceStock(){}
	public List<Stock> getStock(String couleur,String taille,int nombre) throws ServiceStockException, SQLException{
		if(couleur==null || couleur.isEmpty() || taille.isEmpty()){
			throw new ServiceStockException("erreur taille ou couleur vide");
		}
		else {
				stock = stockDao.trouverTous(taille, couleur, nombre);
		}
		return stock;
	}
	public Stock getStockById(int idStock) throws ServiceStockException, SQLException {
		if(idStock<0) {
			throw new ServiceStockException("id stock dans get Stock by id du service stock est incompatible");
		}
		Stock stock = stockDao.trouverParId(idStock);
		return stock;
	}
	public void ajouterStock(Stock s) {
		try {
			stockDao.ajouter(s);
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}
	public void updateStock(Stock s) {
		try {
			stockDao.modifier(s);
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}
	public void deleteStock(int idStock) {
		try {
			stockDao.supprimer(idStock);
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}
	
	public List<String> getCouleurDispo() throws ServiceStockException, SQLException{
		List<String>couleurDispo = new ArrayList<>(); 
		List<Stock> stockDispo = getStock("all","all",1);
			for(Stock stock:stockDispo) {
				if(!couleurDispo.contains(stock.getCouleur())) {
					couleurDispo.add(stock.getCouleur());
				}
		}
		return couleurDispo;
	}
	public List<Marque> getMarquesDispo(){
		List<Marque>marqueDispo = new ArrayList<>();
		try {
			marqueDispo = marqueDao.trouverTous();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return marqueDispo;
	}
	public List<String> getTailleDispoPourCouleur(String couleur) throws SQLException{
		List<String>tailleDispoPourCeCouleur = new ArrayList<>();
		List<Stock> stockDispo = stockDao.trouverTous("all",couleur,1);
		
		for(Stock stock:stockDispo) {
			if(!tailleDispoPourCeCouleur.contains(stock.getTaille())) {
				tailleDispoPourCeCouleur.add(stock.getTaille());
			}
		}

		return tailleDispoPourCeCouleur;
	}
		
}