package dao;

import model.Livraison;
import model.LivraisonException;

import java.sql.*;
import java.util.*;

public class LivraisonDAO {
    private Connection conn;

    public LivraisonDAO() {
        try { this.conn = Connector.getConnection(); }
        catch (ClassNotFoundException | SQLException e) { e.printStackTrace(); }
    }

    /* ---------- Mapping (FIX : date_livraison incluse) ---------- */
    private Livraison map(ResultSet rs) throws SQLException {
        Livraison l = new Livraison(rs.getInt("frais"), rs.getInt("id_commande"));
        l.setIdLivraison(rs.getInt("id_livraison"));
        String dl = rs.getString("date_livraison");
        if (dl != null && !dl.isBlank()) {
            try { l.setDateLivraison(dl); }
            catch (LivraisonException ignored) {}
        }
        return l;
    }

    /* ---------- Ajouter (FIX : date_livraison) ---------- */
    public int ajouter(Livraison l) throws SQLException {
        String sql = "INSERT INTO livraison (frais, id_commande, date_livraison) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, l.getFrais());
            ps.setInt(2, l.getIdCommande());
            if (l.getDateLivraison() != null && !l.getDateLivraison().isBlank()) {
                ps.setTimestamp(3, Timestamp.valueOf(normalize(l.getDateLivraison())));
            } else {
                ps.setNull(3, Types.TIMESTAMP);
            }
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : -1;
            }
        }
    }

    public Optional<Livraison> trouverParId(int id) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT * FROM livraison WHERE id_livraison = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    public List<Livraison> trouverParCommande(int idCommande) throws SQLException {
        List<Livraison> livs = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT * FROM livraison WHERE id_commande = ?")) {
            ps.setInt(1, idCommande);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) livs.add(map(rs));
            }
        }
        return livs;
    }

    public List<Livraison> trouverTous() throws SQLException {
        List<Livraison> liste = new ArrayList<>();
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM livraison")) {
            while (rs.next()) liste.add(map(rs));
        }
        return liste;
    }

    /* ---------- Modifier (FIX : date_livraison) ---------- */
    public boolean modifier(Livraison l) throws SQLException {
        String sql = "UPDATE livraison SET frais = ?, id_commande = ?, date_livraison = ? "
                   + "WHERE id_livraison = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, l.getFrais());
            ps.setInt(2, l.getIdCommande());
            if (l.getDateLivraison() != null && !l.getDateLivraison().isBlank()) {
                ps.setTimestamp(3, Timestamp.valueOf(normalize(l.getDateLivraison())));
            } else {
                ps.setNull(3, Types.TIMESTAMP);
            }
            ps.setInt(4, l.getIdLivraison());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean supprimer(int id) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "DELETE FROM livraison WHERE id_livraison = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public Livraison trouverDernierAjouter() throws SQLException, LivraisonException {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT * FROM livraison ORDER BY id_livraison DESC LIMIT 1")) {
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
                return null;
            }
        }
    }

    /* Normalise "2026-12-25T14:30" → "2026-12-25 14:30:00" */
    private String normalize(String d) {
        if (d == null) return null;
        if (d.contains("T")) d = d.replace("T", " ");
        if (d.length() == 16) d += ":00";
        return d;
    }
}