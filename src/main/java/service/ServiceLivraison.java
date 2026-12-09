package service;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import dao.LivraisonDAO;
import model.Livraison;


public class ServiceLivraison {
	LivraisonDAO livDao = new LivraisonDAO();
	public void ajouterLivraison(Livraison liv) throws ClassNotFoundException,ServiceLivraisonException ,SQLException{
		if(liv.getFrais()<3000 || liv.getIdCommande()<=0) {
			throw new ServiceLivraisonException("erreur !!  frais trop bas ou id du livraison non compatible");
		}
		livDao.ajouter(liv);
	}
	public List<Livraison> trouverTousLivraison() throws SQLException{
		List<Livraison> livs = new ArrayList<>();
		livs = livDao.trouverTous();
		return livs;
	}
	public void updateLivraison(Livraison L) throws ServiceLivraisonException {
		try {
			livDao.modifier(L);
		} catch (SQLException e) {
			e.printStackTrace();
			throw new ServiceLivraisonException("modification de livraison failed");
		}
	}
	public void deleteLivraison(int idLivraison) throws ServiceLivraisonException {
		try {
			livDao.supprimer(idLivraison);
		}catch (SQLException e){
			e.printStackTrace();
			throw new ServiceLivraisonException("suppression de livraison failed");
		}
	}
}