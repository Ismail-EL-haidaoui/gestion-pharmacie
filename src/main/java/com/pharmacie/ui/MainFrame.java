package com.pharmacie.ui;

import com.pharmacie.model.Utilisateur;
import com.pharmacie.util.Session;
import com.pharmacie.util.UI;
import java.awt.AlphaComposite;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.KeyStroke;

public class MainFrame extends JFrame {
    private final JTabbedPane tabs = new JTabbedPane();
    private final List<JButton> navigationButtons = new ArrayList<>();

    public MainFrame() {
        Utilisateur u = Session.get();
        setTitle("Gestion de pharmacie - " + u.prenom() + " " + u.nom() + " (" + u.role() + ")");
        setLayout(new BorderLayout());

        Image wallpaper = UI.loadImage("med.jpg");
        tabs.setOpaque(false);
        tabs.setTabLayoutPolicy(JTabbedPane.SCROLL_TAB_LAYOUT);
        addNavigationTab("Tableau de bord", new DashboardPanel(), wallpaper);
        addNavigationTab("Médicaments", new MedicamentPanel(), wallpaper);
        addNavigationTab("Clients", new ClientPanel(), wallpaper);
        addNavigationTab("Fournisseurs", new FournisseurPanel(), wallpaper);
        addNavigationTab("Ventes", new VentePanel(), wallpaper);
        addNavigationTab("Stock", new StockPanel(), wallpaper);
        // Recharge les données à chaque changement d'onglet
        tabs.addChangeListener(e -> {
            if (tabs.getSelectedComponent() instanceof Refreshable r) r.refresh();
            updateNavigationButtons();
        });

        JMenuBar bar = new JMenuBar();
        JMenu menu = new JMenu("Compte");
        JMenuItem logout = new JMenuItem("Déconnexion");
        logout.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_L, KeyEvent.CTRL_DOWN_MASK));
        logout.addActionListener(e -> logout());
        JMenuItem quit = new JMenuItem("Quitter");
        quit.addActionListener(e -> System.exit(0));
        menu.add(logout);
        menu.add(quit);
        bar.add(menu);
        bar.setOpaque(false);
        bar.setBorder(null);

        JPanel header = new JPanel(new BorderLayout(15, 0));
        header.setBackground(java.awt.Color.WHITE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 3, 0, UI.MINT),
                BorderFactory.createEmptyBorder(8, 20, 8, 20)));
        JPanel brand = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        brand.setOpaque(false);
        brand.add(new JLabel(UI.imageIcon("logo.png", 48, 48)));
        JPanel brandText = new JPanel();
        brandText.setLayout(new javax.swing.BoxLayout(brandText, javax.swing.BoxLayout.Y_AXIS));
        brandText.setOpaque(false);
        JLabel brandName = new JLabel("PHARMACIE");
        brandName.setForeground(UI.INK);
        brandName.setFont(brandName.getFont().deriveFont(Font.BOLD, 17f));
        brandText.add(brandName);
        brand.add(brandText);
        JPanel identity = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        identity.setBackground(UI.MINT_PALE);
        identity.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        JLabel user = new JLabel(u.role());
        user.setForeground(UI.INK);
        user.setFont(user.getFont().deriveFont(Font.PLAIN, 13f));
        identity.add(user);
        header.add(brand, BorderLayout.WEST);
        header.add(identity, BorderLayout.EAST);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(java.awt.Color.WHITE);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, UI.LINE),
                BorderFactory.createEmptyBorder(3, 8, 3, 8)));
        footer.add(bar, BorderLayout.WEST);

        add(header, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);
        setMinimumSize(new Dimension(1000, 650));
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        UI.styleTree(getContentPane());
        updateNavigationButtons();
        ((Refreshable) tabs.getComponentAt(0)).refresh();
    }

    private void addNavigationTab(String title, JPanel content, Image wallpaper) {
        int index = tabs.getTabCount();
        tabs.addTab(title, new WallpaperTab(content, wallpaper));
        JButton button = new JButton(title);
        UI.styleNavigationButton(button, false);
        button.addActionListener(e -> tabs.setSelectedIndex(index));
        navigationButtons.add(button);
        tabs.setTabComponentAt(index, button);
    }

    private void updateNavigationButtons() {
        int selected = tabs.getSelectedIndex();
        for (int i = 0; i < navigationButtons.size(); i++) {
            UI.styleNavigationButton(navigationButtons.get(i), i == selected);
        }
    }

    private void logout() {
        if (UI.confirm(this, "Voulez-vous vous déconnecter ?")) {
            Session.clear();
            new LoginFrame().setVisible(true);
            dispose();
        }
    }

    private static final class WallpaperTab extends JPanel implements Refreshable {
        private final JPanel content;
        private final Image image;

        private WallpaperTab(JPanel content, Image image) {
            super(new BorderLayout());
            this.content = content;
            this.image = image;
            setBackground(java.awt.Color.WHITE);
            content.setOpaque(false);
            add(content, BorderLayout.CENTER);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.setComposite(AlphaComposite.SrcOver.derive(0.28f));
            double scale = Math.max(getWidth() / (double) image.getWidth(null),
                    getHeight() / (double) image.getHeight(null));
            int width = (int) Math.round(image.getWidth(null) * scale);
            int height = (int) Math.round(image.getHeight(null) * scale);
            g.drawImage(image, (getWidth() - width) / 2, (getHeight() - height) / 2, width, height, this);
            g.dispose();
        }

        @Override
        public void refresh() {
            if (content instanceof Refreshable refreshable) {
                refreshable.refresh();
            }
        }
    }

}
