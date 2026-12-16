package dao;

import model.Commande;
import model.CommandeException;
import model.Details;
import model.DetailsException;
import model.Livraison;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;

public class CommandeDAO {
    private Connection conn;
    private DetailsDAO detDao = new DetailsDAO();
    private LivraisonDAO livDao = new LivraisonDAO();
    private Commande map(ResultSet rs) throws SQLException, CommandeException{
    	try {
    		Commande c = new Commande(rs.getString("lieu"),rs.getString("date"),rs.getInt("total_avec_frais"),rs.getInt("id_user"));
    		c.setIdCommande(rs.getInt("id_commande"));
    		c.setStatut(rs.getString("statut"));
    		return c;
    		
    	}catch (SQLException e) {
    		e.printStackTrace();
    		return null;
    	}
    }
    public CommandeDAO() { try {
		this.conn = Connector.getConnection();
	} catch (ClassNotFoundException | SQLException e) {
		e.printStackTrace();
	} 
}

    public int ajouter(Commande c) throws SQLException {
        String sql = "INSERT INTO commande (lieu, `date`, statut, total_avec_frais, id_user) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getLieu());
            ps.setTimestamp(2, Timestamp.valueOf(c.getDate() != null ? c.getDate() : LocalDateTime.now().toString()));
            ps.setString(3, c.getStatut() != null ? c.getStatut() : "attente");
            ps.setInt(4, c.getTotalAvecFrais());
            ps.setInt(5, c.getIdUser());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : -1;
            }
        }
    }

    public Commande trouverParId(int id) throws SQLException, CommandeException {
    	List<Commande> unCommande=new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM commande WHERE id_commande = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                	String lieu = rs.getString("lieu");
                	String date = rs.getString("date");
                	int total_avec_frais = rs.getInt("total_avec_frais");
                	int idUser = rs.getInt("id_user");
                	Commande c = new Commande(lieu,date,total_avec_frais,idUser);
                	c.setIdCommande(rs.getInt("id_commande"));
                	unCommande.add(c);
                }
            }
        }
        if(unCommande.size() > 1 ) {
        	return null;
        	
        }
        return unCommande.getFirst();
    }
    
    public Commande trouverDernierAjouter() throws SQLException, CommandeException {
    	
        try (PreparedStatement ps = conn.prepareStatement("select * from commande order by id_commande DESC limit 1")) {
            try (ResultSet rs = ps.executeQuery()) {
            	if(rs.next()) {
            		return map(rs);
            	}
            	return null;
            }
            
        }
        
    }

    public List<Commande> trouverParUser(int idUser) throws SQLException, CommandeException {
        List<Commande> liste = new ArrayList<>();
        String sql = "SELECT * FROM commande WHERE id_user = ? ORDER BY `date` DESC";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUser);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) liste.add(map(rs));
            }
        }
        return liste;
    }

    public List<Commande> trouverParStatut(String statut) throws SQLException, CommandeException {
        List<Commande> liste = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM commande WHERE statut = ?")) {
            ps.setString(1, statut);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) liste.add(map(rs));
            }
        }
        return liste;
    }

    public List<Commande> trouverTous() throws SQLException, CommandeException {
        List<Commande> liste = new ArrayList<>();
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM commande ORDER BY `date` DESC")) {
            while (rs.next()) liste.add(map(rs));
        }
        return liste;
    }

    public boolean modifier(Commande c) throws SQLException {
        String sql = "UPDATE commande SET lieu = ?, `date` = ?, statut = ?, total_avec_frais = ?, id_user = ? WHERE id_commande = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getLieu());
            ps.setTimestamp(2, Timestamp.valueOf(c.getDate()));
            ps.setString(3, c.getStatut());
            ps.setInt(4, c.getTotalAvecFrais());
            ps.setInt(5, c.getIdUser());
            ps.setInt(6, c.getIdCommande());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean changerStatut(int idCommande, String statut) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("UPDATE commande SET statut = ? WHERE id_commande = ?")) {
            ps.setString(1, statut);
            ps.setInt(2, idCommande);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean supprimer(int idCommande) throws SQLException {
    	boolean isOk;
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM commande WHERE id_commande = ?")) {
        	List<Details> details = detDao.trouverParCommande(idCommande);
        	List<Livraison> livs = livDao.trouverParCommande(idCommande);
			if(details != null && details.size()>0) {
				for(Details d:details) {
					detDao.supprimer(d.getIdDetails());
				}
			}
			if(livs != null && livs.size()>0) {
				for(Livraison l:livs) {
					livDao.supprimer(l.getIdLivraison());
				}
			}
            ps.setInt(1, idCommande);
            ps.executeUpdate();
            isOk = true;
        } catch (DetailsException e) {
			e.printStackTrace();
			isOk = false;
		}
        return isOk;
    }
    public int trouverNombreCommandeDuClient(int idClient) throws SQLException {
    	int nombre = 0;
    	String sql = "select count(*) as nombre_commandes from commande where id_user = ? order by id_user;";
    	PreparedStatement ps = conn.prepareStatement(sql);
    	ps.setInt(1, idClient);
    	ResultSet rs = ps.executeQuery();
    	while(rs.next()) {
    		nombre = rs.getInt("nombre_commandes");
    		break;
    	}
    	return nombre;
    }
}
