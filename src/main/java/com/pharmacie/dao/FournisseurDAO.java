package com.pharmacie.dao;

import com.pharmacie.model.Fournisseur;
import com.pharmacie.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class FournisseurDAO {
    private static final String SELECT =
        "SELECT u.id_user, u.nom, f.email_fournisseur, u.telephone, u.adresse FROM users u JOIN fournisseur f ON f.id_user = u.id_user ";

    private List<Fournisseur> query(String sql, Object... params) throws SQLException {
        List<Fournisseur> list = new ArrayList<>();
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Fournisseur(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getString(5)));
                }
            }
        }
        return list;
    }

    public List<Fournisseur> findAll() throws SQLException {
        return query(SELECT + "ORDER BY u.nom");
    }

    public List<Fournisseur> search(String kw) throws SQLException {
        String k = "%" + kw + "%";
        return query(SELECT + "WHERE u.nom LIKE ? OR f.email_fournisseur LIKE ? OR u.telephone LIKE ? ORDER BY u.nom", k, k, k);
    }

    public void insert(Fournisseur f) throws SQLException {
        try (Connection cn = DBConnection.getConnection()) {
            cn.setAutoCommit(false);
            try {
                int id = UserDAO.insert(cn, f.nom(), f.telephone(), f.adresse());
                try (PreparedStatement ps = cn.prepareStatement("INSERT INTO fournisseur(id_user, email_fournisseur) VALUES (?,?)")) {
                    ps.setInt(1, id);
                    ps.setString(2, f.email());
                    ps.executeUpdate();
                }
                cn.commit();
            } catch (SQLException e) {
                cn.rollback();
                throw e;
            }
        }
    }

    public void update(Fournisseur f) throws SQLException {
        try (Connection cn = DBConnection.getConnection()) {
            cn.setAutoCommit(false);
            try {
                UserDAO.update(cn, f.id(), f.nom(), f.telephone(), f.adresse());
                try (PreparedStatement ps = cn.prepareStatement("UPDATE fournisseur SET email_fournisseur=? WHERE id_user=?")) {
                    ps.setString(1, f.email());
                    ps.setInt(2, f.id());
                    ps.executeUpdate();
                }
                cn.commit();
            } catch (SQLException e) {
                cn.rollback();
                throw e;
            }
        }
    }

    public void delete(int id) throws SQLException {
        UserDAO.delete(id);
    }
}
