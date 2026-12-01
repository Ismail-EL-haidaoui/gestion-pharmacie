package com.pharmacie.dao;

import com.pharmacie.model.Utilisateur;
import com.pharmacie.util.DBConnection;
import com.pharmacie.util.PasswordUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UtilisateurDAO {
    /** Retourne l'utilisateur si login/mot de passe corrects, sinon null. */
    public Utilisateur authenticate(String login, String motDePasse) throws SQLException {
        String sql = "SELECT u.id_user, u.nom, ut.prenom_utilisateur, ut.login, ut.role "
                   + "FROM utilisateur ut JOIN users u ON u.id_user = ut.id_user "
                   + "WHERE ut.login = ? AND ut.mot_de_passe = ?";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, login);
            ps.setString(2, PasswordUtil.sha256(motDePasse));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Utilisateur(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getString(5));
                }
            }
        }
        return null;
    }
}
