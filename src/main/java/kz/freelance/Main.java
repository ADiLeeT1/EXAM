package kz.freelance;

import kz.freelance.app.AppLauncher;
import kz.freelance.ui.UiTheme;

import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            UiTheme.install();
            new AppLauncher().start();
        });
    }
}
