package dao;

import model.Marque;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MarqueDAO {
	private Connection conn ;
    private void setConnection() throws SQLException, ClassNotFoundException {
    	this.conn = Connector.getConnection();
    }

    private Marque map(ResultSet rs) throws SQLException {
        return new Marque(
            rs.getInt("id_marque"),
            rs.getString("marque")
        );
    }
    public MarqueDAO(){
    	try {
			setConnection();
		} catch (ClassNotFoundException | SQLException e) {
			e.printStackTrace();
		}
    }
    public void inserer(Marque m) throws SQLException {
        String sql = "INSERT INTO marque (marque) VALUES (?)";
        try (
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, m.getMarque());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    m.setIdMarque(keys.getInt(1));
                }
            }
        }
    }

    public Marque trouverParId(int id) throws SQLException {
        String sql = "SELECT id_marque, marque FROM marque WHERE id_marque = ?";
        try (
            PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {        
                    return map(rs);
                }
            }
        }
        return null;
    }
    public List<Marque> trouverTous() throws SQLException {
        List<Marque> liste = new ArrayList<>();
        String sql = "SELECT id_marque, marque FROM marque ORDER BY id_marque";
        try (
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {          
                liste.add(map(rs));
            }
        }
        return liste;
    }

    public void modifier(Marque m) throws SQLException {
        String sql = "UPDATE marque SET marque = ? WHERE id_marque = ?";
        try (
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, m.getMarque());
            ps.setInt(2, m.getIdMarque());
            ps.executeUpdate();
        }
    }
    public void supprimer(int id) throws SQLException {
        String sql = "DELETE FROM marque WHERE id_marque = ?";
        try (
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
    public void fermer() {
        try { if (conn != null && !conn.isClosed()) conn.close(); }
        catch (SQLException e) { e.printStackTrace(); }
    }

    public Marque trouverParMarque(String marque) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT id_marque, marque FROM marque WHERE LOWER(marque) = LOWER(?)")) {
            ps.setString(1, marque);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }
}