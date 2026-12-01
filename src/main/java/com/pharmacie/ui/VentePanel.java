package com.pharmacie.ui;

import com.pharmacie.dao.ClientDAO;
import com.pharmacie.dao.MedicamentDAO;
import com.pharmacie.dao.VenteDAO;
import com.pharmacie.model.Client;
import com.pharmacie.model.Ligne;
import com.pharmacie.model.Medicament;
import com.pharmacie.model.Vente;
import com.pharmacie.util.Session;
import com.pharmacie.util.UI;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;

public class VentePanel extends JPanel implements Refreshable {
    private final VenteDAO venteDao = new VenteDAO();

    // --- Nouvelle vente ---
    private final JComboBox<Client> cbClient = new JComboBox<>();
    private final JComboBox<Medicament> cbMed = new JComboBox<>();
    private final JSpinner spQte = new JSpinner(new SpinnerNumberModel(1, 1, 10000, 1));
    private final DefaultTableModel cartModel = UI.model("Médicament", "Quantité", "Prix unitaire", "Total");
    private final JTable cartTable = new JTable(cartModel);
    private final List<Ligne> cart = new ArrayList<>();
    private final JLabel lbTotal = new JLabel("Total : 0.00 DH");

    // --- Historique ---
    private final DefaultTableModel histModel = UI.model("N°", "Date", "Client", "Vendeur", "Montant");
    private final JTable histTable = new JTable(histModel);
    private List<Vente> ventes = new ArrayList<>();

    public VentePanel() {
        setLayout(new BorderLayout());
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Nouvelle vente", buildNewSale());
        tabs.addTab("Historique des ventes", buildHistory());
        add(tabs);
        UI.styleTree(this);
    }

    private JPanel buildNewSale() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btAdd = new JButton("Ajouter au panier");
        cbClient.setPreferredSize(new Dimension(180, 26));
        cbMed.setPreferredSize(new Dimension(260, 26));
        top.add(new JLabel("Client :")); top.add(cbClient);
        top.add(new JLabel("Médicament :")); top.add(cbMed);
        top.add(new JLabel("Quantité :")); top.add(spQte);
        top.add(btAdd);
        p.add(top, BorderLayout.NORTH);

        cartTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        p.add(new JScrollPane(cartTable), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btRemove = new JButton("Retirer la ligne");
        JButton btCancel = new JButton("Vider le panier");
        JButton btSave = new JButton("Enregistrer la vente");
        lbTotal.setFont(lbTotal.getFont().deriveFont(java.awt.Font.BOLD, 16f));
        bottom.add(lbTotal); bottom.add(btRemove); bottom.add(btCancel); bottom.add(btSave);
        p.add(bottom, BorderLayout.SOUTH);

        btAdd.addActionListener(e -> addToCart());
        btRemove.addActionListener(e -> removeLine());
        btCancel.addActionListener(e -> clearCart());
        btSave.addActionListener(e -> saveSale());
        return p;
    }

    private JPanel buildHistory() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        histTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        p.add(new JScrollPane(histTable), BorderLayout.CENTER);
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btDetail = new JButton("Afficher le détail");
        bottom.add(btDetail);
        p.add(bottom, BorderLayout.SOUTH);
        btDetail.addActionListener(e -> showDetail());
        return p;
    }

    @Override
    public void refresh() {
        try {
            cbClient.removeAllItems();
            for (Client c : new ClientDAO().findAll()) cbClient.addItem(c);
            cbMed.removeAllItems();
            for (Medicament m : new MedicamentDAO().findAll()) cbMed.addItem(m);
            ventes = venteDao.findAll();
            histModel.setRowCount(0);
            for (Vente v : ventes) {
                histModel.addRow(new Object[]{v.id(), v.date(), v.client(), v.vendeur(), UI.fmt(v.montant())});
            }
        } catch (SQLException e) {
            UI.error(this, e);
        }
    }

    private void addToCart() {
        Medicament m = (Medicament) cbMed.getSelectedItem();
        if (m == null) { UI.warn(this, "Aucun médicament disponible."); return; }
        int qte = (Integer) spQte.getValue();
        int dejaDansPanier = 0;
        int index = -1;
        for (int i = 0; i < cart.size(); i++) {
            if (cart.get(i).idMedicament() == m.id()) { dejaDansPanier = cart.get(i).quantite(); index = i; }
        }
        if (dejaDansPanier + qte > m.stock()) {
            UI.warn(this, "Stock insuffisant : " + m.stock() + " unité(s) disponible(s) pour " + m.nom() + ".");
            return;
        }
        Ligne l = new Ligne(m.id(), m.nom(), dejaDansPanier + qte, m.prix());
        if (index >= 0) cart.set(index, l); else cart.add(l);
        spQte.setValue(1);
        updateCart();
    }

    private void removeLine() {
        int r = cartTable.getSelectedRow();
        if (r < 0) { UI.warn(this, "Sélectionnez une ligne du panier."); return; }
        cart.remove(r);
        updateCart();
    }

    private void clearCart() {
        cart.clear();
        updateCart();
    }

    /** Recalcule automatiquement le montant total. */
    private void updateCart() {
        cartModel.setRowCount(0);
        double total = 0;
        for (Ligne l : cart) {
            cartModel.addRow(new Object[]{l.nom(), l.quantite(), UI.fmt(l.prix()), UI.fmt(l.total())});
            total += l.total();
        }
        lbTotal.setText("Total : " + UI.fmt(total));
    }

    private void saveSale() {
        Client c = (Client) cbClient.getSelectedItem();
        if (c == null) { UI.warn(this, "Sélectionnez un client."); return; }
        if (cart.isEmpty()) { UI.warn(this, "Le panier est vide."); return; }
        try {
            int id = venteDao.create(c.id(), Session.get().id(), new ArrayList<>(cart));
            UI.info(this, "Vente n°" + id + " enregistrée. Le stock a été mis à jour.");
            clearCart();
            refresh();
        } catch (SQLException e) {
            UI.error(this, e);
            refresh(); // le stock a peut-être changé
        }
    }

    private void showDetail() {
        int r = histTable.getSelectedRow();
        if (r < 0) { UI.warn(this, "Sélectionnez une vente dans la liste."); return; }
        Vente v = ventes.get(r);
        try {
            DefaultTableModel m = UI.model("Médicament", "Quantité", "Prix unitaire", "Total");
            for (Ligne l : venteDao.findLignes(v.id())) {
                m.addRow(new Object[]{l.nom(), l.quantite(), UI.fmt(l.prix()), UI.fmt(l.total())});
            }
            JPanel panel = new JPanel(new BorderLayout(5, 5));
            panel.add(new JLabel("<html>Vente n°" + v.id() + " - " + v.date() + "<br>Client : " + v.client()
                    + "<br>Vendeur : " + v.vendeur() + "</html>"), BorderLayout.NORTH);
            JScrollPane sp = new JScrollPane(new JTable(m));
            sp.setPreferredSize(new Dimension(480, 160));
            panel.add(sp, BorderLayout.CENTER);
            panel.add(new JLabel("Montant total : " + UI.fmt(v.montant())), BorderLayout.SOUTH);
            JOptionPane.showMessageDialog(this, panel, "Détail de la vente", JOptionPane.PLAIN_MESSAGE);
        } catch (SQLException e) {
            UI.error(this, e);
        }
    }
}
