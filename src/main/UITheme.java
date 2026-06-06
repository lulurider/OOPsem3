package main;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;

/**
 * Shared visual theme for the Quiz Application.
 */
public final class UITheme {

    public static final Color PRIMARY = new Color(63, 81, 181);
    public static final Color PRIMARY_DARK = new Color(48, 63, 159);
    public static final Color ACCENT = new Color(255, 152, 0);
    public static final Color BACKGROUND = new Color(245, 247, 250);
    public static final Color CARD = Color.WHITE;
    public static final Color TEXT = new Color(33, 33, 33);
    public static final Color TEXT_MUTED = new Color(117, 117, 117);
    public static final Color SUCCESS = new Color(76, 175, 80);
    public static final Color ERROR = new Color(229, 57, 53);
    public static final Color BEGINNER = new Color(76, 175, 80);
    public static final Color INTERMEDIATE = new Color(255, 152, 0);
    public static final Color ADVANCED = new Color(229, 57, 53);

    public static final Font TITLE_FONT = new Font("SansSerif", Font.BOLD, 26);
    public static final Font HEADING_FONT = new Font("SansSerif", Font.BOLD, 18);
    public static final Font BODY_FONT = new Font("SansSerif", Font.PLAIN, 14);
    public static final Font BUTTON_FONT = new Font("SansSerif", Font.BOLD, 14);

    private UITheme() {
    }

    public static void applyToFrame(JFrame frame) {
        frame.getContentPane().setBackground(BACKGROUND);
    }

    public static JPanel createHeaderPanel(String title, String subtitle) {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(PRIMARY);
        header.setBorder(new EmptyBorder(24, 24, 24, 24));

        JLabel lblTitle = new JLabel(title, SwingConstants.CENTER);
        lblTitle.setFont(TITLE_FONT);
        lblTitle.setForeground(Color.WHITE);
        header.add(lblTitle, BorderLayout.CENTER);

        if (subtitle != null && !subtitle.isEmpty()) {
            JLabel lblSubtitle = new JLabel(subtitle, SwingConstants.CENTER);
            lblSubtitle.setFont(BODY_FONT);
            lblSubtitle.setForeground(new Color(220, 220, 255));
            header.add(lblSubtitle, BorderLayout.SOUTH);
        }

        return header;
    }

    public static JPanel createCardPanel(LayoutManager layout) {
        JPanel card = new JPanel(layout);
        card.setBackground(CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(230, 230, 230), 1, true),
                new EmptyBorder(20, 20, 20, 20)));
        return card;
    }

    public static JButton createPrimaryButton(String text) {
        return createStyledButton(text, PRIMARY, Color.WHITE);
    }

    public static JButton createAccentButton(String text) {
        return createStyledButton(text, ACCENT, Color.WHITE);
    }

    public static JButton createSecondaryButton(String text) {
        return createStyledButton(text, new Color(240, 240, 245), TEXT);
    }

    public static JButton createStyledButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setFont(BUTTON_FONT);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(12, 20, 12, 20));
        return btn;
    }

    public static void styleTextField(JTextField field) {
        field.setFont(BODY_FONT);
        field.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(200, 200, 210), 1, true),
                new EmptyBorder(8, 10, 8, 10)));
    }

    public static void stylePasswordField(JPasswordField field) {
        field.setFont(BODY_FONT);
        field.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(200, 200, 210), 1, true),
                new EmptyBorder(8, 10, 8, 10)));
    }

    public static JPanel createStatCard(String title, String value, Color accent) {
        JPanel wrapper = new JPanel(new BorderLayout(0, 4));
        wrapper.setBackground(CARD);
        wrapper.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(0, 0, 0, 4, accent),
                new EmptyBorder(8, 12, 8, 12)));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblTitle.setForeground(TEXT_MUTED);

        JLabel lblValue = new JLabel(value);
        lblValue.setFont(HEADING_FONT);
        lblValue.setForeground(TEXT);

        wrapper.add(lblTitle, BorderLayout.NORTH);
        wrapper.add(lblValue, BorderLayout.CENTER);
        return wrapper;
    }
}
