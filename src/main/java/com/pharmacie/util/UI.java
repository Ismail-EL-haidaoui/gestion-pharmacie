package com.pharmacie.util;

import java.awt.Component;
import java.awt.Color;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.Image;
import java.awt.Insets;
import java.io.IOException;
import java.io.InputStream;
import java.sql.SQLIntegrityConstraintViolationException;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.JTextField;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.DefaultTableModel;
import javax.swing.plaf.basic.BasicButtonUI;

/** Petites méthodes utilitaires pour l'interface Swing. */
public class UI {
    public static final Color INK = new Color(35, 32, 29);
    public static final Color MINT = new Color(19, 226, 178);
    public static final Color MINT_PALE = new Color(226, 250, 243);
    public static final Color CANVAS = new Color(250, 248, 246);
    public static final Color LINE = new Color(229, 225, 221);
    private static final Color BUTTON_GREEN = new Color(25, 132, 87);
    private static final Color BUTTON_GREEN_HOVER = new Color(18, 108, 70);
    private static final String NAVIGATION_BUTTON = "pharmacie.navigationButton";
    private static final String BUTTON_NORMAL_BACKGROUND = "pharmacie.buttonNormalBackground";
    private static final String BUTTON_HOVER_BACKGROUND = "pharmacie.buttonHoverBackground";
    private static final String BUTTON_PRESSED_BACKGROUND = "pharmacie.buttonPressedBackground";
    private static final String BUTTON_BORDER_COLOR = "pharmacie.buttonBorderColor";
    private static final String BUTTON_VERTICAL_PADDING = "pharmacie.buttonVerticalPadding";
    private static final String BUTTON_HORIZONTAL_PADDING = "pharmacie.buttonHorizontalPadding";
    private static final String BUTTON_BASE_FONT = "pharmacie.buttonBaseFont";
    private static final String NAVIGATION_PREFERRED_SIZE = "pharmacie.navigationPreferredSize";
    private static final String BUTTON_EFFECT_INSTALLED = "pharmacie.buttonEffectInstalled";
    private static final String BUTTON_UI_INSTALLED = "pharmacie.buttonUiInstalled";

    private UI() { }

    public static void installTheme() {
        Font base = new Font("Segoe UI", Font.PLAIN, 14);
        UIManager.put("Panel.background", CANVAS);
        UIManager.put("OptionPane.background", CANVAS);
        UIManager.put("Label.foreground", INK);
        UIManager.put("Label.font", base);
        UIManager.put("Button.font", base.deriveFont(Font.BOLD));
        UIManager.put("TextField.font", base);
        UIManager.put("PasswordField.font", base);
        UIManager.put("ComboBox.font", base);
        UIManager.put("Table.font", base);
        UIManager.put("Table.background", Color.WHITE);
        UIManager.put("Table.foreground", INK);
        UIManager.put("Table.selectionBackground", MINT_PALE);
        UIManager.put("Table.selectionForeground", INK);
        UIManager.put("Table.gridColor", LINE);
        UIManager.put("TableHeader.background", Color.WHITE);
        UIManager.put("TableHeader.foreground", INK);
        UIManager.put("TableHeader.font", base.deriveFont(Font.BOLD));
        UIManager.put("TabbedPane.selected", Color.WHITE);
        UIManager.put("TabbedPane.font", base.deriveFont(Font.BOLD));
        UIManager.put("Menu.font", base);
        UIManager.put("MenuItem.font", base);
    }

    public static Image loadImage(String resourceName) {
        try (InputStream stream = UI.class.getResourceAsStream("/" + resourceName)) {
            if (stream == null) {
                throw new IllegalStateException("Ressource image introuvable : " + resourceName);
            }
            Image image = ImageIO.read(stream);
            if (image == null) {
                throw new IllegalStateException("Format d'image non pris en charge : " + resourceName);
            }
            return image;
        } catch (IOException e) {
            throw new IllegalStateException("Impossible de lire l'image : " + resourceName, e);
        }
    }

    public static ImageIcon imageIcon(String resourceName, int maxWidth, int maxHeight) {
        Image image = loadImage(resourceName);
        double scale = Math.min(maxWidth / (double) image.getWidth(null), maxHeight / (double) image.getHeight(null));
        int width = Math.max(1, (int) Math.round(image.getWidth(null) * scale));
        int height = Math.max(1, (int) Math.round(image.getHeight(null) * scale));
        return new ImageIcon(image.getScaledInstance(width, height, Image.SCALE_SMOOTH));
    }

    public static void styleTree(Component component) {
        if (component instanceof JTable table) {
            table.setRowHeight(30);
            table.setShowGrid(true);
            table.setIntercellSpacing(new java.awt.Dimension(1, 1));
            table.setFillsViewportHeight(true);
            table.setOpaque(false);
            JTableHeader header = table.getTableHeader();
            header.setReorderingAllowed(false);
            header.setBackground(Color.WHITE);
            header.setForeground(INK);
            header.setPreferredSize(new java.awt.Dimension(header.getPreferredSize().width, 34));
            DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer() {
                @Override
                public Component getTableCellRendererComponent(
                        JTable table, Object value, boolean selected, boolean focused, int row, int column) {
                    super.getTableCellRendererComponent(table, value, false, false, row, column);
                    setOpaque(true);
                    setHorizontalAlignment(SwingConstants.LEFT);
                    setBackground(Color.WHITE);
                    setForeground(INK);
                    setFont(table.getTableHeader().getFont().deriveFont(Font.BOLD, 13f));
                    setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createMatteBorder(0, 0, 1, 1, LINE),
                            BorderFactory.createEmptyBorder(0, 10, 0, 10)));
                    return this;
                }
            };
            header.setDefaultRenderer(headerRenderer);
        } else if (component instanceof JButton button) {
            if (!Boolean.TRUE.equals(button.getClientProperty(NAVIGATION_BUTTON))) {
                styleButton(button);
            }
        } else if (component instanceof JTextField field) {
            styleInput(field);
        } else if (component instanceof JComboBox<?> combo) {
            combo.setBackground(Color.WHITE);
            combo.setForeground(INK);
            combo.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(LINE), BorderFactory.createEmptyBorder(3, 6, 3, 6)));
        } else if (component instanceof JSpinner spinner) {
            spinner.setBorder(BorderFactory.createLineBorder(LINE));
        } else if (component instanceof JScrollPane scroll) {
            if (scroll.getBorder() instanceof TitledBorder titled) {
                titled.setTitleColor(INK);
                titled.setTitleFont(titled.getTitleFont().deriveFont(Font.BOLD, 13f));
            } else {
                scroll.setBorder(BorderFactory.createLineBorder(LINE));
            }
            scroll.getViewport().setBackground(Color.WHITE);
            scroll.setOpaque(false);
            scroll.getViewport().setOpaque(false);
        } else if (component instanceof JPanel panel && panel.getBorder() instanceof TitledBorder titled) {
            panel.setBackground(Color.WHITE);
            panel.setOpaque(true);
            titled.setTitleColor(INK);
            titled.setTitleFont(titled.getTitleFont().deriveFont(Font.BOLD, 13f));
        } else if (component instanceof JPanel panel && CANVAS.equals(panel.getBackground())) {
            panel.setOpaque(false);
        }

        if (component instanceof Container container) {
            for (Component child : container.getComponents()) {
                styleTree(child);
            }
        }
    }

    public static void styleNavigationButton(JButton button, boolean selected) {
        button.putClientProperty(NAVIGATION_BUTTON, Boolean.TRUE);
        Color normal = selected ? MINT_PALE : new Color(246, 249, 247);
        Color hover = selected ? new Color(207, 240, 224) : MINT_PALE;
        configureButton(button, normal, hover, new Color(188, 229, 207), INK,
                selected ? BUTTON_GREEN : LINE, 8, 14);
        if (button.getClientProperty(NAVIGATION_PREFERRED_SIZE) == null) {
            Dimension preferred = button.getPreferredSize();
            Dimension reserved = new Dimension(preferred.width + 16, preferred.height + 6);
            button.putClientProperty(NAVIGATION_PREFERRED_SIZE, reserved);
            button.setPreferredSize(reserved);
        }
    }

    private static void styleButton(JButton button) {
        String text = button.getText() == null ? "" : button.getText().toLowerCase();
        boolean destructive = text.contains("supprimer") || text.contains("retirer");
        boolean primary = text.contains("ajouter") || text.contains("enregistrer")
                || text.contains("rechercher") || text.contains("connecter");
        if (destructive) {
            configureButton(button, new Color(255, 235, 232), new Color(255, 218, 213),
                    new Color(246, 198, 191), new Color(166, 49, 39),
                    new Color(245, 204, 198), 7, 12);
        } else if (primary) {
            configureButton(button, BUTTON_GREEN, BUTTON_GREEN_HOVER, new Color(14, 88, 59),
                    Color.WHITE, null, 8, 15);
        } else {
            configureButton(button, Color.WHITE, MINT_PALE, new Color(211, 240, 228),
                    INK, LINE, 7, 12);
        }
    }

    private static void configureButton(JButton button, Color normalBackground, Color hoverBackground,
            Color pressedBackground, Color foreground, Color borderColor, int verticalPadding, int horizontalPadding) {
        if (!Boolean.TRUE.equals(button.getClientProperty(BUTTON_UI_INSTALLED))) {
            button.setUI(new BasicButtonUI());
            button.putClientProperty(BUTTON_UI_INSTALLED, Boolean.TRUE);
        }
        Font baseFont = button.getFont().deriveFont(Font.BOLD, 13f);
        button.putClientProperty(BUTTON_BASE_FONT, baseFont);
        button.setFont(baseFont);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setForeground(foreground);
        button.putClientProperty(BUTTON_NORMAL_BACKGROUND, normalBackground);
        button.putClientProperty(BUTTON_HOVER_BACKGROUND, hoverBackground);
        button.putClientProperty(BUTTON_PRESSED_BACKGROUND, pressedBackground);
        button.putClientProperty(BUTTON_BORDER_COLOR, borderColor);
        button.putClientProperty(BUTTON_VERTICAL_PADDING, verticalPadding);
        button.putClientProperty(BUTTON_HORIZONTAL_PADDING, horizontalPadding);
        applyButtonState(button, 0, normalBackground);
        if (!Boolean.TRUE.equals(button.getClientProperty(BUTTON_EFFECT_INSTALLED))) {
            button.putClientProperty(BUTTON_EFFECT_INSTALLED, Boolean.TRUE);
            button.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent event) {
                    if (button.isEnabled()) {
                        scaleNavigationText(button, 1.10f);
                        applyButtonState(button, -2, (Color) button.getClientProperty(BUTTON_HOVER_BACKGROUND));
                    }
                }

                @Override
                public void mouseExited(MouseEvent event) {
                    scaleNavigationText(button, 1f);
                    applyButtonState(button, 0, (Color) button.getClientProperty(BUTTON_NORMAL_BACKGROUND));
                }

                @Override
                public void mousePressed(MouseEvent event) {
                    if (button.isEnabled()) {
                        scaleNavigationText(button, 0.97f);
                        applyButtonState(button, 2, (Color) button.getClientProperty(BUTTON_PRESSED_BACKGROUND));
                    }
                }

                @Override
                public void mouseReleased(MouseEvent event) {
                    boolean inside = button.contains(event.getPoint());
                    Color background = inside
                            ? (Color) button.getClientProperty(BUTTON_HOVER_BACKGROUND)
                            : (Color) button.getClientProperty(BUTTON_NORMAL_BACKGROUND);
                    scaleNavigationText(button, inside ? 1.10f : 1f);
                    applyButtonState(button, inside ? -2 : 0, background);
                }
            });
        }
    }

    private static void applyButtonState(JButton button, int verticalOffset, Color background) {
        int verticalPadding = (Integer) button.getClientProperty(BUTTON_VERTICAL_PADDING);
        int horizontalPadding = (Integer) button.getClientProperty(BUTTON_HORIZONTAL_PADDING);
        Color borderColor = (Color) button.getClientProperty(BUTTON_BORDER_COLOR);
        Border padding = BorderFactory.createEmptyBorder(
                verticalPadding + verticalOffset,
                horizontalPadding,
                verticalPadding - verticalOffset,
                horizontalPadding);
        button.setBorder(borderColor == null ? padding
                : BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(borderColor), padding));
        button.setBackground(background);
    }

    private static void scaleNavigationText(JButton button, float scale) {
        if (!Boolean.TRUE.equals(button.getClientProperty(NAVIGATION_BUTTON))) {
            return;
        }
        Font baseFont = (Font) button.getClientProperty(BUTTON_BASE_FONT);
        button.setFont(baseFont.deriveFont(baseFont.getSize2D() * scale));
    }

    private static void styleInput(JTextField field) {
        Border border = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LINE),
                BorderFactory.createEmptyBorder(7, 9, 7, 9));
        field.setBackground(Color.WHITE);
        field.setForeground(INK);
        field.setCaretColor(INK);
        field.setBorder(border);
    }

    public static DefaultTableModel model(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    }

    public static void addRow(JPanel p, int y, String label, JComponent field) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0; g.gridy = y; g.anchor = GridBagConstraints.WEST; g.insets = new Insets(3, 5, 3, 5);
        p.add(new JLabel(label), g);
        g.gridx = 1; g.fill = GridBagConstraints.HORIZONTAL; g.weightx = 1;
        p.add(field, g);
    }

    public static void error(Component parent, Exception e) {
        String msg = e.getMessage();
        if (e instanceof SQLIntegrityConstraintViolationException) {
            msg = "Opération impossible : cet élément est utilisé ailleurs (ventes, approvisionnements...) ou en doublon.";
        }
        JOptionPane.showMessageDialog(parent, msg, "Erreur", JOptionPane.ERROR_MESSAGE);
    }

    public static void warn(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "Attention", JOptionPane.WARNING_MESSAGE);
    }

    public static void info(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "Information", JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean confirm(Component parent, String msg) {
        return JOptionPane.showConfirmDialog(parent, msg, "Confirmation", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    public static String fmt(double d) { return String.format("%.2f DH", d); }
}
