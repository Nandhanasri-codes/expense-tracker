package expensetracker.main;

import expensetracker.ui.LoginForm;

import javax.swing.SwingUtilities;

public class MainApp {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginForm());
    }
}

