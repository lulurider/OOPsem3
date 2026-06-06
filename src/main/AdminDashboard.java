package main;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class AdminDashboard extends JFrame {

    private static final long serialVersionUID = 1L;

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> new AdminDashboard().setVisible(true));
    }

    public AdminDashboard() {
        setTitle("QuizMaster Pro - Admin");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(520, 520);
        setLocationRelativeTo(null);
        UITheme.applyToFrame(this);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BACKGROUND);
        setContentPane(root);

        root.add(UITheme.createHeaderPanel("Admin Dashboard", "Manage questions and view player performance."), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout());
        body.setBackground(UITheme.BACKGROUND);
        body.setBorder(new EmptyBorder(20, 24, 24, 24));
        root.add(body, BorderLayout.CENTER);

        JPanel card = UITheme.createCardPanel(new GridLayout(5, 1, 0, 12));

        JButton btnAddQuestion = UITheme.createPrimaryButton("Add Question");
        btnAddQuestion.addActionListener(e -> new AddQuestionFrame().setVisible(true));
        card.add(btnAddQuestion);

        JButton btnViewQuestions = UITheme.createAccentButton("View & Edit Questions");
        btnViewQuestions.addActionListener(e -> new ViewQuestionsFrame().setVisible(true));
        card.add(btnViewQuestions);

        JButton btnViewReports = UITheme.createSecondaryButton("Player Reports & Statistics");
        btnViewReports.addActionListener(e -> new AdminReportsFrame().setVisible(true));
        card.add(btnViewReports);

        card.add(new JLabel());

        JButton btnLogout = UITheme.createSecondaryButton("Sign Out");
        btnLogout.addActionListener(e -> {
            new LoginRegisterFrame().setVisible(true);
            dispose();
        });
        card.add(btnLogout);

        body.add(card, BorderLayout.CENTER);
    }
}
