package kz.freelance.ui;

import kz.freelance.app.AppContext;
import kz.freelance.config.DatabaseManager;
import kz.freelance.model.Role;
import kz.freelance.thread.BackgroundTask;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import java.awt.Color;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/** Окно входа и регистрации. */
public class LoginFrame extends JFrame {
    private final AppContext context;
    private final JTextField emailField = new JTextField(22);
    private final JPasswordField passwordField = new JPasswordField(22);
    private final JButton loginButton = UiTheme.primaryButton("Войти");

    public LoginFrame(AppContext context) {
        super("Freelance Platform — вход");
        this.context = context;

        JButton registerButton = UiTheme.secondaryButton("Создать аккаунт");
        loginButton.addActionListener(e -> login());
        passwordField.addActionListener(e -> login());
        registerButton.addActionListener(e -> register());

        JPanel root = new JPanel(new GridBagLayout());
        root.setBackground(UiTheme.NAVY);
        root.add(createCard(registerButton));

        setContentPane(root);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 420);
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private JPanel createCard(JButton registerButton) {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createEmptyBorder(24, 30, 24, 30));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("FREELANCE PLATFORM", SwingConstants.CENTER);
        title.setFont(UiTheme.TITLE_FONT);
        title.setForeground(new Color(30, 64, 175));
        JLabel subtitle = UiTheme.hint("Платформа фриланс-услуг");
        subtitle.setHorizontalAlignment(SwingConstants.CENTER);

        c.gridx = 0;
        c.gridy = 0;
        c.gridwidth = 2;
        card.add(title, c);
        c.gridy = 1;
        card.add(subtitle, c);

        c.gridwidth = 1;
        c.gridy = 2;
        card.add(new JLabel("Email"), c);
        c.gridx = 1;
        card.add(emailField, c);
        c.gridx = 0;
        c.gridy = 3;
        card.add(new JLabel("Пароль"), c);
        c.gridx = 1;
        card.add(passwordField, c);

        c.gridx = 0;
        c.gridy = 4;
        card.add(registerButton, c);
        c.gridx = 1;
        card.add(loginButton, c);

        c.gridx = 0;
        c.gridy = 5;
        c.gridwidth = 2;
        JLabel demo = UiTheme.hint("Демо: client@demo.kz или freelancer@demo.kz, пароль demo123");
        demo.setHorizontalAlignment(SwingConstants.CENTER);
        card.add(demo, c);
        c.gridy = 6;
        JLabel database = UiTheme.hint("База: " + DatabaseManager.getInstance().getDatabaseName());
        database.setHorizontalAlignment(SwingConstants.CENTER);
        card.add(database, c);
        return card;
    }

    private void login() {
        String email = emailField.getText();
        String password = new String(passwordField.getPassword());
        loginButton.setEnabled(false);
        loginButton.setText("Вход…");
        BackgroundTask.execute(() -> context.getAuthService().login(email, password), account -> {
            new MainFrame(context, account).setVisible(true);
            dispose();
        }, error -> {
            loginButton.setEnabled(true);
            loginButton.setText("Войти");
            JOptionPane.showMessageDialog(this, error.getMessage(), "Вход не выполнен", JOptionPane.WARNING_MESSAGE);
        });
    }

    private void register() {
        JTextField nameField = new JTextField();
        JTextField mailField = new JTextField(emailField.getText());
        JPasswordField passField = new JPasswordField();
        JComboBox<Role> roleBox = new JComboBox<>(Role.values());
        Object[] fields = {"Имя и фамилия", nameField, "Email", mailField,
                "Пароль (не короче 6 символов)", passField, "Кто вы?", roleBox};
        int answer = JOptionPane.showConfirmDialog(this, fields, "Регистрация",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (answer != JOptionPane.OK_OPTION) {
            return;
        }
        String name = nameField.getText();
        String email = mailField.getText();
        String password = new String(passField.getPassword());
        Role role = (Role) roleBox.getSelectedItem();
        BackgroundTask.execute(() -> context.getAuthService().register(name, email, password, role), account -> {
            emailField.setText(account.getEmail());
            passwordField.setText("");
            JOptionPane.showMessageDialog(this, "Аккаунт создан: " + account + ".\nТеперь введите пароль и нажмите «Войти».");
        }, error -> JOptionPane.showMessageDialog(this, error.getMessage(), "Регистрация не выполнена",
                JOptionPane.WARNING_MESSAGE));
    }
}
