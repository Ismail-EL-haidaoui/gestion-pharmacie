package com.pharmacie.dao;

import com.pharmacie.model.Medicament;
import com.pharmacie.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MedicamentDAO {
    private static final String SELECT =
        "SELECT m.*, c.libelle_categorie FROM medicament m JOIN categorie c ON c.id_categorie = m.id_categorie ";

    private List<Medicament> query(String sql, Object... params) throws SQLException {
        List<Medicament> list = new ArrayList<>();
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Medicament(rs.getInt("id_medicament"), rs.getString("nom_medicament"),
                            rs.getString("description"), rs.getDouble("prix_unitaire"), rs.getInt("quantite_stock"),
                            rs.getInt("seuil_minimal"), rs.getInt("id_categorie"), rs.getString("libelle_categorie")));
                }
            }
        }
        return list;
    }

    public List<Medicament> findAll() throws SQLException {
        return query(SELECT + "ORDER BY m.nom_medicament");
    }

    /** Recherche par nom (partiel) ou par identifiant exact. */
    public List<Medicament> search(String kw) throws SQLException {
        return query(SELECT + "WHERE m.nom_medicament LIKE ? OR CAST(m.id_medicament AS CHAR) = ? ORDER BY m.nom_medicament",
                "%" + kw + "%", kw);
    }

    public List<Medicament> findLowStock() throws SQLException {
        return query(SELECT + "WHERE m.quantite_stock < m.seuil_minimal ORDER BY m.quantite_stock");
    }

    public void insert(Medicament m) throws SQLException {
        String sql = "INSERT INTO medicament(nom_medicament, description, prix_unitaire, quantite_stock, seuil_minimal, id_categorie) VALUES (?,?,?,?,?,?)";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, m.nom());
            ps.setString(2, m.description());
            ps.setDouble(3, m.prix());
            ps.setInt(4, m.stock());
            ps.setInt(5, m.seuil());
            ps.setInt(6, m.idCategorie());
            ps.executeUpdate();
        }
    }

    public void update(Medicament m) throws SQLException {
        String sql = "UPDATE medicament SET nom_medicament=?, description=?, prix_unitaire=?, quantite_stock=?, seuil_minimal=?, id_categorie=? WHERE id_medicament=?";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, m.nom());
            ps.setString(2, m.description());
            ps.setDouble(3, m.prix());
            ps.setInt(4, m.stock());
            ps.setInt(5, m.seuil());
            ps.setInt(6, m.idCategorie());
            ps.setInt(7, m.id());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement("DELETE FROM medicament WHERE id_medicament=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
