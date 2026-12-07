package service;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import dao.StockDAO;
import model.Stock;

public class ServiceStock{
	private List<Stock> stock = new  ArrayList<>();
	private StockDAO sdao = new StockDAO();
	public ServiceStock(){}
	public List<Stock> getStock(String couleur,String taille,int nombre) throws ServiceStockException, SQLException{
		if(couleur==null || couleur.isEmpty() || taille.isEmpty()){
			throw new ServiceStockException("erreur taille ou couleur vide");
		}
		else {
				stock = sdao.trouverTous(taille, couleur, nombre);
		}
		return stock;
	}
	
	public void ajouterStock(Stock s) {
		try {
			sdao.ajouter(s);
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}
	public void updateStock(Stock s) {
		try {
			sdao.modifier(s);
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}
	public void deleteStock(int idStock) {
		try {
			sdao.supprimer(idStock);
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}
		
}