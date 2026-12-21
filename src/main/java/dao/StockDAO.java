package dao;

import model.Stock;
import java.sql.*;
import java.util.*;

public class StockDAO {
    private Connection conn;

    public StockDAO() {
        try { this.conn = Connector.getConnection(); }
        catch (ClassNotFoundException | SQLException e) { e.printStackTrace(); }
    }

    public void fermer() {
        try { if (conn != null && !conn.isClosed()) conn.close(); }
        catch (SQLException e) { e.printStackTrace(); }
    }

    private Stock map(ResultSet rs) throws SQLException {
        return new Stock(rs.getInt("id_stock"), rs.getString("couleur"),
                         rs.getString("taille"), rs.getInt("nombre"),
                         rs.getInt("prix_unitaire"));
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

    public Stock trouverParId(int id) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM stock WHERE id_stock = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    /* NOUVEAU : trouver un stock par couple (couleur, taille) */
    public Stock trouverParCouleurTaille(String couleur, String taille) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT * FROM stock WHERE couleur = ? AND taille = ?")) {
            ps.setString(1, couleur);
            ps.setString(2, taille);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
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

    public List<Stock> trouverTous(String taille, String couleur, int nombre) throws SQLException {
        List<Stock> liste = new ArrayList<>();
        if (taille.equals("all") && couleur.equals("all") && nombre >= 0) {
            liste = trouverTous();
        } else if (taille.equals("all")) {
            try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM stock WHERE couleur = ?")) {
                ps.setString(1, couleur);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) liste.add(map(rs));
                }
            }
        } else if (couleur.equals("all")) {
            try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM stock WHERE taille = ?")) {
                ps.setString(1, taille);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) liste.add(map(rs));
                }
            }
        } else if (nombre >= 0) {
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT * FROM stock WHERE nombre >= ? AND couleur = ? AND taille = ?")) {
                ps.setInt(1, nombre);
                ps.setString(2, couleur);
                ps.setString(3, taille);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) liste.add(map(rs));
                }
            }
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