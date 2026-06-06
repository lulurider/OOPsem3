package main;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class QuizResultFrame extends JFrame {

    private static final long serialVersionUID = 1L;
    private int playerID;
    private int competitorID;

    public QuizResultFrame(int playerID, int competitorID, String difficulty, int correct, int total) {
        this.playerID = playerID;
        this.competitorID = competitorID;

        setTitle("Quiz Result");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(480, 520);
        setLocationRelativeTo(null);
        UITheme.applyToFrame(this);

        double percentage = total == 0 ? 0 : (correct * 100.0) / total;
        String badge = getBadge(percentage);
        Color badgeColor = getBadgeColor(percentage);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BACKGROUND);
        setContentPane(root);

        root.add(UITheme.createHeaderPanel("Quiz Complete!", difficulty + " level"), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 16));
        body.setBackground(UITheme.BACKGROUND);
        body.setBorder(new EmptyBorder(20, 24, 24, 24));
        root.add(body, BorderLayout.CENTER);

        JPanel card = UITheme.createCardPanel(new BorderLayout(0, 20));

        JLabel lblBadge = new JLabel(badge, SwingConstants.CENTER);
        lblBadge.setFont(new Font("SansSerif", Font.PLAIN, 56));
        card.add(lblBadge, BorderLayout.NORTH);

        JPanel details = new JPanel(new GridLayout(4, 1, 8, 8));
        details.setBackground(UITheme.CARD);
        details.add(resultRow("Correct Answers", correct + " / " + total));
        details.add(resultRow("Score", String.format("%.0f%%", percentage)));
        details.add(resultRow("Performance", getMessage(percentage)));

        JLabel lblRankHint = new JLabel(getRankHint(percentage));
        lblRankHint.setFont(UITheme.BODY_FONT);
        lblRankHint.setForeground(UITheme.TEXT_MUTED);
        lblRankHint.setHorizontalAlignment(SwingConstants.CENTER);
        details.add(lblRankHint);

        card.add(details, BorderLayout.CENTER);

        JProgressBar scoreBar = new JProgressBar(0, 100);
        scoreBar.setValue((int) percentage);
        scoreBar.setStringPainted(true);
        scoreBar.setString(String.format("%.0f%%", percentage));
        scoreBar.setForeground(badgeColor);
        card.add(scoreBar, BorderLayout.SOUTH);

        body.add(card, BorderLayout.CENTER);

        JPanel actions = new JPanel(new GridLayout(1, 2, 12, 0));
        actions.setBackground(UITheme.BACKGROUND);

        JButton btnRetry = UITheme.createAccentButton("Try Again");
        btnRetry.addActionListener(e -> {
            new PlayerDashboard(playerID, competitorID).setVisible(true);
            dispose();
        });

        JButton btnBack = UITheme.createPrimaryButton("Back to Dashboard");
        btnBack.addActionListener(e -> {
            new PlayerDashboard(playerID, competitorID).setVisible(true);
            dispose();
        });

        actions.add(btnRetry);
        actions.add(btnBack);
        body.add(actions, BorderLayout.SOUTH);
    }

    private JPanel resultRow(String label, String value) {
        JPanel row = new JPanel(new BorderLayout());
        row.setBackground(UITheme.CARD);
        JLabel lbl = new JLabel(label);
        lbl.setFont(UITheme.BODY_FONT);
        lbl.setForeground(UITheme.TEXT_MUTED);
        JLabel val = new JLabel(value, SwingConstants.RIGHT);
        val.setFont(UITheme.HEADING_FONT);
        val.setForeground(UITheme.TEXT);
        row.add(lbl, BorderLayout.WEST);
        row.add(val, BorderLayout.EAST);
        return row;
    }

    private String getBadge(double score) {
        if (score >= 80) return "★";
        if (score >= 60) return "✓";
        if (score >= 40) return "○";
        return "↑";
    }

    private Color getBadgeColor(double score) {
        if (score >= 80) return UITheme.SUCCESS;
        if (score >= 60) return UITheme.PRIMARY;
        if (score >= 40) return UITheme.ACCENT;
        return UITheme.ERROR;
    }

    private String getMessage(double score) {
        if (score >= 80) return "Excellent performance!";
        if (score >= 60) return "Good job — keep it up!";
        if (score >= 40) return "Solid effort. Practice makes perfect!";
        return "Keep trying — you'll improve!";
    }

    private String getRankHint(double score) {
        if (score >= 80) return "You're climbing the leaderboard!";
        if (score >= 60) return "Check Reports to see how you rank.";
        return "Review your history and try a lower difficulty first.";
    }
}
