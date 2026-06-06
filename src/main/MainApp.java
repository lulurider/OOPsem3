package main;

import java.awt.EventQueue;
import javax.swing.UIManager;

public class MainApp {

    public static void main(String[] args) {
        if (args.length > 0 && args[0].equals("--console")) {
            new CompetitorManager().start();
            return;
        }

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        EventQueue.invokeLater(() -> new LoginRegisterFrame().setVisible(true));
    }
}
