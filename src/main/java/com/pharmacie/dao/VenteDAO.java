package com.pharmacie.dao;

import com.pharmacie.model.Ligne;
import com.pharmacie.model.Vente;
import com.pharmacie.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class VenteDAO {

    /**
     * Enregistre une vente complète dans UNE transaction :
     * vente + lignes (contenir) + diminution automatique du stock.
     */
    public int create(int idClient, int idUtilisateur, List<Ligne> lignes) throws SQLException {
        if (lignes.isEmpty()) throw new SQLException("La vente ne contient aucun médicament.");
        double total = lignes.stream().mapToDouble(Ligne::total).sum();

        try (Connection cn = DBConnection.getConnection()) {
            cn.setAutoCommit(false);
            try {
                int idVente;
                try (PreparedStatement ps = cn.prepareStatement(
                        "INSERT INTO vente(montant_total, id_client, id_utilisateur) VALUES (?,?,?)",
                        Statement.RETURN_GENERATED_KEYS)) {
                    ps.setDouble(1, total);
                    ps.setInt(2, idClient);
                    ps.setInt(3, idUtilisateur);
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        rs.next();
                        idVente = rs.getInt(1);
                    }
                }
                try (PreparedStatement insLigne = cn.prepareStatement(
                         "INSERT INTO contenir(id_vente, id_medicament, quantite_vendue, prix_vente) VALUES (?,?,?,?)");
                     PreparedStatement majStock = cn.prepareStatement(
                         "UPDATE medicament SET quantite_stock = quantite_stock - ? WHERE id_medicament = ? AND quantite_stock >= ?")) {
                    for (Ligne l : lignes) {
                        majStock.setInt(1, l.quantite());
                        majStock.setInt(2, l.idMedicament());
                        majStock.setInt(3, l.quantite());
                        if (majStock.executeUpdate() == 0) {
                            throw new SQLException("Stock insuffisant pour : " + l.nom());
                        }
                        insLigne.setInt(1, idVente);
                        insLigne.setInt(2, l.idMedicament());
                        insLigne.setInt(3, l.quantite());
                        insLigne.setDouble(4, l.prix());
                        insLigne.executeUpdate();
                    }
                }
                cn.commit();
                return idVente;
            } catch (SQLException e) {
                cn.rollback();
                throw e;
            }
        }
    }

    public List<Vente> findAll() throws SQLException {
        String sql = "SELECT v.id_vente, v.date_vente, v.montant_total, "
                   + "CONCAT(uc.nom, ' ', c.prenom_client) AS client, CONCAT(uu.nom, ' ', ut.prenom_utilisateur) AS vendeur "
                   + "FROM vente v "
                   + "JOIN client c ON c.id_user = v.id_client JOIN users uc ON uc.id_user = c.id_user "
                   + "JOIN utilisateur ut ON ut.id_user = v.id_utilisateur JOIN users uu ON uu.id_user = ut.id_user "
                   + "ORDER BY v.date_vente DESC";
        List<Vente> list = new ArrayList<>();
        try (Connection cn = DBConnection.getConnection();
             Statement st = cn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Vente(rs.getInt(1), rs.getTimestamp(2), rs.getDouble(3), rs.getString(4), rs.getString(5)));
            }
        }
        return list;
    }

    public List<Ligne> findLignes(int idVente) throws SQLException {
        String sql = "SELECT ct.id_medicament, m.nom_medicament, ct.quantite_vendue, ct.prix_vente "
                   + "FROM contenir ct JOIN medicament m ON m.id_medicament = ct.id_medicament WHERE ct.id_vente = ?";
        List<Ligne> list = new ArrayList<>();
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idVente);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Ligne(rs.getInt(1), rs.getString(2), rs.getInt(3), rs.getDouble(4)));
                }
            }
        }
        return list;
    }
}
