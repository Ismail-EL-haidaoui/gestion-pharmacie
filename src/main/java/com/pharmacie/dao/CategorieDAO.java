package com.pharmacie.dao;

import com.pharmacie.model.Categorie;
import com.pharmacie.util.DBConnection;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class CategorieDAO {
    public List<Categorie> findAll() throws SQLException {
        List<Categorie> list = new ArrayList<>();
        try (Connection cn = DBConnection.getConnection();
             Statement st = cn.createStatement();
             ResultSet rs = st.executeQuery("SELECT id_categorie, libelle_categorie FROM categorie ORDER BY libelle_categorie")) {
            while (rs.next()) list.add(new Categorie(rs.getInt(1), rs.getString(2)));
        }
        return list;
    }
}
