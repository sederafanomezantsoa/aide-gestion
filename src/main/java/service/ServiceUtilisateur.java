package service;


import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import dao.Connector;
import model.User;
import model.UserException;

public class ServiceUtilisateur{
	public List<User> listAllUser() throws SQLException, ClassNotFoundException {
		List<User> users = new ArrayList<>();
		try (Connection con = Connector.getConnection()){
			String sql="SELECT * FROM user";
			PreparedStatement ps = con.prepareStatement(sql);
			ResultSet rs = ps.executeQuery();
			while(rs.next()) {
				String nom = rs.getString("nom");
				String contact = rs.getString("conatct").trim();
				users.add(new User(nom,contact));
			}
			
		}catch (SQLException e) {
			e.printStackTrace();
		}
		return users;
	}
	
	
	public int addUser(User user) throws SQLException, ClassNotFoundException , ServiceUtilisateurException{
		try (Connection con = Connector.getConnection()){
			List<User>allUsers = new ArrayList<>();
			try{
				 allUsers = listAllUser();
			}catch (SQLException e) {
				e.printStackTrace();
			}
			for(User u : allUsers) {
				if(u.getEmail().equals(user.getEmail())) {
					throw new ServiceUtilisateurException("Erreur lors de l ajouter utilisateur!!!! ,utilisateur exciste déja");
				}
			}
			String sql="INSERT INTO user(nom,contact) VALUES(?,?)";
			PreparedStatement ps = con.prepareStatement(sql);
			ps.setString(1,user.getNom());
			ps.setString(2,user.getContact());
			
			ps.executeUpdate();
			
			return 1;
			
		}catch (SQLException e) {
			e.printStackTrace();
			return 0;
		}
	}
	public void deleteUser(int idUser) throws SQLException,ClassNotFoundException {
		try(Connection con = Connector.getConnection()){
			String sql = "DELETE FROM user WHERE id_user=?";
			
			PreparedStatement ps = con.prepareStatement(sql);
			ps.setInt(1,idUser);
			ps.executeUpdate();
		}catch(SQLException e) {
			e.printStackTrace();
		}
	}
	public List<User> findUser(String likeNomPrenomEmail)throws SQLException,ClassNotFoundException, UserException{
		List<User>userTrouve=new ArrayList<>();
		likeNomPrenomEmail = "%" + likeNomPrenomEmail +"%";
		try(Connection con = Connector.getConnection()){
			String sql = "SELECT * FROM user WHERE nom LIKE ?"
					+"or lieu LIKE ?"
					+"or email LIKE ?";
			PreparedStatement ps = con.prepareStatement(sql);
			ps.setString(1,likeNomPrenomEmail);
			ps.setString(2,likeNomPrenomEmail);
			ps.setString(3,likeNomPrenomEmail);
			
			ResultSet rs = ps.executeQuery();
			while(rs.next()) {
				User u = new User(rs.getString("nom"),rs.getString("contact"));
				u.setId(rs.getInt("id_user"));
				userTrouve.add(u);
			}
			
		}catch(SQLException e) {
			e.printStackTrace();
		}
		
		return userTrouve;
	}
}