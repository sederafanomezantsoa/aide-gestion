package service;
import dao.*;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import model.User;
import model.UserException;

public class ServiceUtilisateur{
	UserDAO userDao = new UserDAO();
	public List<User> listAllUser(String role) throws SQLException, ClassNotFoundException {
		List<User> users = new ArrayList<>();
		try {
			users = userDao.trouverTous(role);
		}catch (SQLException e) {
			e.printStackTrace();
		} catch (UserException e) {
			e.printStackTrace();
		}
		System.out.println(users.size());
		return users;
	}
	
	public User trouverParId(int id) throws SQLException, UserException {
		User u = userDao.trouverParId(id);
		return u;
	}
	public int addUser(User user) throws SQLException, ClassNotFoundException , ServiceUtilisateurException{
			List<User>allUsers = new ArrayList<>();
			try{
				 allUsers = listAllUser("all");
			}catch (SQLException e) {
				e.printStackTrace();
			}
			for(User u : allUsers) {
				if(u.getEmail().equals(user.getEmail())) {
					throw new ServiceUtilisateurException("Erreur lors de l ajouter utilisateur!!!! ,utilisateur exciste déja");
				}
			}
			userDao.ajouter(user);
			return 1;
	}
	public void deleteUser(int idUser) throws ClassNotFoundException,ServiceUtilisateurException {
		if(idUser>0) {
			try {
				userDao.supprimer(idUser);
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
		else {
			throw new ServiceUtilisateurException("id incompadible dans supprimer de dao");
		}
	}
	
	public List<User> findUser(String likeNomPrenomEmail)throws SQLException,ClassNotFoundException, UserException{
		List<User>userTrouve=new ArrayList<>();
		userTrouve = userDao.findUser(likeNomPrenomEmail);
		return userTrouve;
	}
	public boolean updateUser(User u) throws ServiceUtilisateurException{
		boolean Ok;
		try {
			userDao.modifier(u);
			Ok = true;
		} catch (SQLException e) {
			e.printStackTrace();
			Ok = false;
			throw new ServiceUtilisateurException("erreur ao @ lay update user");
		}
		return Ok;
	}
	public Map<User,Integer> trouverTousAvecNombreCommande() throws SQLException, UserException{
		return userDao.trouverTousAvecNombreCommande();
	}
}