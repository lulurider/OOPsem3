package main;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class PlayerDashboard extends JFrame {

    private static final long serialVersionUID = 1L;
    private int userID;
    private int competitorID;
    private String playerName;

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            try {
                new PlayerDashboard(1, CompetitorDAO.getCompetitorID(1)).setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    public PlayerDashboard(int playerID, int competitorID) {
        this.userID = playerID;
        this.competitorID = competitorID;
        this.playerName = CompetitorDAO.getCompetitorName(competitorID);

        setTitle("QuizMaster Pro - Player");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(560, 620);
        setLocationRelativeTo(null);
        UITheme.applyToFrame(this);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BACKGROUND);
        setContentPane(root);

        root.add(UITheme.createHeaderPanel("Hello, " + playerName + "!",
                "Choose a difficulty and start your next quiz."), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 16));
        body.setBackground(UITheme.BACKGROUND);
        body.setBorder(new EmptyBorder(20, 24, 24, 24));
        root.add(body, BorderLayout.CENTER);

        body.add(buildStatsPanel(), BorderLayout.NORTH);
        body.add(buildActionsPanel(), BorderLayout.CENTER);
    }

    private JPanel buildStatsPanel() {
        JPanel stats = new JPanel(new GridLayout(1, 3, 12, 0));
        stats.setBackground(UITheme.BACKGROUND);

        int totalUsed = CompetitorDAO.getAttemptsUsed(competitorID, "Beginner")
                + CompetitorDAO.getAttemptsUsed(competitorID, "Intermediate")
                + CompetitorDAO.getAttemptsUsed(competitorID, "Advanced");

        int bestBeginner = CompetitorDAO.getBestScore(competitorID, "Beginner");
        int bestAdvanced = CompetitorDAO.getBestScore(competitorID, "Advanced");
        int overallBest = Math.max(bestBeginner, bestAdvanced);
        overallBest = Math.max(overallBest, CompetitorDAO.getBestScore(competitorID, "Intermediate"));

        stats.add(UITheme.createStatCard("Quizzes Taken", String.valueOf(totalUsed), UITheme.PRIMARY));
        stats.add(UITheme.createStatCard("Best Score", overallBest >= 0 ? overallBest + " / 5" : "—", UITheme.SUCCESS));
        stats.add(UITheme.createStatCard("Attempts Left", String.valueOf(Math.max(0, 15 - totalUsed)), UITheme.ACCENT));

        return stats;
    }

    private JPanel buildActionsPanel() {
        JPanel card = UITheme.createCardPanel(new BorderLayout(0, 14));

        JLabel lblSection = new JLabel("What would you like to do?");
        lblSection.setFont(UITheme.HEADING_FONT);
        lblSection.setForeground(UITheme.TEXT);
        card.add(lblSection, BorderLayout.NORTH);

        JPanel buttons = new JPanel(new GridLayout(4, 1, 0, 10));
        buttons.setBackground(UITheme.CARD);

        JButton btnBeginner = difficultyButton("Beginner Quiz", "Great for warming up", UITheme.BEGINNER, "Beginner");
        JButton btnIntermediate = difficultyButton("Intermediate Quiz", "A balanced challenge", UITheme.INTERMEDIATE, "Intermediate");
        JButton btnAdvanced = difficultyButton("Advanced Quiz", "For the experts", UITheme.ADVANCED, "Advanced");

        buttons.add(btnBeginner);
        buttons.add(btnIntermediate);
        buttons.add(btnAdvanced);

        JButton btnReports = UITheme.createSecondaryButton("View Reports & Leaderboard");
        btnReports.addActionListener(e -> new PlayerReportsFrame(competitorID).setVisible(true));
        buttons.add(btnReports);

        card.add(buttons, BorderLayout.CENTER);

        JButton btnLogout = UITheme.createSecondaryButton("Sign Out");
        btnLogout.addActionListener(e -> {
            new LoginRegisterFrame().setVisible(true);
            dispose();
        });
        card.add(btnLogout, BorderLayout.SOUTH);

        return card;
    }

    private JButton difficultyButton(String title, String subtitle, Color color, String difficulty) {
        JButton btn = new JButton("<html><b>" + title + "</b><br><small>" + subtitle + "</small></html>");
        btn.setFont(UITheme.BUTTON_FONT);
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(14, 16, 14, 16));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.addActionListener(e -> startQuiz(difficulty));
        return btn;
    }

    private void startQuiz(String difficulty) {
        int used = CompetitorDAO.getAttemptsUsed(competitorID, difficulty);
        if (used >= 5) {
            JOptionPane.showMessageDialog(this,
                    "You have used all 5 attempts for " + difficulty + " level.",
                    "No Attempts Left", JOptionPane.WARNING_MESSAGE);
            return;
        }
        new QuizFrame(userID, competitorID, difficulty).setVisible(true);
    }
}
