package dao;

import model.User;
import model.UserException;

import java.sql.*;
import java.util.*;

public class UserDAO {
    private final Connection conn;

    public UserDAO(Connection conn) { this.conn = conn; }

    private User map(ResultSet rs) throws SQLException, UserException {
        return new User(rs.getInt("id_user"), rs.getString("nom"), rs.getString("email"),
                rs.getString("mdp"), rs.getString("role"), rs.getString("contact"));
    }

    /** Le mot de passe doit déjà être hashé (ex. BCrypt) avant d'arriver ici. */
    public int ajouter(User u) throws SQLException {
        String sql = "INSERT INTO `user` (nom, email, mdp, role, contact) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, u.getNom());
            ps.setString(2, u.getEmail());
            ps.setString(3, u.getPass());
            ps.setString(4, u.getRole() != null ? u.getRole() : "client");
            ps.setString(5, u.getContact());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : -1;
            }
        }
    }

    public Optional<User> trouverParId(int id) throws SQLException, UserException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM `user` WHERE id_user = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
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

    public List<User> trouverTous() throws SQLException, UserException {
        List<User> liste = new ArrayList<>();
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM `user`")) {
            while (rs.next()) liste.add(map(rs));
        }
        return liste;
    }

    public boolean modifier(User u) throws SQLException {
        String sql = "UPDATE `user` SET nom = ?, email = ?, mdp = ?, role = ?, contact = ? WHERE id_user = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, u.getNom());
            ps.setString(2, u.getEmail());
            ps.setString(3, u.getPass());
            ps.setString(4, u.getRole());
            ps.setString(5, u.getContact());
            ps.setInt(6, u.getIdUser());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean supprimer(int id) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM `user` WHERE id_user = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }
}
