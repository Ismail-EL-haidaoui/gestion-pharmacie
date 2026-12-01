package com.pharmacie.dao;

import com.pharmacie.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/** Opérations sur la super-entité USER (table users), utilisées par les sous-types. */
public class UserDAO {
    private UserDAO() { }

    static int insert(Connection cn, String nom, String tel, String adresse) throws SQLException {
        String sql = "INSERT INTO users(nom, telephone, adresse) VALUES (?,?,?)";
        try (PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, nom);
            ps.setString(2, tel);
            ps.setString(3, adresse);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    static void update(Connection cn, int id, String nom, String tel, String adresse) throws SQLException {
        String sql = "UPDATE users SET nom=?, telephone=?, adresse=? WHERE id_user=?";
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, nom);
            ps.setString(2, tel);
            ps.setString(3, adresse);
            ps.setInt(4, id);
            ps.executeUpdate();
        }
    }

    /** La suppression dans users supprime aussi la ligne du sous-type (ON DELETE CASCADE). */
    public static void delete(int id) throws SQLException {
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement("DELETE FROM users WHERE id_user=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
