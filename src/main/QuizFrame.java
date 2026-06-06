package main;

import java.awt.*;
import java.sql.*;
import java.util.List;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class QuizFrame extends JFrame {

    private static final long serialVersionUID = 1L;
    private static final int SECONDS_PER_QUESTION = 30;

    private JLabel lblQuestion;
    private JLabel lblProgress;
    private JLabel lblScore;
    private JLabel lblTimer;
    private JProgressBar progressBar;
    private JButton[] optionButtons;
    private int currentQuestionIndex = 0;
    private List<Question> questions = new ArrayList<>();
    private int score = 0;
    private int timeLeft = SECONDS_PER_QUESTION;
    private Timer countdownTimer;
    private boolean answering = true;

    private int playerID;
    private int competitorID;
    private String difficulty;

    public QuizFrame(int playerID, int competitorID, String difficulty) {
        this.playerID = playerID;
        this.competitorID = competitorID;
        this.difficulty = difficulty;

        setTitle("Quiz - " + difficulty);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(680, 560);
        setLocationRelativeTo(null);
        UITheme.applyToFrame(this);

        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(UITheme.BACKGROUND);
        root.setBorder(new EmptyBorder(16, 20, 20, 20));
        setContentPane(root);

        JPanel headerSection = new JPanel(new BorderLayout(0, 8));
        headerSection.setBackground(UITheme.BACKGROUND);

        JPanel topBar = new JPanel(new BorderLayout(10, 0));
        topBar.setBackground(UITheme.BACKGROUND);
        lblProgress = new JLabel();
        lblProgress.setFont(UITheme.BODY_FONT);
        lblProgress.setForeground(UITheme.TEXT_MUTED);
        topBar.add(lblProgress, BorderLayout.WEST);

        lblScore = new JLabel("Score: 0");
        lblScore.setFont(UITheme.HEADING_FONT);
        lblScore.setForeground(UITheme.PRIMARY);
        topBar.add(lblScore, BorderLayout.EAST);
        headerSection.add(topBar, BorderLayout.NORTH);

        progressBar = new JProgressBar(0, 5);
        progressBar.setValue(0);
        progressBar.setStringPainted(true);
        progressBar.setForeground(UITheme.PRIMARY);
        headerSection.add(progressBar, BorderLayout.SOUTH);
        root.add(headerSection, BorderLayout.NORTH);

        JPanel questionCard = UITheme.createCardPanel(new BorderLayout(0, 16));
        lblQuestion = new JLabel();
        lblQuestion.setFont(UITheme.HEADING_FONT);
        lblQuestion.setHorizontalAlignment(SwingConstants.CENTER);
        lblQuestion.setForeground(UITheme.TEXT);
        questionCard.add(lblQuestion, BorderLayout.CENTER);

        lblTimer = new JLabel("Time: 30s", SwingConstants.CENTER);
        lblTimer.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblTimer.setForeground(UITheme.ACCENT);
        questionCard.add(lblTimer, BorderLayout.SOUTH);
        root.add(questionCard, BorderLayout.CENTER);

        JPanel optionsPanel = new JPanel(new GridLayout(4, 1, 0, 10));
        optionsPanel.setBackground(UITheme.BACKGROUND);
        optionButtons = new JButton[4];
        for (int i = 0; i < 4; i++) {
            JButton btn = UITheme.createSecondaryButton("");
            btn.setHorizontalAlignment(SwingConstants.LEFT);
            final int index = i;
            btn.addActionListener(e -> checkAnswer(index));
            optionsPanel.add(btn);
            optionButtons[i] = btn;
        }
        root.add(optionsPanel, BorderLayout.SOUTH);

        countdownTimer = new Timer(1000, e -> tickTimer());
        loadQuestions();

        if (questions.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "No questions found for " + difficulty + " level. Ask an admin to add some.",
                    "No Questions", JOptionPane.INFORMATION_MESSAGE);
            dispose();
            return;
        }

        displayQuestion();
    }

    private void loadQuestions() {
        questions.clear();
        String sql = "SELECT * FROM questions WHERE difficulty = ? LIMIT 5";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, difficulty);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                questions.add(new Question(
                        rs.getInt("questionID"),
                        rs.getString("questionText"),
                        rs.getString("optionA"),
                        rs.getString("optionB"),
                        rs.getString("optionC"),
                        rs.getString("optionD"),
                        rs.getString("correctOption")));
            }

            java.util.Collections.shuffle(questions);

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void displayQuestion() {
        if (currentQuestionIndex >= questions.size()) {
            finishQuiz();
            return;
        }

        answering = true;
        timeLeft = SECONDS_PER_QUESTION;
        updateTimerLabel();

        Question q = questions.get(currentQuestionIndex);
        lblQuestion.setText("<html><div style='text-align:center;'>" +
                "Q" + (currentQuestionIndex + 1) + ": " + q.getQuestionText() + "</div></html>");
        optionButtons[0].setText("A. " + q.getOptionA());
        optionButtons[1].setText("B. " + q.getOptionB());
        optionButtons[2].setText("C. " + q.getOptionC());
        optionButtons[3].setText("D. " + q.getOptionD());

        for (JButton btn : optionButtons) {
            btn.setEnabled(true);
            btn.setBackground(new Color(240, 240, 245));
            btn.setForeground(UITheme.TEXT);
        }

        lblProgress.setText("Question " + (currentQuestionIndex + 1) + " of " + questions.size());
        progressBar.setMaximum(questions.size());
        progressBar.setValue(currentQuestionIndex);
        progressBar.setString((currentQuestionIndex + 1) + " / " + questions.size());

        countdownTimer.stop();
        countdownTimer.start();
    }

    private void tickTimer() {
        if (!answering) return;

        timeLeft--;
        updateTimerLabel();

        if (timeLeft <= 0) {
            countdownTimer.stop();
            flashFeedback(false, -1);
            scheduleNextQuestion(false);
        }
    }

    private void updateTimerLabel() {
        lblTimer.setText("Time: " + timeLeft + "s");
        lblTimer.setForeground(timeLeft <= 10 ? UITheme.ERROR : UITheme.ACCENT);
    }

    private void checkAnswer(int index) {
        if (!answering) return;

        answering = false;
        countdownTimer.stop();

        Question q = questions.get(currentQuestionIndex);
        String chosen = "ABCD".charAt(index) + "";
        boolean correct = chosen.equalsIgnoreCase(q.getCorrectOption());
        if (correct) score++;

        lblScore.setText("Score: " + score);
        flashFeedback(correct, index);
        scheduleNextQuestion(correct);
    }

    private void flashFeedback(boolean correct, int chosenIndex) {
        Color feedback = correct ? UITheme.SUCCESS : UITheme.ERROR;
        if (chosenIndex >= 0) {
            optionButtons[chosenIndex].setBackground(feedback);
            optionButtons[chosenIndex].setForeground(Color.WHITE);
        } else {
            for (JButton btn : optionButtons) {
                btn.setBackground(new Color(250, 230, 230));
            }
        }

        Question q = questions.get(currentQuestionIndex);
        int correctIndex = "ABCD".indexOf(q.getCorrectOption().toUpperCase().charAt(0));
        if (correctIndex >= 0 && correctIndex < 4) {
            optionButtons[correctIndex].setBackground(UITheme.SUCCESS);
            optionButtons[correctIndex].setForeground(Color.WHITE);
        }

        for (JButton btn : optionButtons) btn.setEnabled(false);
    }

    private void scheduleNextQuestion(boolean correct) {
        Timer delay = new Timer(correct ? 600 : 900, e -> {
            currentQuestionIndex++;
            displayQuestion();
        });
        delay.setRepeats(false);
        delay.start();
    }

    private void finishQuiz() {
        countdownTimer.stop();
        progressBar.setValue(questions.size());

        boolean saved = CompetitorDAO.addQuizScore(competitorID, difficulty, score);

        if (!saved) {
            JOptionPane.showMessageDialog(this, "You already used all 5 attempts for this level.",
                    "Attempts Exhausted", JOptionPane.WARNING_MESSAGE);
        }

        new QuizResultFrame(playerID, competitorID, difficulty, score, questions.size()).setVisible(true);
        dispose();
    }
}
