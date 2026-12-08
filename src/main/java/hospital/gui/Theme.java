package hospital.gui;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.Arrays;
import java.util.List;

/**
 * The whole look of the application in one place: colours, fonts and component factories.
 *
 * <p>A screen never hard codes a colour or a font, it asks this class.</p>
 */
public final class Theme {

    // ---------------------------------------------------------------- colours
    public static final Color BG_DARK = new Color(10, 10, 20);
    public static final Color BG_SIDEBAR = new Color(16, 18, 32);
    public static final Color BG_CARD = new Color(22, 27, 48);
    public static final Color BG_HOVER = new Color(35, 42, 72);
    public static final Color BG_INPUT = new Color(14, 16, 30);
    public static final Color BORDER = new Color(40, 48, 80);
    public static final Color BORDER_FOCUS = new Color(99, 140, 255);

    public static final Color BLUE = new Color(88, 130, 255);
    public static final Color BLUE_DIM = new Color(40, 60, 140);
    public static final Color CYAN = new Color(56, 200, 220);
    public static final Color GREEN = new Color(60, 210, 140);
    public static final Color RED = new Color(240, 85, 95);
    public static final Color ORANGE = new Color(250, 165, 50);

    public static final Color TEXT_WHITE = new Color(230, 235, 245);
    public static final Color TEXT_LIGHT = new Color(180, 190, 210);
    public static final Color TEXT_DIM = new Color(120, 130, 155);

    // ------------------------------------------------------------------ fonts
    /** First installed family of the preferred list, so the app looks right on every OS. */
    public static final String UI_FAMILY = firstAvailable(
            "Segoe UI", "Inter", "Noto Sans", "DejaVu Sans", "Liberation Sans", "Arial");

    public static final Font FONT_TITLE = new Font(UI_FAMILY, Font.BOLD, 24);
    public static final Font FONT_H2 = new Font(UI_FAMILY, Font.BOLD, 17);
    public static final Font FONT_BODY = new Font(UI_FAMILY, Font.PLAIN, 14);
    public static final Font FONT_SMALL = new Font(UI_FAMILY, Font.PLAIN, 12);
    public static final Font FONT_TINY = new Font(UI_FAMILY, Font.PLAIN, 11);
    public static final Font FONT_BTN = new Font(UI_FAMILY, Font.BOLD, 13);
    public static final Font FONT_MONO = new Font(Font.MONOSPACED, Font.PLAIN, 13);

    private Theme() {
    }

    private static String firstAvailable(String... families) {
        List<String> installed;
        try {
            installed = Arrays.asList(GraphicsEnvironment.getLocalGraphicsEnvironment()
                    .getAvailableFontFamilyNames());
        } catch (RuntimeException ex) {
            return Font.SANS_SERIF;
        }
        for (String family : families) {
            if (installed.contains(family)) {
                return family;
            }
        }
        return Font.SANS_SERIF;
    }

    // -------------------------------------------------------------- factories

    /** A gradient background panel. */
    public static JPanel gradientPanel(Color from, Color to) {
        return new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, from, getWidth(), getHeight(), to));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
    }

    /** The MedCore mark: a rounded tile with a medical cross. */
    public static JComponent logo(int size) {
        JComponent mark = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();
                g2.setPaint(new GradientPaint(0, 0, BLUE, w, h, CYAN));
                g2.fill(new RoundRectangle2D.Float(0, 0, w, h, w * 0.3f, h * 0.3f));
                int bar = Math.max(2, Math.round(w * 0.16f));
                int arm = Math.round(w * 0.52f);
                int x = (w - bar) / 2;
                int y = (h - arm) / 2;
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(x, y, bar, arm, bar, bar);
                g2.fillRoundRect((w - arm) / 2, (h - bar) / 2, arm, bar, bar, bar);
                g2.dispose();
            }
        };
        mark.setPreferredSize(new Dimension(size, size));
        mark.setMinimumSize(new Dimension(size, size));
        mark.setMaximumSize(new Dimension(size, size));
        mark.setOpaque(false);
        return mark;
    }

    /** A filled rounded button with a hover highlight. */
    public static JButton makeButton(String text, Color background) {
        JButton button = new JButton(text) {
            private float hoverAlpha;

            {
                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        hoverAlpha = 0.15f;
                        repaint();
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        hoverAlpha = 0f;
                        repaint();
                    }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(background);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
                if (hoverAlpha > 0) {
                    g2.setColor(new Color(255, 255, 255, (int) (hoverAlpha * 255)));
                    g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
                }
                g2.setFont(FONT_BTN);
                g2.setColor(Color.WHITE);
                FontMetrics metrics = g2.getFontMetrics();
                String label = getText() == null ? "" : getText();
                g2.drawString(label, (getWidth() - metrics.stringWidth(label)) / 2,
                        (getHeight() + metrics.getAscent() - metrics.getDescent()) / 2);
                g2.dispose();
            }
        };
        button.setPreferredSize(new Dimension(200, 38));
        button.setMaximumSize(new Dimension(320, 38));
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    /** A text field with a focus border and a placeholder. */
    public static JTextField makeField(String placeholder) {
        JTextField field = new JTextField() {
            {
                addFocusListener(new FocusAdapter() {
                    @Override
                    public void focusGained(FocusEvent e) {
                        setBorder(makeBorder(BORDER_FOCUS));
                        repaint();
                    }

                    @Override
                    public void focusLost(FocusEvent e) {
                        setBorder(makeBorder(BORDER));
                        repaint();
                    }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty() && !isFocusOwner()) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(TEXT_DIM);
                    g2.setFont(FONT_BODY);
                    g2.drawString(placeholder, getInsets().left + 2, getHeight() / 2 + 5);
                    g2.dispose();
                }
            }
        };
        styleInput(field);
        return field;
    }

    /** A password field with a focus border and a placeholder. */
    public static JPasswordField makePassField(String placeholder) {
        JPasswordField field = new JPasswordField() {
            {
                addFocusListener(new FocusAdapter() {
                    @Override
                    public void focusGained(FocusEvent e) {
                        setBorder(makeBorder(BORDER_FOCUS));
                        repaint();
                    }

                    @Override
                    public void focusLost(FocusEvent e) {
                        setBorder(makeBorder(BORDER));
                        repaint();
                    }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getPassword().length == 0 && !isFocusOwner()) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(TEXT_DIM);
                    g2.setFont(FONT_BODY);
                    g2.drawString(placeholder, getInsets().left + 2, getHeight() / 2 + 5);
                    g2.dispose();
                }
            }
        };
        styleInput(field);
        return field;
    }

    private static void styleInput(JTextField field) {
        field.setFont(FONT_BODY);
        field.setForeground(TEXT_WHITE);
        field.setBackground(BG_INPUT);
        field.setCaretColor(BLUE);
        field.setBorder(makeBorder(BORDER));
        field.setPreferredSize(new Dimension(300, 40));
        field.setMaximumSize(new Dimension(320, 40));
    }

    private static Border makeBorder(Color color) {
        return BorderFactory.createCompoundBorder(
                new LineBorder(color, 1, true), new EmptyBorder(8, 12, 8, 12));
    }

    public static JLabel label(String text, Font font, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        label.setForeground(color);
        return label;
    }

    /** A rounded card panel with a soft shadow. */
    public static JPanel card() {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0, 0, 0, 40));
                g2.fill(new RoundRectangle2D.Float(3, 3, getWidth() - 3, getHeight() - 3, 14, 14));
                g2.setColor(BG_CARD);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 3, getHeight() - 3, 14, 14));
                g2.dispose();
            }
        };
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(20, 22, 20, 22));
        return panel;
    }

    /** A small card showing one number with a coloured accent line. */
    public static JPanel statCard(String title, String value, Color accent) {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0, 0, 0, 30));
                g2.fill(new RoundRectangle2D.Float(2, 2, getWidth() - 2, getHeight() - 2, 12, 12));
                g2.setColor(BG_CARD);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 2, getHeight() - 2, 12, 12));
                g2.setColor(accent);
                g2.fillRoundRect(0, 0, getWidth() - 2, 3, 3, 3);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(18, 20, 16, 20));
        card.setPreferredSize(new Dimension(160, 90));
        card.add(label(title, FONT_TINY, TEXT_DIM));
        card.add(Box.createVerticalStrut(6));
        card.add(label(value, new Font(UI_FAMILY, Font.BOLD, 22), accent));
        return card;
    }

    /** A sidebar button that can show itself as the open page. */
    public static JButton sidebarBtn(String text) {
        JButton button = new JButton(text) {
            private boolean hover;
            private boolean active;

            {
                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        hover = true;
                        repaint();
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        hover = false;
                        repaint();
                    }
                });
            }

            @Override
            public void setSelected(boolean selected) {
                active = selected;
                repaint();
            }

            @Override
            public boolean isSelected() {
                return active;
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (active) {
                    g2.setColor(BLUE_DIM);
                    g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 8, 8));
                    g2.setColor(BLUE);
                    g2.fillRoundRect(0, 4, 3, getHeight() - 8, 3, 3);
                } else if (hover) {
                    g2.setColor(BG_HOVER);
                    g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 8, 8));
                }
                g2.setFont(FONT_BODY);
                g2.setColor(active ? TEXT_WHITE : TEXT_LIGHT);
                FontMetrics metrics = g2.getFontMetrics();
                g2.drawString(getText(), 18, (getHeight() + metrics.getAscent() - metrics.getDescent()) / 2);
                g2.dispose();
            }
        };
        button.setPreferredSize(new Dimension(196, 38));
        button.setMaximumSize(new Dimension(196, 38));
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    /** A read-only dark text area. */
    public static JTextArea makeTextArea() {
        JTextArea area = new JTextArea();
        area.setFont(FONT_MONO);
        area.setForeground(TEXT_WHITE);
        area.setBackground(BG_INPUT);
        area.setCaretColor(BLUE);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(new EmptyBorder(14, 16, 14, 16));
        return area;
    }

    /** A dark combo box. */
    public static <T> JComboBox<T> makeComboBox(T[] items) {
        JComboBox<T> box = new JComboBox<>(items);
        box.setFont(FONT_BODY);
        box.setBackground(BG_INPUT);
        box.setForeground(TEXT_WHITE);
        box.setMaximumSize(new Dimension(320, 38));
        box.setBorder(new LineBorder(BORDER, 1, true));
        box.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean selected, boolean focused) {
                super.getListCellRendererComponent(list, value, index, selected, focused);
                setBackground(selected ? BLUE_DIM : BG_CARD);
                setForeground(TEXT_WHITE);
                setFont(FONT_BODY);
                setBorder(new EmptyBorder(5, 10, 5, 10));
                return this;
            }
        });
        return box;
    }

    /** A scroll pane with a slim dark scrollbar. */
    public static JScrollPane darkScroll(Component view) {
        JScrollPane pane = new JScrollPane(view);
        pane.setBorder(null);
        pane.getViewport().setBackground(BG_INPUT);
        pane.getVerticalScrollBar().setBackground(BG_SIDEBAR);
        pane.getVerticalScrollBar().setUI(new javax.swing.plaf.basic.BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                thumbColor = BORDER;
                trackColor = BG_SIDEBAR;
            }

            @Override
            protected JButton createDecreaseButton(int orientation) {
                return zeroButton();
            }

            @Override
            protected JButton createIncreaseButton(int orientation) {
                return zeroButton();
            }

            private JButton zeroButton() {
                JButton button = new JButton();
                button.setPreferredSize(new Dimension(0, 0));
                return button;
            }
        });
        return pane;
    }

    /** A "key: value" row. */
    public static JPanel infoRow(String key, String value, Color valueColor) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 2));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(500, 24));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.add(label(key + ":  ", FONT_SMALL, TEXT_DIM));
        row.add(label(value, FONT_BODY, valueColor));
        return row;
    }

    public static JSeparator divider() {
        JSeparator separator = new JSeparator();
        separator.setForeground(BORDER);
        separator.setBackground(BG_DARK);
        separator.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        return separator;
    }
}
