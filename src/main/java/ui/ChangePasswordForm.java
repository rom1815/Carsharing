package ui;

import model.User;
import service.AuthService;

import javax.swing.*;
import java.awt.*;

public class ChangePasswordForm extends JFrame {

    private final User user;
    private final AuthService authService;

    private final JPasswordField currentPasswordField;
    private final JPasswordField newPasswordField;
    private final JPasswordField confirmPasswordField;

    public ChangePasswordForm(User user) {
        this.user = user;
        this.authService = new AuthService();

        setTitle("Carsharing - Смена пароля");
        setSize(430, 330);
        setMinimumSize(new Dimension(430, 330));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(25, 35, 25, 35));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(7, 0, 7, 0);

        JLabel titleLabel = new JLabel("Смена пароля", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));

        JLabel currentPasswordLabel = new JLabel("Текущий пароль");
        currentPasswordField = new JPasswordField();

        JLabel newPasswordLabel = new JLabel("Новый пароль");
        newPasswordField = new JPasswordField();

        JLabel confirmPasswordLabel = new JLabel("Подтверждение нового пароля");
        confirmPasswordField = new JPasswordField();

        JButton changeButton = new JButton("Изменить пароль");
        changeButton.setBackground(new Color(0, 89, 190));
        changeButton.setForeground(Color.WHITE);
        changeButton.setFocusPainted(false);

        gbc.gridx = 0;
        gbc.gridy = 0;
        mainPanel.add(titleLabel, gbc);

        gbc.gridy++;
        mainPanel.add(currentPasswordLabel, gbc);

        gbc.gridy++;
        mainPanel.add(currentPasswordField, gbc);

        gbc.gridy++;
        mainPanel.add(newPasswordLabel, gbc);

        gbc.gridy++;
        mainPanel.add(newPasswordField, gbc);

        gbc.gridy++;
        mainPanel.add(confirmPasswordLabel, gbc);

        gbc.gridy++;
        mainPanel.add(confirmPasswordField, gbc);

        gbc.gridy++;
        mainPanel.add(changeButton, gbc);

        changeButton.addActionListener(e -> changePassword());

        add(mainPanel);
    }

    private void changePassword() {
        String currentPassword = new String(currentPasswordField.getPassword()).trim();
        String newPassword = new String(newPasswordField.getPassword()).trim();
        String confirmPassword = new String(confirmPasswordField.getPassword()).trim();

        if (currentPassword.isEmpty() || newPassword.isEmpty() || confirmPassword.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Все поля обязательны для заполнения",
                    "Ошибка заполнения",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        if (!authService.checkPassword(user, currentPassword)) {
            JOptionPane.showMessageDialog(
                    this,
                    "Текущий пароль введен неверно",
                    "Ошибка смены пароля",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(
                    this,
                    "Новый пароль и подтверждение не совпадают",
                    "Ошибка смены пароля",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        try {
            authService.changePassword(user, newPassword);

            JOptionPane.showMessageDialog(
                    this,
                    "Пароль успешно изменен",
                    "Успешная смена пароля",
                    JOptionPane.INFORMATION_MESSAGE
            );

            if ("Администратор".equals(user.getRole())) {
                new AdminForm().setVisible(true);
            } else {
                new UserForm(user).setVisible(true);
            }

            dispose();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Произошла ошибка при смене пароля",
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE
            );
            ex.printStackTrace();
        }
    }
}