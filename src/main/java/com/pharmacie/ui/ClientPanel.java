package com.pharmacie.ui;

import com.pharmacie.dao.ClientDAO;
import com.pharmacie.model.Client;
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

public class ClientPanel extends JPanel implements Refreshable {
    private final ClientDAO dao = new ClientDAO();
    private final DefaultTableModel model = UI.model("ID", "Nom", "Prénom", "Téléphone", "Adresse");
    private final JTable table = new JTable(model);
    private List<Client> data = new ArrayList<>();
    private final JTextField tfSearch = new JTextField(20);
    private final JTextField tfNom = new JTextField(18), tfPrenom = new JTextField(18),
            tfTel = new JTextField(18), tfAdresse = new JTextField(18);
    private Integer selectedId = null;

    public ClientPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btSearch = new JButton("Rechercher"), btAll = new JButton("Afficher tout");
        top.add(new JLabel("Nom, prénom ou téléphone :"));
        top.add(tfSearch); top.add(btSearch); top.add(btAll);
        add(top, BorderLayout.NORTH);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) fillForm(); });
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Client"));
        UI.addRow(form, 0, "Nom :", tfNom);
        UI.addRow(form, 1, "Prénom :", tfPrenom);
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

    private void load(List<Client> list) {
        data = list;
        model.setRowCount(0);
        for (Client c : list) model.addRow(new Object[]{c.id(), c.nom(), c.prenom(), c.telephone(), c.adresse()});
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
        Client c = data.get(r);
        selectedId = c.id();
        tfNom.setText(c.nom()); tfPrenom.setText(c.prenom());
        tfTel.setText(c.telephone() == null ? "" : c.telephone());
        tfAdresse.setText(c.adresse() == null ? "" : c.adresse());
    }

    private void clearForm() {
        selectedId = null;
        tfNom.setText(""); tfPrenom.setText(""); tfTel.setText(""); tfAdresse.setText("");
        table.clearSelection();
    }

    private void save(boolean isNew) {
        if (!isNew && selectedId == null) { UI.warn(this, "Sélectionnez d'abord un client dans le tableau."); return; }
        if (tfNom.getText().trim().isEmpty() || tfPrenom.getText().trim().isEmpty()) {
            UI.warn(this, "Le nom et le prénom sont obligatoires.");
            return;
        }
        Client c = new Client(isNew ? 0 : selectedId, tfNom.getText().trim(), tfPrenom.getText().trim(),
                tfTel.getText().trim(), tfAdresse.getText().trim());
        try {
            if (isNew) dao.insert(c); else dao.update(c);
            refresh();
        } catch (SQLException e) { UI.error(this, e); }
    }

    private void delete() {
        if (selectedId == null) { UI.warn(this, "Sélectionnez d'abord un client dans le tableau."); return; }
        if (!UI.confirm(this, "Supprimer ce client ?")) return;
        try { dao.delete(selectedId); refresh(); } catch (SQLException e) { UI.error(this, e); }
    }
}
