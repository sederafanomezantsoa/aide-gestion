package dao;

import model.Stock;
import java.sql.*;
import java.util.*;

public class StockDAO {
    private Connection conn;

    public StockDAO() { try {
		this.conn = Connector.getConnection();
	} catch (ClassNotFoundException | SQLException e) {
		e.printStackTrace();
	} }

    private Stock map(ResultSet rs) throws SQLException {
        return new Stock(rs.getInt("id_stock"), rs.getString("couleur"), rs.getString("taille"),
                rs.getInt("nombre"),rs.getInt("prix_unitaire"));
    }

    public int ajouter(Stock s) throws SQLException {
        String sql = "INSERT INTO stock (couleur, taille, nombre, prix_unitaire) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, s.getCouleur());
            ps.setString(2, s.getTaille());
            ps.setInt(3, s.getNombre());
            ps.setInt(4, s.getPrixUnitaire());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : -1;
            }
        }
    }

    public Optional<Stock> trouverParId(int id) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM stock WHERE id_stock = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    public List<Stock> trouverTous() throws SQLException {
        List<Stock> liste = new ArrayList<>();
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM stock")) {
            while (rs.next()) liste.add(map(rs));
        }
        return liste;
    }
    
    public List<Stock> trouverTous(String taille,String couleur,int nombre) throws SQLException {
        List<Stock> liste = new ArrayList<>();
        
        if(taille.equals("all") && couleur.equals("all") && nombre >=0) {
        	trouverTous();
        }
        else if (taille.equals("all")) {
        	String sql = "SELECT * FROM stock where couleur = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
            	ps.setString(1,couleur);
            	ResultSet rs = ps.executeQuery();
                while (rs.next()) liste.add(map(rs));
            }
        }
        else if(couleur.equals("all")) {
            String sql = "SELECT * FROM stock where taille=?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
            	ps.setString(1,taille);
            	ResultSet rs = ps.executeQuery();
                while (rs.next()) liste.add(map(rs));
            }
        }
        else if (nombre>=0) {
        	
            String sql = "SELECT * FROM stock where nombre >= ? AND couleur = ? AND taille = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
            	ps.setInt(1,nombre);
            	ps.setString(2, couleur);
            	ps.setString(3, taille);
            	ResultSet rs = ps.executeQuery();
                while (rs.next()) liste.add(map(rs));
                System.out.println("on est là");
            }
        }
        else {
        	System.out.println("erreur ao @ sql service stock");
        }
        return liste;
    }
    

    public List<Stock> trouverDisponibles() throws SQLException {
        List<Stock> liste = new ArrayList<>();
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM stock WHERE nombre > 0")) {
            while (rs.next()) liste.add(map(rs));
        }
        return liste;
    }

    public boolean modifier(Stock s) throws SQLException {
        String sql = "UPDATE stock SET couleur = ?, taille = ?, nombre = ?, prix_unitaire = ? WHERE id_stock = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, s.getCouleur());
            ps.setString(2, s.getTaille());
            ps.setInt(3, s.getNombre());
            ps.setInt(4, s.getPrixUnitaire());
            ps.setInt(5, s.getIdStock());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean decrementer(int idStock, int quantite) throws SQLException {
        String sql = "UPDATE stock SET nombre = nombre - ? WHERE id_stock = ? AND nombre >= ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, quantite);
            ps.setInt(2, idStock);
            ps.setInt(3, quantite);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean supprimer(int id) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM stock WHERE id_stock = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }
}
