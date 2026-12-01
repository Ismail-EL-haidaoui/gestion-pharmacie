package com.pharmacie.dao;

import com.pharmacie.model.Client;
import com.pharmacie.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClientDAO {
    private static final String SELECT =
        "SELECT u.id_user, u.nom, c.prenom_client, u.telephone, u.adresse FROM users u JOIN client c ON c.id_user = u.id_user ";

    private List<Client> query(String sql, Object... params) throws SQLException {
        List<Client> list = new ArrayList<>();
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Client(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getString(5)));
                }
            }
        }
        return list;
    }

    public List<Client> findAll() throws SQLException {
        return query(SELECT + "ORDER BY u.nom, c.prenom_client");
    }

    public List<Client> search(String kw) throws SQLException {
        String k = "%" + kw + "%";
        return query(SELECT + "WHERE u.nom LIKE ? OR c.prenom_client LIKE ? OR u.telephone LIKE ? ORDER BY u.nom", k, k, k);
    }

    public void insert(Client c) throws SQLException {
        try (Connection cn = DBConnection.getConnection()) {
            cn.setAutoCommit(false);
            try {
                int id = UserDAO.insert(cn, c.nom(), c.telephone(), c.adresse());
                try (PreparedStatement ps = cn.prepareStatement("INSERT INTO client(id_user, prenom_client) VALUES (?,?)")) {
                    ps.setInt(1, id);
                    ps.setString(2, c.prenom());
                    ps.executeUpdate();
                }
                cn.commit();
            } catch (SQLException e) {
                cn.rollback();
                throw e;
            }
        }
    }

    public void update(Client c) throws SQLException {
        try (Connection cn = DBConnection.getConnection()) {
            cn.setAutoCommit(false);
            try {
                UserDAO.update(cn, c.id(), c.nom(), c.telephone(), c.adresse());
                try (PreparedStatement ps = cn.prepareStatement("UPDATE client SET prenom_client=? WHERE id_user=?")) {
                    ps.setString(1, c.prenom());
                    ps.setInt(2, c.id());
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
