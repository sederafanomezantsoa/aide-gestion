package dao;

import model.Commande;
import model.CommandeException;
import model.Details;
import model.DetailsException;
import model.User;
import model.UserException;
import java.sql.*;
import java.util.*;

public class UserDAO {
    private  Connection conn;
    private CommandeDAO commandeDao = new CommandeDAO();
    private DetailsDAO detDao = new DetailsDAO();
    public UserDAO(){ try {
		this.conn = Connector.getConnection();
		} catch (ClassNotFoundException | SQLException e) {
			e.printStackTrace();
		}
    }

    private User map(ResultSet rs) throws SQLException, UserException {
    	User u = new User(rs.getString("nom"), rs.getString("contact"));
    	u.setEmail(rs.getString("email"));
    	u.setId(rs.getInt("id_user"));
    	u.setPass(rs.getString("mdp"));
    	u.setRole(rs.getString("role"));
    	u.setStatus(rs.getString("status"));
        return u;
    }

    /** Le mot de passe doit déjà être hashé (ex. BCrypt) avant d'arriver ici. */
    public int ajouter(User u) throws SQLException {
        String sql = "INSERT INTO `user` (nom, email, mdp, role, contact) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
        	if(u.getContact() != null && u.getNom() != null && u.getEmail() != null && u.getRole() != null) {
                ps.setString(1, u.getNom());
                ps.setString(2, u.getEmail());
                ps.setString(3, u.getPass());
                ps.setString(4, u.getRole() != null ? u.getRole() : "client");
                ps.setString(5, u.getContact());
                ps.executeUpdate();
                return 1;
        	}else {
        		return 0;
        	}

        }
    }

    public User trouverParId(int id) throws SQLException, UserException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM `user` WHERE id_user = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return map(rs);
                }
                return null;
            }
        }
    }

    public Optional<User> trouverParEmail(String email) throws SQLException, UserException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM `user` WHERE email = ?")) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    public List<User> trouverTous(String  parRole) throws SQLException, UserException {
        List<User> liste = new ArrayList<>();
        boolean tous = "all".equals(parRole);
        String sql = tous ? "SELECT * FROM `user`" : "SELECT * FROM `user` WHERE role = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            if (!tous) ps.setString(1, parRole);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) liste.add(map(rs));
            }
        }
        return liste;
    }

    public boolean modifier(User u) throws SQLException {
        String sql = "UPDATE `user` SET nom = ?, email = ?, mdp = ?, role = ?, contact = ?, status = ? WHERE id_user = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, u.getNom());
            ps.setString(2, u.getEmail());
            ps.setString(3, u.getPass());
            ps.setString(4, u.getRole());
            ps.setString(5, u.getContact());
            ps.setString(6, u.getStatus());
            ps.setInt(7, u.getIdUser());
            ps.executeUpdate();
            return true;
        }
    }
	public List<User> findUser(String likeNomPrenomEmail)throws SQLException,ClassNotFoundException, UserException{
		List<User>userTrouve=new ArrayList<>();
		if(likeNomPrenomEmail != null && !likeNomPrenomEmail.isBlank()) {
			likeNomPrenomEmail = "%" + likeNomPrenomEmail +"%";
			String sql = "SELECT * FROM user WHERE nom LIKE ?"
					+"or email LIKE ?";
			PreparedStatement ps = conn.prepareStatement(sql);
			ps.setString(1,likeNomPrenomEmail);
			ps.setString(2,likeNomPrenomEmail);
			
			ResultSet rs = ps.executeQuery();
			while(rs.next()) {
				User u = map(rs);
				userTrouve.add(u);
			}
		}
		return userTrouve;
	}

    public void supprimer(int idUser) throws SQLException {
    	if(idUser>0) {
			try {
				List<Commande> commande = commandeDao.trouverParUser(idUser);
				if(commande != null && commande.size()>0) {
					for(Commande c : commande) {
						List<Details> details = detDao.trouverParCommande(c.getIdCommande());
						if(details != null && details.size()>0) {
							for(Details d:details) {
								detDao.supprimer(d.getIdDetails());
							}
						}
						commandeDao.supprimer(c.getIdCommande());
					}
				}
		        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM `user` WHERE id_user = ?")) {
		            ps.setInt(1, idUser);
		            ps.executeUpdate();
		        }
			} catch (SQLException | CommandeException | DetailsException e) {
				e.printStackTrace();
			}
		}
    }
	public Map<User,Integer> trouverTousAvecNombreCommande() throws SQLException, UserException{
		Map<User,Integer> commandeParClient = new HashMap<>();
		List<User> users = trouverTous("client");
		for(User u:users) {
			int nbCommande = commandeDao.trouverNombreCommandeDuClient(u.getIdUser());
			commandeParClient.put(u, nbCommande);
		}
		return commandeParClient;
	}
}
