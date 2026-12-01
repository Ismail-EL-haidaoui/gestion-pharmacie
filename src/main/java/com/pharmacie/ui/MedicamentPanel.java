package com.pharmacie.ui;

import com.pharmacie.dao.CategorieDAO;
import com.pharmacie.dao.MedicamentDAO;
import com.pharmacie.model.Categorie;
import com.pharmacie.model.Medicament;
import com.pharmacie.util.UI;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class MedicamentPanel extends JPanel implements Refreshable {
    private final MedicamentDAO dao = new MedicamentDAO();
    private final DefaultTableModel model = UI.model("ID", "Nom", "Catégorie", "Description", "Prix (DH)", "Quantité", "Seuil");
    private final JTable table = new JTable(model);
    private List<Medicament> data = new ArrayList<>();

    private final JTextField tfSearch = new JTextField(20);
    private final JTextField tfNom = new JTextField(18), tfDesc = new JTextField(18),
            tfPrix = new JTextField(18), tfStock = new JTextField(18), tfSeuil = new JTextField(18);
    private final JComboBox<Categorie> cbCat = new JComboBox<>();
    private Integer selectedId = null;

    public MedicamentPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel pageHeading = new JPanel(new BorderLayout(12, 0));
        pageHeading.setOpaque(false);
        JLabel heading = new JLabel("Catalogue des médicaments");
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 22f));
        JLabel description = new JLabel("Gérez les produits et surveillez les niveaux de stock.");
        description.setForeground(new Color(112, 108, 103));
        JPanel headingCopy = new JPanel();
        headingCopy.setLayout(new javax.swing.BoxLayout(headingCopy, javax.swing.BoxLayout.Y_AXIS));
        headingCopy.setOpaque(false);
        headingCopy.add(heading);
        headingCopy.add(description);
        pageHeading.add(headingCopy, BorderLayout.WEST);

        JPanel search = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        search.setOpaque(false);
        JButton btSearch = new JButton("Rechercher");
        JButton btAll = new JButton("Afficher tout");
        search.add(new JLabel("Nom ou identifiant :"));
        search.add(tfSearch);
        search.add(btSearch);
        search.add(btAll);
        JPanel top = new JPanel(new BorderLayout(0, 8));
        top.setOpaque(false);
        top.add(pageHeading, BorderLayout.NORTH);
        top.add(search, BorderLayout.CENTER);
        add(top, BorderLayout.NORTH);

        // --- Tableau (rouge si stock faible) ---
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                Component comp = super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                boolean low = r < data.size() && data.get(r).stockFaible();
                comp.setForeground(sel ? t.getSelectionForeground() : (low ? Color.RED : t.getForeground()));
                return comp;
            }
        });
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) fillForm();
        });
        add(new JScrollPane(table), BorderLayout.CENTER);

        // --- Formulaire ---
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Médicament"));
        UI.addRow(form, 0, "Nom :", tfNom);
        UI.addRow(form, 1, "Description :", tfDesc);
        UI.addRow(form, 2, "Prix unitaire (DH) :", tfPrix);
        UI.addRow(form, 3, "Quantité en stock :", tfStock);
        UI.addRow(form, 4, "Seuil minimal :", tfSeuil);
        UI.addRow(form, 5, "Catégorie :", cbCat);
        JButton btAdd = new JButton("Ajouter"), btEdit = new JButton("Modifier"),
                btDel = new JButton("Supprimer"), btClear = new JButton("Vider");
        JPanel buttons = new JPanel(new FlowLayout());
        buttons.add(btAdd); buttons.add(btEdit); buttons.add(btDel); buttons.add(btClear);
        JPanel east = new JPanel(new BorderLayout());
        east.add(form, BorderLayout.NORTH);
        east.add(buttons, BorderLayout.CENTER);
        add(east, BorderLayout.EAST);

        // --- Événements ---
        btSearch.addActionListener(e -> search());
        tfSearch.addActionListener(e -> search());
        btAll.addActionListener(e -> { tfSearch.setText(""); refresh(); });
        btAdd.addActionListener(e -> add());
        btEdit.addActionListener(e -> edit());
        btDel.addActionListener(e -> delete());
        btClear.addActionListener(e -> clearForm());
        UI.styleTree(this);
    }

    @Override
    public void refresh() {
        try {
            Categorie old = (Categorie) cbCat.getSelectedItem();
            cbCat.removeAllItems();
            for (Categorie c : new CategorieDAO().findAll()) cbCat.addItem(c);
            if (old != null) cbCat.setSelectedItem(old);
            load(dao.findAll());
        } catch (SQLException e) {
            UI.error(this, e);
        }
    }

    private void load(List<Medicament> list) {
        data = list;
        model.setRowCount(0);
        for (Medicament m : list) {
            model.addRow(new Object[]{m.id(), m.nom(), m.categorie(), m.description(), m.prix(), m.stock(), m.seuil()});
        }
        clearForm();
    }

    private void search() {
        String kw = tfSearch.getText().trim();
        if (kw.isEmpty()) { refresh(); return; }
        try { load(dao.search(kw)); } catch (SQLException e) { UI.error(this, e); }
    }

    private void fillForm() {
        int r = table.getSelectedRow();
        if (r < 0 || r >= data.size()) return;
        Medicament m = data.get(r);
        selectedId = m.id();
        tfNom.setText(m.nom());
        tfDesc.setText(m.description());
        tfPrix.setText(String.valueOf(m.prix()));
        tfStock.setText(String.valueOf(m.stock()));
        tfSeuil.setText(String.valueOf(m.seuil()));
        for (int i = 0; i < cbCat.getItemCount(); i++) {
            if (cbCat.getItemAt(i).id() == m.idCategorie()) cbCat.setSelectedIndex(i);
        }
    }

    private void clearForm() {
        selectedId = null;
        tfNom.setText(""); tfDesc.setText(""); tfPrix.setText(""); tfStock.setText(""); tfSeuil.setText("");
        table.clearSelection();
    }

    /** Lit et valide le formulaire ; retourne null si invalide. */
    private Medicament readForm() {
        String nom = tfNom.getText().trim();
        Categorie cat = (Categorie) cbCat.getSelectedItem();
        if (nom.isEmpty() || cat == null) {
            UI.warn(this, "Le nom et la catégorie sont obligatoires.");
            return null;
        }
        try {
            double prix = Double.parseDouble(tfPrix.getText().trim().replace(',', '.'));
            int stock = Integer.parseInt(tfStock.getText().trim());
            int seuil = Integer.parseInt(tfSeuil.getText().trim());
            if (prix < 0 || stock < 0 || seuil < 0) throw new NumberFormatException();
            return new Medicament(selectedId == null ? 0 : selectedId, nom, tfDesc.getText().trim(), prix, stock, seuil, cat.id(), cat.libelle());
        } catch (NumberFormatException ex) {
            UI.warn(this, "Prix, quantité et seuil doivent être des nombres positifs.");
            return null;
        }
    }

    private void add() {
        Medicament m = readForm();
        if (m == null) return;
        try { dao.insert(m); refresh(); } catch (SQLException e) { UI.error(this, e); }
    }

    private void edit() {
        if (selectedId == null) { UI.warn(this, "Sélectionnez d'abord un médicament dans le tableau."); return; }
        Medicament m = readForm();
        if (m == null) return;
        try { dao.update(m); refresh(); } catch (SQLException e) { UI.error(this, e); }
    }

    private void delete() {
        if (selectedId == null) { UI.warn(this, "Sélectionnez d'abord un médicament dans le tableau."); return; }
        if (!UI.confirm(this, "Supprimer ce médicament ?")) return;
        try { dao.delete(selectedId); refresh(); } catch (SQLException e) { UI.error(this, e); }
    }
}
