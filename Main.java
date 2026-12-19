package quizapp;

import quizapp.service.DataStore;
import quizapp.ui.LoginFrame;
import quizapp.ui.Theme;

import javax.swing.SwingUtilities;

/** Entry point: loads saved data, applies the theme and opens the login window. */
public class Main {
    public static void main(String[] args) {
        DataStore.get();
        SwingUtilities.invokeLater(() -> {
            Theme.install();
            new LoginFrame().setVisible(true);
        });
    }
}
