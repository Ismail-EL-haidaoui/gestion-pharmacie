package com.pharmacie.ui;

import com.pharmacie.dao.UtilisateurDAO;
import com.pharmacie.model.Utilisateur;
import com.pharmacie.util.Session;
import com.pharmacie.util.UI;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

public class LoginFrame extends JFrame {
    private final JTextField tfLogin = new JTextField(16);
    private final JPasswordField pfPassword = new JPasswordField(16);

    public LoginFrame() {
        super("Gestion de pharmacie - Connexion");
        JPanel content = new JPanel(new BorderLayout(0, 0));
        content.setBackground(Color.WHITE);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 3, 0, UI.MINT),
                BorderFactory.createEmptyBorder(8, 24, 8, 24)));
        JPanel brand = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        brand.setOpaque(false);
        brand.add(new JLabel(UI.imageIcon("logo.png", 48, 48)));
        JPanel brandText = new JPanel();
        brandText.setLayout(new BoxLayout(brandText, BoxLayout.Y_AXIS));
        brandText.setOpaque(false);
        JLabel brandName = new JLabel("PHARMACIE");
        brandName.setFont(brandName.getFont().deriveFont(Font.BOLD, 17f));
        brandName.setForeground(UI.INK);
        brandText.add(brandName);
        brand.add(brandText);
        JLabel secure = new JLabel("ESPACE DE GESTION");
        secure.setForeground(new Color(68, 112, 98));
        secure.setFont(secure.getFont().deriveFont(Font.BOLD, 11f));
        header.add(brand, BorderLayout.WEST);
        header.add(secure, BorderLayout.EAST);

        JPanel body = new JPanel(new java.awt.GridLayout(1, 2, 0, 0));
        body.setBackground(Color.WHITE);
        JPanel formSide = new JPanel(new BorderLayout(0, 18));
        formSide.setBackground(Color.WHITE);
        formSide.setBorder(BorderFactory.createEmptyBorder(38, 42, 32, 38));
        JLabel title = new JLabel("Bienvenue", SwingConstants.LEFT);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 29f));
        JLabel subtitle = new JLabel("Connectez-vous à votre espace pharmacie");
        subtitle.setForeground(new Color(116, 111, 106));
        JPanel heading = new JPanel(new BorderLayout(0, 7));
        heading.setBackground(Color.WHITE);
        heading.add(title, BorderLayout.NORTH);
        heading.add(subtitle, BorderLayout.CENTER);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        UI.addRow(form, 0, "Login :", tfLogin);
        UI.addRow(form, 1, "Mot de passe :", pfPassword);

        JButton btn = new JButton("Se connecter");
        btn.setPreferredSize(new Dimension(190, 42));
        btn.addActionListener(e -> login());
        pfPassword.addActionListener(e -> login());
        getRootPane().setDefaultButton(btn);
        JPanel south = new JPanel(new BorderLayout(0, 12));
        south.setBackground(Color.WHITE);
        south.setBorder(BorderFactory.createEmptyBorder(10, 5, 0, 5));
        JPanel action = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        action.setOpaque(false);
        action.add(btn);
        south.add(action, BorderLayout.NORTH);
        JLabel note = new JLabel("Une gestion plus simple, au quotidien.");
        note.setForeground(new Color(116, 111, 106));
        note.setFont(note.getFont().deriveFont(12f));
        south.add(note, BorderLayout.SOUTH);

        formSide.add(heading, BorderLayout.NORTH);
        formSide.add(form, BorderLayout.CENTER);
        formSide.add(south, BorderLayout.SOUTH);

        ImagePanel hero = new ImagePanel(UI.loadImage("login-pharmacist.jpg"));
        hero.setPreferredSize(new Dimension(420, 400));

        body.add(formSide);
        body.add(hero);
        content.add(header, BorderLayout.NORTH);
        content.add(body, BorderLayout.CENTER);
        setContentPane(content);
        UI.styleTree(content);
        setMinimumSize(new Dimension(780, 520));
        setSize(900, 570);
        setResizable(false);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }

    private static final class ImagePanel extends JPanel {
        private final Image image;

        private ImagePanel(Image image) {
            this.image = image;
            setLayout(new BorderLayout());
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            double scale = Math.max(getWidth() / (double) image.getWidth(null),
                    getHeight() / (double) image.getHeight(null));
            int width = (int) Math.round(image.getWidth(null) * scale);
            int height = (int) Math.round(image.getHeight(null) * scale);
            g.drawImage(image, (getWidth() - width) / 2, (getHeight() - height) / 2, width, height, this);
            g.dispose();
        }
    }

    private void login() {
        String login = tfLogin.getText().trim();
        String pwd = new String(pfPassword.getPassword());
        if (login.isEmpty() || pwd.isEmpty()) {
            UI.warn(this, "Veuillez saisir votre login et votre mot de passe.");
            return;
        }
        try {
            Utilisateur u = new UtilisateurDAO().authenticate(login, pwd);
            if (u == null) {
                UI.warn(this, "Login ou mot de passe incorrect.");
                pfPassword.setText("");
                return;
            }
            Session.set(u);
            new MainFrame().setVisible(true);
            dispose();
        } catch (SQLException ex) {
            UI.error(this, new Exception("Connexion à la base impossible : " + ex.getMessage()));
        }
    }
}
