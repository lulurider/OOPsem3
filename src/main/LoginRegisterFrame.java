package main;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

public class LoginRegisterFrame extends JFrame {

    private static final long serialVersionUID = 1L;
    private JTextField txtUsernameLogin, txtUsernameReg;
    private JPasswordField txtPasswordLogin, txtPasswordReg;
    private JTextField txtFirstName, txtLastName, txtCountry;
    private JLabel lblLoginMessage, lblRegMessage;

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }
            new LoginRegisterFrame().setVisible(true);
        });
    }

    public LoginRegisterFrame() {
        setTitle("QuizMaster Pro");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(520, 580);
        setLocationRelativeTo(null);
        UITheme.applyToFrame(this);
        getContentPane().setLayout(new BorderLayout());

        getContentPane().add(UITheme.createHeaderPanel("QuizMaster Pro", "Test your knowledge. Climb the leaderboard."), BorderLayout.NORTH);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(UITheme.BODY_FONT);
        tabbedPane.setBackground(UITheme.BACKGROUND);
        getContentPane().add(tabbedPane, BorderLayout.CENTER);

        tabbedPane.addTab("  Login  ", buildLoginPanel());
        tabbedPane.addTab("  Register  ", buildRegisterPanel());
    }

    private JPanel buildLoginPanel() {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setBackground(UITheme.BACKGROUND);
        outer.setBorder(new EmptyBorder(20, 24, 24, 24));

        JPanel loginPanel = UITheme.createCardPanel(new GridBagLayout());
        outer.add(loginPanel, BorderLayout.CENTER);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        JLabel lblWelcome = new JLabel("Welcome back!", SwingConstants.CENTER);
        lblWelcome.setFont(UITheme.HEADING_FONT);
        lblWelcome.setForeground(UITheme.TEXT);
        loginPanel.add(lblWelcome, gbc);

        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 1;
        loginPanel.add(label("Username"), gbc);
        gbc.gridx = 1;
        txtUsernameLogin = new JTextField(18);
        UITheme.styleTextField(txtUsernameLogin);
        loginPanel.add(txtUsernameLogin, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        loginPanel.add(label("Password"), gbc);
        gbc.gridx = 1;
        txtPasswordLogin = new JPasswordField(18);
        UITheme.stylePasswordField(txtPasswordLogin);
        txtPasswordLogin.addActionListener(e -> performLogin());
        loginPanel.add(txtPasswordLogin, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        lblLoginMessage = new JLabel(" ");
        lblLoginMessage.setForeground(UITheme.ERROR);
        lblLoginMessage.setHorizontalAlignment(SwingConstants.CENTER);
        loginPanel.add(lblLoginMessage, gbc);

        gbc.gridy = 4;
        JButton btnLogin = UITheme.createPrimaryButton("Sign In");
        btnLogin.addActionListener(e -> performLogin());
        loginPanel.add(btnLogin, gbc);

        gbc.gridy = 5;
        JLabel hint = new JLabel("New here? Switch to the Register tab.", SwingConstants.CENTER);
        hint.setForeground(UITheme.TEXT_MUTED);
        hint.setFont(UITheme.BODY_FONT);
        loginPanel.add(hint, gbc);

        return outer;
    }

    private JPanel buildRegisterPanel() {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setBackground(UITheme.BACKGROUND);
        outer.setBorder(new EmptyBorder(20, 24, 24, 24));

        JPanel registerPanel = UITheme.createCardPanel(new GridBagLayout());
        outer.add(registerPanel, BorderLayout.CENTER);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        JLabel lblJoin = new JLabel("Create your account", SwingConstants.CENTER);
        lblJoin.setFont(UITheme.HEADING_FONT);
        registerPanel.add(lblJoin, gbc);

        gbc.gridwidth = 1;
        addRegField(registerPanel, gbc, 1, "First Name:", txtFirstName = new JTextField(18));
        addRegField(registerPanel, gbc, 2, "Last Name:", txtLastName = new JTextField(18));
        addRegField(registerPanel, gbc, 3, "Country:", txtCountry = new JTextField(18));
        addRegField(registerPanel, gbc, 4, "Username:", txtUsernameReg = new JTextField(18));
        txtUsernameReg.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                updateUsernameHint();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                updateUsernameHint();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                updateUsernameHint();
            }
        });
        addRegField(registerPanel, gbc, 5, "Password:", txtPasswordReg = new JPasswordField(18));
        UITheme.stylePasswordField(txtPasswordReg);

        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 2;
        lblRegMessage = new JLabel(" ");
        lblRegMessage.setForeground(UITheme.ERROR);
        lblRegMessage.setHorizontalAlignment(SwingConstants.CENTER);
        registerPanel.add(lblRegMessage, gbc);

        gbc.gridy = 7;
        JButton btnRegister = UITheme.createAccentButton("Create Account");
        btnRegister.addActionListener(e -> performRegister());
        registerPanel.add(btnRegister, gbc);

        return outer;
    }

    private void addRegField(JPanel panel, GridBagConstraints gbc, int row, String labelText, JComponent field) {
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 1;
        panel.add(label(labelText), gbc);
        gbc.gridx = 1;
        if (field instanceof JTextField tf) UITheme.styleTextField(tf);
        panel.add(field, gbc);
    }

    private JLabel label(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(UITheme.BODY_FONT);
        lbl.setForeground(UITheme.TEXT);
        return lbl;
    }

    private void updateUsernameHint() {
        String status = UserManager.checkUsernameAvailability(txtUsernameReg.getText().trim());
        if (status == null) {
            lblRegMessage.setText(" ");
            return;
        }
        if (status.equals("Username is available.")) {
            lblRegMessage.setForeground(UITheme.SUCCESS);
        } else {
            lblRegMessage.setForeground(UITheme.ERROR);
        }
        lblRegMessage.setText(status);
    }

    private void performLogin() {
        String username = txtUsernameLogin.getText().trim();
        String password = new String(txtPasswordLogin.getPassword());
        String role = UserManager.login(username, password);

        if (role == null) {
            lblLoginMessage.setForeground(UITheme.ERROR);
            if (username.isEmpty() || password.isEmpty()) {
                lblLoginMessage.setText("Please enter username and password.");
            } else {
                lblLoginMessage.setText("Invalid username or password.");
            }
        } else if (role.equals("admin")) {
            new AdminDashboard().setVisible(true);
            dispose();
        } else {
            int userID = UserManager.getUserID(username);
            int competitorID = CompetitorDAO.getCompetitorID(userID);
            new PlayerDashboard(userID, competitorID).setVisible(true);
            dispose();
        }
    }

    private void performRegister() {
        String username = txtUsernameReg.getText().trim();
        String password = new String(txtPasswordReg.getPassword()).trim();
        String firstName = txtFirstName.getText().trim();
        String lastName = txtLastName.getText().trim();
        String country = txtCountry.getText().trim();

        if (username.isEmpty() || password.isEmpty() || firstName.isEmpty() || lastName.isEmpty()
                || country.isEmpty()) {
            lblRegMessage.setForeground(UITheme.ERROR);
            lblRegMessage.setText("Please fill in all fields.");
            return;
        }

        String error = UserManager.registerPlayer(username, password);

        if (error == null) {
            int userID = UserManager.getUserID(username);
            CompetitorDAO.addCompetitor(userID, firstName, lastName, country);

            txtUsernameReg.setText("");
            txtPasswordReg.setText("");
            txtFirstName.setText("");
            txtLastName.setText("");
            txtCountry.setText("");

            lblRegMessage.setForeground(UITheme.SUCCESS);
            lblRegMessage.setText("Account created! You can sign in now.");
        } else {
            lblRegMessage.setForeground(UITheme.ERROR);
            lblRegMessage.setText(error);
        }
    }
}
