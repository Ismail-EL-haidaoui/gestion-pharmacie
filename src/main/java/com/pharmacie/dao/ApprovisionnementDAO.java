package com.pharmacie.dao;

import com.pharmacie.model.Ligne;
import com.pharmacie.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

public class ApprovisionnementDAO {

    /** Enregistre un approvisionnement et met à jour automatiquement le stock (transaction). */
    public int create(int idFournisseur, int idUtilisateur, String reference, List<Ligne> lignes) throws SQLException {
        if (lignes.isEmpty()) throw new SQLException("L'approvisionnement ne contient aucun médicament.");
        try (Connection cn = DBConnection.getConnection()) {
            cn.setAutoCommit(false);
            try {
                int id;
                try (PreparedStatement ps = cn.prepareStatement(
                        "INSERT INTO approvisionnement(reference_bon, id_fournisseur, id_utilisateur) VALUES (?,?,?)",
                        Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, reference);
                    ps.setInt(2, idFournisseur);
                    ps.setInt(3, idUtilisateur);
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        rs.next();
                        id = rs.getInt(1);
                    }
                }
                try (PreparedStatement insLigne = cn.prepareStatement(
                         "INSERT INTO inclure(id_approvisionnement, id_medicament, quantite_recue, prix_achat) VALUES (?,?,?,?)");
                     PreparedStatement majStock = cn.prepareStatement(
                         "UPDATE medicament SET quantite_stock = quantite_stock + ? WHERE id_medicament = ?")) {
                    for (Ligne l : lignes) {
                        insLigne.setInt(1, id);
                        insLigne.setInt(2, l.idMedicament());
                        insLigne.setInt(3, l.quantite());
                        insLigne.setDouble(4, l.prix());
                        insLigne.executeUpdate();
                        majStock.setInt(1, l.quantite());
                        majStock.setInt(2, l.idMedicament());
                        majStock.executeUpdate();
                    }
                }
                cn.commit();
                return id;
            } catch (SQLException e) {
                cn.rollback();
                throw e;
            }
        }
    }
}
