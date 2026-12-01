package com.pharmacie.dao;

import com.pharmacie.util.DBConnection;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DashboardDAO {
    private double scalar(String sql) throws SQLException {
        try (Connection cn = DBConnection.getConnection();
             Statement st = cn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            return rs.next() ? rs.getDouble(1) : 0;
        }
    }

    public int nbMedicaments()  throws SQLException { return (int) scalar("SELECT COUNT(*) FROM medicament"); }
    public int nbClients()      throws SQLException { return (int) scalar("SELECT COUNT(*) FROM client"); }
    public int nbFournisseurs() throws SQLException { return (int) scalar("SELECT COUNT(*) FROM fournisseur"); }
    public int nbVentes()       throws SQLException { return (int) scalar("SELECT COUNT(*) FROM vente"); }
    public double chiffreAffaires() throws SQLException { return scalar("SELECT COALESCE(SUM(montant_total), 0) FROM vente"); }
}
