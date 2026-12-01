package com.pharmacie.ui;

import com.pharmacie.dao.ApprovisionnementDAO;
import com.pharmacie.dao.FournisseurDAO;
import com.pharmacie.dao.MedicamentDAO;
import com.pharmacie.model.Fournisseur;
import com.pharmacie.model.Ligne;
import com.pharmacie.model.Medicament;
import com.pharmacie.util.Session;
import com.pharmacie.util.UI;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class StockPanel extends JPanel implements Refreshable {
    // --- État du stock ---
    private final DefaultTableModel stockModel = UI.model("ID", "Médicament", "Catégorie", "Prix (DH)", "Quantité", "Seuil", "État");
    private final JTable stockTable = new JTable(stockModel);
    private List<Medicament> meds = new ArrayList<>();

    // --- Approvisionnement ---
    private final JComboBox<Fournisseur> cbFour = new JComboBox<>();
    private final JTextField tfRef = new JTextField(12);
    private final JComboBox<Medicament> cbMed = new JComboBox<>();
    private final JSpinner spQte = new JSpinner(new SpinnerNumberModel(1, 1, 100000, 1));
    private final JTextField tfPrixAchat = new JTextField(7);
    private final DefaultTableModel lineModel = UI.model("Médicament", "Quantité reçue", "Prix d'achat", "Total");
    private final JTable lineTable = new JTable(lineModel);
    private final List<Ligne> lignes = new ArrayList<>();
    private final JLabel lbTotal = new JLabel("Total : 0.00 DH");

    public StockPanel() {
        setLayout(new BorderLayout());
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("État du stock", buildStock());
        tabs.addTab("Nouvel approvisionnement", buildAppro());
        add(tabs);
        UI.styleTree(this);
    }

    private JPanel buildStock() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        stockTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                Component comp = super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                boolean low = r < meds.size() && meds.get(r).stockFaible();
                comp.setForeground(sel ? t.getSelectionForeground() : (low ? Color.RED : t.getForeground()));
                return comp;
            }
        });
        p.add(new JScrollPane(stockTable), BorderLayout.CENTER);
        p.add(new JLabel("Les médicaments en rouge ont une quantité inférieure au seuil minimal : pensez à les réapprovisionner."),
                BorderLayout.SOUTH);
        return p;
    }

    private JPanel buildAppro() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btAdd = new JButton("Ajouter la ligne");
        cbFour.setPreferredSize(new Dimension(160, 26));
        cbMed.setPreferredSize(new Dimension(240, 26));
        top.add(new JLabel("Fournisseur :")); top.add(cbFour);
        top.add(new JLabel("Réf. bon :")); top.add(tfRef);
        top.add(new JLabel("Médicament :")); top.add(cbMed);
        top.add(new JLabel("Quantité :")); top.add(spQte);
        top.add(new JLabel("Prix d'achat :")); top.add(tfPrixAchat);
        top.add(btAdd);
        p.add(top, BorderLayout.NORTH);
        p.add(new JScrollPane(lineTable), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btRemove = new JButton("Retirer la ligne"), btSave = new JButton("Enregistrer l'approvisionnement");
        bottom.add(lbTotal); bottom.add(btRemove); bottom.add(btSave);
        p.add(bottom, BorderLayout.SOUTH);

        btAdd.addActionListener(e -> addLine());
        btRemove.addActionListener(e -> {
            int r = lineTable.getSelectedRow();
            if (r < 0) { UI.warn(this, "Sélectionnez une ligne."); return; }
            lignes.remove(r);
            updateLines();
        });
        btSave.addActionListener(e -> save());
        return p;
    }

    @Override
    public void refresh() {
        try {
            meds = new MedicamentDAO().findAll();
            stockModel.setRowCount(0);
            for (Medicament m : meds) {
                stockModel.addRow(new Object[]{m.id(), m.nom(), m.categorie(), m.prix(), m.stock(), m.seuil(),
                        m.stockFaible() ? "STOCK FAIBLE" : "OK"});
            }
            cbFour.removeAllItems();
            for (Fournisseur f : new FournisseurDAO().findAll()) cbFour.addItem(f);
            cbMed.removeAllItems();
            for (Medicament m : meds) cbMed.addItem(m);
        } catch (SQLException e) {
            UI.error(this, e);
        }
    }

    private void addLine() {
        Medicament m = (Medicament) cbMed.getSelectedItem();
        if (m == null) { UI.warn(this, "Aucun médicament disponible."); return; }
        double prix;
        try {
            prix = Double.parseDouble(tfPrixAchat.getText().trim().replace(',', '.'));
            if (prix < 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            UI.warn(this, "Le prix d'achat doit être un nombre positif.");
            return;
        }
        lignes.add(new Ligne(m.id(), m.nom(), (Integer) spQte.getValue(), prix));
        spQte.setValue(1);
        tfPrixAchat.setText("");
        updateLines();
    }

    private void updateLines() {
        lineModel.setRowCount(0);
        double total = 0;
        for (Ligne l : lignes) {
            lineModel.addRow(new Object[]{l.nom(), l.quantite(), UI.fmt(l.prix()), UI.fmt(l.total())});
            total += l.total();
        }
        lbTotal.setText("Total : " + UI.fmt(total));
    }

    private void save() {
        Fournisseur f = (Fournisseur) cbFour.getSelectedItem();
        if (f == null) { UI.warn(this, "Sélectionnez un fournisseur."); return; }
        if (lignes.isEmpty()) { UI.warn(this, "Ajoutez au moins une ligne."); return; }
        try {
            int id = new ApprovisionnementDAO().create(f.id(), Session.get().id(), tfRef.getText().trim(), new ArrayList<>(lignes));
            UI.info(this, "Approvisionnement n°" + id + " enregistré. Le stock a été mis à jour.");
            lignes.clear();
            tfRef.setText("");
            updateLines();
            refresh();
        } catch (SQLException e) {
            UI.error(this, e);
        }
    }
}
