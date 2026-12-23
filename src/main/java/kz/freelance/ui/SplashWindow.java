package kz.freelance.ui;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JWindow;
import java.awt.BorderLayout;
import java.awt.Color;

/** Окно-заставка, пока идёт подключение к базе. */
public class SplashWindow extends JWindow {
    private final JLabel message = new JLabel("Запуск…");

    public SplashWindow() {
        JLabel title = new JLabel("FREELANCE PLATFORM");
        title.setFont(UiTheme.TITLE_FONT);
        title.setForeground(Color.WHITE);
        message.setForeground(UiTheme.PRIMARY_LIGHT);

        JProgressBar progress = new JProgressBar();
        progress.setIndeterminate(true);

        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(UiTheme.NAVY);
        panel.setBorder(BorderFactory.createEmptyBorder(28, 32, 28, 32));
        panel.add(title, BorderLayout.NORTH);
        panel.add(message, BorderLayout.CENTER);
        panel.add(progress, BorderLayout.SOUTH);

        setContentPane(panel);
        setSize(400, 150);
        setLocationRelativeTo(null);
    }

    public void setMessage(String text) {
        message.setText(text);
    }
}
