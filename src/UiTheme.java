import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;

/**
 * Shared visual language for the DormEase Swing interface.
 * This class only handles presentation. It does not touch application logic.
 */
public final class UiTheme {

    public static final Color NAVY = new Color(15, 35, 64);
    public static final Color NAVY_LIGHT = new Color(30, 58, 95);
    public static final Color TEAL = new Color(13, 148, 136);
    public static final Color TEAL_DARK = new Color(15, 118, 110);
    public static final Color GOLD = new Color(245, 183, 66);
    public static final Color BACKGROUND = new Color(246, 248, 251);
    public static final Color CARD = Color.WHITE;
    public static final Color TEXT = new Color(31, 42, 55);
    public static final Color MUTED = new Color(100, 116, 139);
    public static final Color BORDER = new Color(226, 232, 240);
    public static final Color SUCCESS = new Color(22, 163, 74);
    public static final Color SUCCESS_DARK = new Color(21, 128, 61);
    public static final Color DANGER = new Color(220, 38, 38);
    public static final Color DANGER_DARK = new Color(185, 28, 28);
    public static final Color WARNING = new Color(217, 119, 6);
    public static final Color INFO = new Color(37, 99, 235);
    public static final Color ROW_ALT = new Color(248, 250, 252);
    public static final Color SELECTED = new Color(204, 251, 241);
    public static final Color SUCCESS_SOFT = new Color(220, 252, 231);
    public static final Color WARNING_SOFT = new Color(254, 243, 199);
    public static final Color DANGER_SOFT = new Color(254, 226, 226);
    public static final Color INFO_SOFT = new Color(219, 234, 254);

    private static final String FONT_FAMILY = "Segoe UI";

    private UiTheme() {
    }

    public static Font font(int style, int size) {
        return new Font(FONT_FAMILY, style, size);
    }

    public static void install() {
        UIManager.put("OptionPane.background", CARD);
        UIManager.put("Panel.background", CARD);
        UIManager.put("OptionPane.messageForeground", TEXT);
        UIManager.put("OptionPane.messageFont", font(Font.PLAIN, 14));
        UIManager.put("OptionPane.buttonFont", font(Font.BOLD, 13));
        UIManager.put("Button.font", font(Font.BOLD, 13));
        UIManager.put("Label.font", font(Font.PLAIN, 13));
        UIManager.put("TextField.font", font(Font.PLAIN, 14));
        UIManager.put("PasswordField.font", font(Font.PLAIN, 14));
        UIManager.put("ComboBox.font", font(Font.PLAIN, 14));
        UIManager.put("Spinner.font", font(Font.PLAIN, 14));
        UIManager.put("Table.font", font(Font.PLAIN, 13));
        UIManager.put("TableHeader.font", font(Font.BOLD, 12));
        UIManager.put("ToolTip.font", font(Font.PLAIN, 12));
        UIManager.put("OptionPane.okButtonText", "OK");
        UIManager.put("OptionPane.cancelButtonText", "Cancel");
    }

    public static JLabel title(String text) {
        JLabel label = new JLabel(text);
        label.setFont(font(Font.BOLD, 26));
        label.setForeground(NAVY);
        return label;
    }

    public static JLabel heading(String text) {
        JLabel label = new JLabel(text);
        label.setFont(font(Font.BOLD, 18));
        label.setForeground(NAVY);
        return label;
    }

    public static JLabel subtitle(String text) {
        JLabel label = new JLabel(text);
        label.setFont(font(Font.PLAIN, 13));
        label.setForeground(MUTED);
        return label;
    }

    public static JLabel label(String text) {
        JLabel label = new JLabel(text);
        label.setFont(font(Font.PLAIN, 13));
        label.setForeground(TEXT);
        return label;
    }

    public static JPanel pageHeader(String titleText, String subtitleText) {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JLabel titleLabel = title(titleText);
        panel.add(titleLabel);

        if (subtitleText != null && !subtitleText.isEmpty()) {
            panel.add(Box.createVerticalStrut(5));
            panel.add(subtitle(subtitleText));
        }

        return panel;
    }

    public static CardPanel card(LayoutManager layout) {
        CardPanel card = new CardPanel(layout);
        card.setBorder(new EmptyBorder(18, 20, 18, 20));
        return card;
    }

    public static CardPanel sectionCard(
        String titleText,
        String subtitleText,
        JComponent content
    ) {
        return sectionCard(titleText, subtitleText, content, null);
    }

    public static CardPanel sectionCard(
        String titleText,
        String subtitleText,
        JComponent content,
        JComponent footer
    ) {
        CardPanel card = card(new BorderLayout(0, 14));

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        JLabel titleLabel = heading(titleText);
        header.add(titleLabel);

        if (subtitleText != null && !subtitleText.isEmpty()) {
            header.add(Box.createVerticalStrut(3));
            header.add(subtitle(subtitleText));
        }

        card.add(header, BorderLayout.NORTH);
        card.add(content, BorderLayout.CENTER);

        if (footer != null) {
            card.add(footer, BorderLayout.SOUTH);
        }

        return card;
    }

    public static JPanel actionRow() {
        JPanel panel = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 8, 0));
        panel.setOpaque(false);
        return panel;
    }

    public static JButton primaryButton(String text) {
        return new RoundedButton(text, TEAL, TEAL_DARK, Color.WHITE, null);
    }

    public static JButton successButton(String text) {
        return new RoundedButton(text, SUCCESS, SUCCESS_DARK, Color.WHITE, null);
    }

    public static JButton secondaryButton(String text) {
        return new RoundedButton(text, Color.WHITE, new Color(241, 245, 249), TEXT, BORDER);
    }

    public static JButton dangerButton(String text) {
        return new RoundedButton(text, DANGER, DANGER_DARK, Color.WHITE, null);
    }

    public static JButton ghostButton(String text, Color foreground) {
        return new RoundedButton(
            text,
            new Color(0, 0, 0, 0),
            new Color(255, 255, 255, 28),
            foreground,
            null
        );
    }

    public static void styleInput(JComponent component) {
        component.setFont(font(Font.PLAIN, 14));
        component.setForeground(TEXT);
        component.setBackground(Color.WHITE);

        if (component instanceof JTextField ||
            component instanceof JPasswordField ||
            component instanceof JComboBox ||
            component instanceof JSpinner) {

            component.setBorder(
                BorderFactory.createCompoundBorder(
                    new LineBorder(BORDER, 1, true),
                    new EmptyBorder(6, 10, 6, 10)
                )
            );

            int preferredWidth = Math.max(component.getPreferredSize().width, 90);
            component.setPreferredSize(new Dimension(preferredWidth, 36));
        }
    }

    public static void styleTable(JTable table) {
        table.setRowHeight(38);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionBackground(SELECTED);
        table.setSelectionForeground(TEXT);
        table.setFont(font(Font.PLAIN, 13));
        table.setForeground(TEXT);
        table.setBackground(CARD);
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(false);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);

        JTableHeader header = table.getTableHeader();
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 42));
        header.setDefaultRenderer(new HeaderRenderer());

        table.setDefaultRenderer(Object.class, new ZebraRenderer());
    }

    public static JScrollPane tableScroll(JTable table) {
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new LineBorder(BORDER, 1, true));
        scroll.getViewport().setBackground(CARD);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.setOpaque(false);
        return scroll;
    }

    public static TableCellRenderer statusRenderer() {
        return new StatusRenderer();
    }

    public static PillLabel pill(String text) {
        PillLabel label = new PillLabel();
        label.setText(text);
        return label;
    }

    public static JPanel formPanel() {
        JPanel panel = new JPanel(new java.awt.GridBagLayout());
        panel.setOpaque(false);
        return panel;
    }

    public static class CardPanel extends JPanel {

        private static final long serialVersionUID = 1L;
        private final int radius;
        private final Color fill;
        private final Color outline;

        public CardPanel(LayoutManager layout) {
            this(layout, CARD, BORDER, 18);
        }

        public CardPanel(LayoutManager layout, Color fill, Color outline, int radius) {
            super(layout);
            this.radius = radius;
            this.fill = fill;
            this.outline = outline;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );

            int width = getWidth();
            int height = getHeight();

            if (width > 3 && height > 3) {
                g.setColor(new Color(15, 35, 64, 18));
                g.fillRoundRect(1, 3, width - 2, height - 3, radius, radius);

                g.setColor(fill);
                g.fillRoundRect(0, 0, width - 1, height - 2, radius, radius);

                if (outline != null) {
                    g.setColor(outline);
                    g.setStroke(new BasicStroke(1f));
                    g.drawRoundRect(0, 0, width - 1, height - 2, radius, radius);
                }
            }

            g.dispose();
            super.paintComponent(graphics);
        }
    }

    public static class GradientPanel extends JPanel {

        private static final long serialVersionUID = 1L;
        private final Color start;
        private final Color end;

        public GradientPanel(LayoutManager layout, Color start, Color end) {
            super(layout);
            this.start = start;
            this.end = end;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );

            g.setPaint(new GradientPaint(0, 0, start, getWidth(), getHeight(), end));
            g.fillRect(0, 0, getWidth(), getHeight());

            g.setColor(new Color(255, 255, 255, 14));
            g.fillOval(getWidth() - 220, -90, 360, 360);
            g.fillOval(-130, getHeight() - 180, 320, 320);

            g.setColor(new Color(245, 183, 66, 70));
            g.fillOval(getWidth() - 120, getHeight() - 120, 150, 150);

            g.dispose();
            super.paintComponent(graphics);
        }
    }

    public static class RoundedButton extends JButton {

        private static final long serialVersionUID = 1L;
        private final Color base;
        private final Color hover;
        private final Color pressed;
        private final Color outline;
        private boolean hovering;

        public RoundedButton(
            String text,
            Color base,
            Color hover,
            Color foreground,
            Color outline
        ) {
            super(text);
            this.base = base;
            this.hover = hover;
            this.pressed = hover.darker();
            this.outline = outline;

            setFont(font(Font.BOLD, 13));
            setForeground(foreground);
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(9, 18, 9, 18));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovering = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovering = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );

            int width = getWidth();
            int height = getHeight();
            Color fill = getModel().isPressed()
                ? pressed
                : (hovering ? hover : base);

            if (fill.getAlpha() > 0) {
                g.setColor(fill);
                g.fill(new RoundRectangle2D.Float(0, 0, width, height, 14, 14));
            }

            if (outline != null) {
                g.setColor(outline);
                g.setStroke(new BasicStroke(1f));
                g.draw(new RoundRectangle2D.Float(0.5f, 0.5f, width - 1, height - 1, 14, 14));
            }

            g.dispose();
            super.paintComponent(graphics);
        }
    }

    public static class NavButton extends JButton {

        private static final long serialVersionUID = 1L;
        private boolean active;
        private boolean hovering;

        public NavButton(String text) {
            super(text);
            setHorizontalAlignment(SwingConstants.LEFT);
            setFont(font(Font.PLAIN, 14));
            setForeground(NAVY);
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(11, 16, 11, 16));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
            setAlignmentX(Component.LEFT_ALIGNMENT);

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovering = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovering = false;
                    repaint();
                }
            });
        }

        public void setActive(boolean active) {
            this.active = active;
            setFont(font(active ? Font.BOLD : Font.PLAIN, 14));
            setForeground(active ? Color.WHITE : NAVY);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );

            if (active) {
                g.setColor(TEAL);
                g.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 12, 12));
                g.setColor(GOLD);
                g.fillRoundRect(0, 10, 4, getHeight() - 20, 4, 4);
            } else if (hovering) {
                g.setColor(new Color(226, 232, 240, 190));
                g.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 12, 12));
            }

            g.dispose();
            super.paintComponent(graphics);
        }
    }

    public static class KpiCard extends CardPanel {

        private static final long serialVersionUID = 1L;
        private final JLabel valueLabel;

        public KpiCard(String caption, Color accent) {
            super(new BorderLayout(0, 10), CARD, BORDER, 16);
            setBorder(new EmptyBorder(15, 18, 16, 18));

            JPanel stripe = new JPanel();
            stripe.setBackground(accent);
            stripe.setPreferredSize(new Dimension(0, 4));
            add(stripe, BorderLayout.NORTH);

            JPanel textPanel = new JPanel();
            textPanel.setOpaque(false);
            textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));

            JLabel captionLabel = new JLabel(caption.toUpperCase());
            captionLabel.setFont(font(Font.BOLD, 11));
            captionLabel.setForeground(MUTED);

            valueLabel = new JLabel("0");
            valueLabel.setFont(font(Font.BOLD, 29));
            valueLabel.setForeground(NAVY);

            textPanel.add(captionLabel);
            textPanel.add(Box.createVerticalStrut(2));
            textPanel.add(valueLabel);

            add(textPanel, BorderLayout.CENTER);
        }

        public void setValue(String value) {
            valueLabel.setText(value);
        }
    }

    public static class PillLabel extends JLabel {

        private static final long serialVersionUID = 1L;
        private Color pillBackground = INFO_SOFT;
        private Color pillForeground = INFO;

        public PillLabel() {
            setOpaque(false);
            setHorizontalAlignment(SwingConstants.CENTER);
            setFont(font(Font.BOLD, 11));
            setBorder(new EmptyBorder(3, 10, 3, 10));
        }

        public void setColors(Color background, Color foreground) {
            this.pillBackground = background;
            this.pillForeground = foreground;
            setForeground(foreground);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );
            g.setColor(pillBackground);
            g.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
            g.dispose();
            super.paintComponent(graphics);
        }
    }

    public static class Avatar extends JLabel {

        private static final long serialVersionUID = 1L;

        public Avatar() {
            super("", SwingConstants.CENTER);
            setOpaque(false);
            setForeground(Color.WHITE);
            setFont(font(Font.BOLD, 22));
            setPreferredSize(new Dimension(64, 64));
            setMinimumSize(new Dimension(64, 64));
            setMaximumSize(new Dimension(64, 64));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );
            g.setColor(TEAL);
            g.fillOval(0, 0, getWidth() - 1, getHeight() - 1);
            g.setColor(new Color(255, 255, 255, 50));
            g.drawOval(1, 1, getWidth() - 3, getHeight() - 3);
            g.dispose();
            super.paintComponent(graphics);
        }
    }

    private static class HeaderRenderer extends DefaultTableCellRenderer {

        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(
            JTable table,
            Object value,
            boolean isSelected,
            boolean hasFocus,
            int row,
            int column
        ) {
            JLabel label = (JLabel) super.getTableCellRendererComponent(
                table, value, isSelected, hasFocus, row, column
            );

            label.setOpaque(true);
            label.setBackground(new Color(248, 250, 252));
            label.setForeground(MUTED);
            label.setFont(font(Font.BOLD, 11));
            label.setBorder(new EmptyBorder(0, 10, 0, 10));
            label.setHorizontalAlignment(SwingConstants.LEFT);

            return label;
        }
    }

    private static class ZebraRenderer extends DefaultTableCellRenderer {

        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(
            JTable table,
            Object value,
            boolean isSelected,
            boolean hasFocus,
            int row,
            int column
        ) {
            JLabel label = (JLabel) super.getTableCellRendererComponent(
                table, value, isSelected, hasFocus, row, column
            );

            label.setOpaque(true);
            label.setFont(font(Font.PLAIN, 13));
            label.setBorder(new EmptyBorder(0, 10, 0, 10));

            if (isSelected) {
                label.setBackground(SELECTED);
                label.setForeground(TEXT);
            } else {
                label.setBackground(row % 2 == 0 ? CARD : ROW_ALT);
                label.setForeground(TEXT);
            }

            return label;
        }
    }

    private static class StatusRenderer extends JPanel implements TableCellRenderer {

        private static final long serialVersionUID = 1L;
        private final PillLabel pill = new PillLabel();

        public StatusRenderer() {
            super(new GridBagLayout());
            setOpaque(true);
            add(pill);
        }

        @Override
        public Component getTableCellRendererComponent(
            JTable table,
            Object value,
            boolean isSelected,
            boolean hasFocus,
            int row,
            int column
        ) {
            String status = value == null ? "" : value.toString();
            String normalized = status.toLowerCase();

            if (isSelected) {
                setBackground(SELECTED);
            } else {
                setBackground(row % 2 == 0 ? CARD : ROW_ALT);
            }

            if (normalized.contains("available") ||
                normalized.contains("approved")) {
                pill.setColors(SUCCESS_SOFT, SUCCESS_DARK);
            } else if (normalized.contains("pending")) {
                pill.setColors(WARNING_SOFT, WARNING);
            } else if (normalized.contains("rejected") ||
                       normalized.contains("full") ||
                       normalized.contains("unavailable")) {
                pill.setColors(DANGER_SOFT, DANGER_DARK);
            } else {
                pill.setColors(INFO_SOFT, INFO);
            }

            pill.setText(status);
            return this;
        }
    }
}
