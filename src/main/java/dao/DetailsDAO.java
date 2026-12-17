package dao;

import model.Details;
import model.DetailsException;

import java.sql.*;
import java.util.*;

public class DetailsDAO {
    private Connection conn;
    private Details map(ResultSet rs) throws SQLException, DetailsException {
    	Details d=new Details("x","x",1,"x",1);
        try {
			d = new Details(rs.getString("couleur"), rs.getString("taille"), rs.getInt("nombre"),rs.getString("marque"),rs.getInt("id_commande"));
			d.setIdDetails(rs.getInt("id_detail"));
		} catch (DetailsException | SQLException e) {
			e.printStackTrace();
		}
        return d;
    }
    
    public DetailsDAO() { 
    	try {
    		this.conn = Connector.getConnection();
    	} catch (ClassNotFoundException | SQLException e) {
    		e.printStackTrace();
		}
    }
    

    public int ajouter(Details d) throws SQLException {
        String sql = "INSERT INTO details_commande (couleur, taille, nombre, marque, id_commande, id_stock, prix_unitaire) "
                   + "VALUES (?, ?, ?, ?, ?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, d.getCouleur());
            ps.setString(2, d.getTaille());
            ps.setInt(3, d.getNombre());
            ps.setString(4, d.getMarque());
            ps.setInt(5, d.getIdCommande());
            ps.setInt(6,1);
            ps.setInt(7,2000);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : -1;
            }
        }
    }

    public Details trouverParId(int id) throws SQLException, DetailsException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM details_commande WHERE id_detail = ?")) {
            ps.setInt(1, id);
            List<Details>list = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
            	while(rs.next()) {
            		list.add(map(rs));
            		break;
            	}
            	Details d = list.getFirst();
                return d;
            }
        }
    }

    public List<Details> trouverParCommande(int idCommande) throws SQLException, DetailsException {
        List<Details> liste = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM details_commande WHERE id_commande = ?")) {
            ps.setInt(1, idCommande);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) liste.add(map(rs));
            }
        }
        return liste;
    }

    public int modifier(Details d) throws SQLException {
        String sql = "UPDATE details_commande SET couleur = ?, taille = ?, nombre = ?, marque = ?, "
                   + "id_commande = ?, prix_unitaire = ? WHERE id_detail = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, d.getCouleur());
            ps.setString(2, d.getTaille());
            ps.setInt(3, d.getNombre());
            ps.setString(4, d.getMarque());
            ps.setInt(5, d.getIdCommande());
            ps.setInt(6,d.getPrixUnitaire());
            ps.setInt(7, d.getIdDetails());
            ps.executeUpdate();
            return 1;
        }
    }

    public boolean supprimer(int id) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM details_commande WHERE id_detail = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }
    public int totalCommande(int idCommande) throws SQLException {
        String sql = "SELECT COALESCE(SUM(nombre * prix_unitaire), 0) FROM details_commande WHERE id_commande = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idCommande);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }
}
