package ui;

import model.User;
import service.AuthService;

import javax.swing.*;
import java.awt.*;

public class LoginForm extends JFrame {

    private final JTextField loginField;
    private final JPasswordField passwordField;
    private final AuthService authService;

    public LoginForm() {
        authService = new AuthService();

        setTitle("Carsharing - Авторизация");
        setSize(420, 320);
        setMinimumSize(new Dimension(420, 320));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel mainPanel = new JPanel();
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(25, 35, 25, 35));
        mainPanel.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 0, 8, 0);

        JLabel titleLabel = new JLabel("Вход в систему", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));

        JLabel loginLabel = new JLabel("Логин");
        loginField = new JTextField();

        JLabel passwordLabel = new JLabel("Пароль");
        passwordField = new JPasswordField();

        JButton loginButton = new JButton("Войти");
        loginButton.setBackground(new Color(0, 89, 190));
        loginButton.setForeground(Color.WHITE);
        loginButton.setFocusPainted(false);

        gbc.gridx = 0;
        gbc.gridy = 0;
        mainPanel.add(titleLabel, gbc);

        gbc.gridy++;
        mainPanel.add(loginLabel, gbc);

        gbc.gridy++;
        mainPanel.add(loginField, gbc);

        gbc.gridy++;
        mainPanel.add(passwordLabel, gbc);

        gbc.gridy++;
        mainPanel.add(passwordField, gbc);

        gbc.gridy++;
        mainPanel.add(loginButton, gbc);

        loginButton.addActionListener(e -> authorize());

        add(mainPanel);
    }

    private void authorize() {
        String login = loginField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        if (login.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Поля Логин и Пароль обязательны для заполнения",
                    "Ошибка заполнения",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        try {
            User user = authService.findUserByLogin(login);

            if (user == null) {
                JOptionPane.showMessageDialog(
                        this,
                        "Вы ввели неверный логин или пароль. Пожалуйста проверьте ещё раз введенные данные",
                        "Ошибка авторизации",
                        JOptionPane.ERROR_MESSAGE
                );
                return;
            }

            if (user.isBlocked() || authService.isInactiveForMonth(user)) {
                authService.blockUser(user);

                JOptionPane.showMessageDialog(
                        this,
                        "Вы заблокированы. Обратитесь к администратору",
                        "Блокировка учетной записи",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            CaptchaForm captcha = new CaptchaForm(this);
            captcha.setVisible(true);

            if (!captcha.isCaptchaPassed()) {
                authService.increaseFailedAttempts(user);

                User updatedUser = authService.findUserByLogin(login);

                if (updatedUser != null && updatedUser.isBlocked()) {
                    JOptionPane.showMessageDialog(
                            this,
                            "Вы заблокированы. Обратитесь к администратору",
                            "Блокировка учетной записи",
                            JOptionPane.WARNING_MESSAGE
                    );
                }

                return;
            }

            if (!authService.checkPassword(user, password)) {
                authService.increaseFailedAttempts(user);

                User updatedUser = authService.findUserByLogin(login);

                if (updatedUser != null && updatedUser.isBlocked()) {
                    JOptionPane.showMessageDialog(
                            this,
                            "Вы заблокированы. Обратитесь к администратору",
                            "Блокировка учетной записи",
                            JOptionPane.WARNING_MESSAGE
                    );
                    return;
                }

                JOptionPane.showMessageDialog(
                        this,
                        "Вы ввели неверный логин или пароль. Пожалуйста проверьте ещё раз введенные данные",
                        "Ошибка авторизации",
                        JOptionPane.ERROR_MESSAGE
                );
                return;
            }

            authService.resetLoginData(user);

            JOptionPane.showMessageDialog(
                    this,
                    "Вы успешно авторизовались",
                    "Успешная авторизация",
                    JOptionPane.INFORMATION_MESSAGE
            );

            if (user.isFirstLogin()) {
                new ChangePasswordForm(user).setVisible(true);
            } else if ("Администратор".equals(user.getRole())) {
                new AdminForm().setVisible(true);
            } else {
                new UserForm(user).setVisible(true);
            }

            dispose();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Произошла ошибка при авторизации",
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE
            );
            ex.printStackTrace();
        }
    }
}