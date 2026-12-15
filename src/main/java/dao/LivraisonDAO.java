package dao;

import model.Livraison;
import model.LivraisonException;

import java.sql.*;
import java.util.*;

public class LivraisonDAO {
    private Connection conn;

    public LivraisonDAO() { try {
		this.conn = Connector.getConnection();
	} catch (ClassNotFoundException e) {
		e.printStackTrace();
	} catch (SQLException e) {
		e.printStackTrace();
	} }

    private Livraison map(ResultSet rs) throws SQLException {
    	
        return new Livraison(rs.getInt("frais"), rs.getInt("id_commande"));
    }

    public int ajouter(Livraison l) throws SQLException {
        String sql = "INSERT INTO livraison (frais, id_commande) VALUES (?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, l.getFrais());
            ps.setInt(2, l.getIdCommande());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : -1;
            }
        }
    }

    public Optional<Livraison> trouverParId(int id) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM livraison WHERE id_livraison = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    public List<Livraison> trouverParCommande(int idCommande) throws SQLException {
    	List<Livraison> livs = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM livraison WHERE id_commande = ?")) {
            ps.setInt(1, idCommande);
            try (ResultSet rs = ps.executeQuery()) {
            	while(rs.next()) {
            		Livraison l =map(rs);
            		l.setIdLivraison(rs.getInt("id_livraison"));
            		livs.add(l);
            	}
            	return livs;
            }
        }
    }

    public List<Livraison> trouverTous() throws SQLException {
        List<Livraison> liste = new ArrayList<>();
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM livraison")) {
            while (rs.next()) liste.add(map(rs));
        }
        return liste;
    }

    public boolean modifier(Livraison l) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE livraison SET frais = ?, id_commande = ? WHERE id_livraison = ?")) {
            ps.setInt(1, l.getFrais());
            ps.setInt(2, l.getIdCommande());
            ps.setInt(3, l.getIdLivraison());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean supprimer(int id) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM livraison WHERE id_livraison = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }
    public Livraison trouverDernierAjouter() throws SQLException, LivraisonException {
    	
        try (PreparedStatement ps = conn.prepareStatement("select * from livraison order by id_commande DESC limit 1")) {
            try (ResultSet rs = ps.executeQuery()) {
            	if(rs.next()) {
            		return map(rs);
            	}
            	return null;
            }
            
        }
        
    }
}
