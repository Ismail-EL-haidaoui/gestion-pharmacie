package com.pharmacie.ui;

import com.pharmacie.dao.FournisseurDAO;
import com.pharmacie.model.Fournisseur;
import com.pharmacie.util.UI;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

public class FournisseurPanel extends JPanel implements Refreshable {
    private final FournisseurDAO dao = new FournisseurDAO();
    private final DefaultTableModel model = UI.model("ID", "Nom", "Email", "Téléphone", "Adresse");
    private final JTable table = new JTable(model);
    private List<Fournisseur> data = new ArrayList<>();
    private final JTextField tfSearch = new JTextField(20);
    private final JTextField tfNom = new JTextField(18), tfEmail = new JTextField(18),
            tfTel = new JTextField(18), tfAdresse = new JTextField(18);
    private Integer selectedId = null;

    public FournisseurPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btSearch = new JButton("Rechercher"), btAll = new JButton("Afficher tout");
        top.add(new JLabel("Nom, email ou téléphone :"));
        top.add(tfSearch); top.add(btSearch); top.add(btAll);
        add(top, BorderLayout.NORTH);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) fillForm(); });
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Fournisseur"));
        UI.addRow(form, 0, "Nom :", tfNom);
        UI.addRow(form, 1, "Email :", tfEmail);
        UI.addRow(form, 2, "Téléphone :", tfTel);
        UI.addRow(form, 3, "Adresse :", tfAdresse);
        JButton btAdd = new JButton("Ajouter"), btEdit = new JButton("Modifier"),
                btDel = new JButton("Supprimer"), btClear = new JButton("Vider");
        JPanel buttons = new JPanel(new FlowLayout());
        buttons.add(btAdd); buttons.add(btEdit); buttons.add(btDel); buttons.add(btClear);
        JPanel east = new JPanel(new BorderLayout());
        east.add(form, BorderLayout.NORTH);
        east.add(buttons, BorderLayout.CENTER);
        add(east, BorderLayout.EAST);

        btSearch.addActionListener(e -> search());
        tfSearch.addActionListener(e -> search());
        btAll.addActionListener(e -> { tfSearch.setText(""); refresh(); });
        btAdd.addActionListener(e -> save(true));
        btEdit.addActionListener(e -> save(false));
        btDel.addActionListener(e -> delete());
        btClear.addActionListener(e -> clearForm());
        UI.styleTree(this);
    }

    @Override
    public void refresh() {
        try { load(dao.findAll()); } catch (SQLException e) { UI.error(this, e); }
    }

    private void load(List<Fournisseur> list) {
        data = list;
        model.setRowCount(0);
        for (Fournisseur f : list) model.addRow(new Object[]{f.id(), f.nom(), f.email(), f.telephone(), f.adresse()});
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
        Fournisseur f = data.get(r);
        selectedId = f.id();
        tfNom.setText(f.nom());
        tfEmail.setText(f.email() == null ? "" : f.email());
        tfTel.setText(f.telephone() == null ? "" : f.telephone());
        tfAdresse.setText(f.adresse() == null ? "" : f.adresse());
    }

    private void clearForm() {
        selectedId = null;
        tfNom.setText(""); tfEmail.setText(""); tfTel.setText(""); tfAdresse.setText("");
        table.clearSelection();
    }

    private void save(boolean isNew) {
        if (!isNew && selectedId == null) { UI.warn(this, "Sélectionnez d'abord un fournisseur dans le tableau."); return; }
        if (tfNom.getText().trim().isEmpty()) { UI.warn(this, "Le nom est obligatoire."); return; }
        Fournisseur f = new Fournisseur(isNew ? 0 : selectedId, tfNom.getText().trim(), tfEmail.getText().trim(),
                tfTel.getText().trim(), tfAdresse.getText().trim());
        try {
            if (isNew) dao.insert(f); else dao.update(f);
            refresh();
        } catch (SQLException e) { UI.error(this, e); }
    }

    private void delete() {
        if (selectedId == null) { UI.warn(this, "Sélectionnez d'abord un fournisseur dans le tableau."); return; }
        if (!UI.confirm(this, "Supprimer ce fournisseur ?")) return;
        try { dao.delete(selectedId); refresh(); } catch (SQLException e) { UI.error(this, e); }
    }
}
