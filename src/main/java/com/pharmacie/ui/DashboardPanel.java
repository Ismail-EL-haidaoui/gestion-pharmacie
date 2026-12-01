package com.pharmacie.ui;

import com.pharmacie.dao.DashboardDAO;
import com.pharmacie.dao.MedicamentDAO;
import com.pharmacie.model.Medicament;
import com.pharmacie.util.UI;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

public class DashboardPanel extends JPanel implements Refreshable {
    private final DashboardDAO dao = new DashboardDAO();
    private final JLabel lbMed = value(), lbCli = value(), lbFour = value(), lbVentes = value(), lbCA = value();
    private final DefaultTableModel lowModel = UI.model("ID", "Médicament", "Catégorie", "Stock", "Seuil minimal");

    public DashboardPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(22, 24, 22, 24));

        JPanel cards = new JPanel(new GridLayout(1, 5, 10, 0));
        cards.add(card("Médicaments", lbMed, new Color(21, 183, 145)));
        cards.add(card("Clients", lbCli, new Color(239, 157, 83)));
        cards.add(card("Fournisseurs", lbFour, new Color(127, 105, 179)));
        cards.add(card("Ventes", lbVentes, new Color(58, 112, 111)));
        cards.add(card("Chiffre d'affaires", lbCA, UI.INK));
        add(cards, BorderLayout.NORTH);

        JTable table = new JTable(lowModel);
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createTitledBorder(
                "Alertes : Médicaments en rupture ou stock faible"));
        add(sp, BorderLayout.CENTER);
        UI.styleTree(this);
    }

    private static JLabel value() {
        JLabel l = new JLabel("0", SwingConstants.CENTER);
        l.setFont(l.getFont().deriveFont(java.awt.Font.BOLD, 24f));
        return l;
    }

    private static JPanel card(String title, JLabel value, Color background) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(background);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(background.darker()),
                BorderFactory.createEmptyBorder(13, 10, 13, 10)));
        JLabel caption = new JLabel(title, SwingConstants.CENTER);
        caption.setForeground(Color.WHITE);
        caption.setFont(caption.getFont().deriveFont(Font.BOLD, 12f));
        value.setForeground(Color.WHITE);
        p.add(caption, BorderLayout.NORTH);
        p.add(value, BorderLayout.CENTER);
        return p;
    }

    @Override
    public void refresh() {
        try {
            lbMed.setText(String.valueOf(dao.nbMedicaments()));
            lbCli.setText(String.valueOf(dao.nbClients()));
            lbFour.setText(String.valueOf(dao.nbFournisseurs()));
            lbVentes.setText(String.valueOf(dao.nbVentes()));
            lbCA.setText(UI.fmt(dao.chiffreAffaires()));
            lowModel.setRowCount(0);
            for (Medicament m : new MedicamentDAO().findLowStock()) {
                lowModel.addRow(new Object[]{m.id(), m.nom(), m.categorie(), m.stock(), m.seuil()});
            }
        } catch (SQLException e) {
            UI.error(this, e);
        }
    }
}
