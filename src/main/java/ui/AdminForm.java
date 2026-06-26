package ui;

import service.AuthService;

import javax.swing.*;
import java.awt.*;

public class AdminForm extends JFrame {

    private final AuthService authService;

    private final JTextField fullNameField;
    private final JTextField phoneField;
    private final JTextField emailField;
    private final JTextField loginField;
    private final JPasswordField passwordField;
    private final JComboBox<String> roleBox;
    private final JTextField driverLicenseField;

    private final JTextField unblockLoginField;

    private final JTextField editLoginField;
    private final JTextField editFullNameField;
    private final JTextField editPhoneField;
    private final JTextField editEmailField;
    private final JComboBox<String> editRoleBox;
    private final JTextField editDriverLicenseField;

    public AdminForm() {
        authService = new AuthService();

        setTitle("Carsharing - Панель администратора");
        setSize(780, 560);
        setMinimumSize(new Dimension(780, 560));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));
        mainPanel.setBackground(Color.WHITE);

        JLabel titleLabel = new JLabel("Панель администратора");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));

        JTabbedPane tabbedPane = new JTabbedPane();

        fullNameField = new JTextField();
        phoneField = new JTextField();
        emailField = new JTextField();
        loginField = new JTextField();
        passwordField = new JPasswordField();
        roleBox = new JComboBox<>(new String[]{"Пользователь", "Администратор"});
        driverLicenseField = new JTextField();

        JPanel addUserPanel = createAddUserPanel();

        unblockLoginField = new JTextField();
        JPanel unblockPanel = createUnblockPanel();

        editLoginField = new JTextField();
        editFullNameField = new JTextField();
        editPhoneField = new JTextField();
        editEmailField = new JTextField();
        editRoleBox = new JComboBox<>(new String[]{"Пользователь", "Администратор"});
        editDriverLicenseField = new JTextField();

        JPanel editPanel = createEditUserPanel();

        tabbedPane.addTab("Добавление пользователя", addUserPanel);
        tabbedPane.addTab("Редактирование пользователя", editPanel);
        tabbedPane.addTab("Снятие блокировки", unblockPanel);

        mainPanel.add(titleLabel, BorderLayout.NORTH);
        mainPanel.add(tabbedPane, BorderLayout.CENTER);

        add(mainPanel);
    }

    private JPanel createAddUserPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        GridBagConstraints gbc = createConstraints();

        addRow(panel, gbc, 0, "ФИО", fullNameField);
        addRow(panel, gbc, 1, "Телефон", phoneField);
        addRow(panel, gbc, 2, "Email", emailField);
        addRow(panel, gbc, 3, "Логин", loginField);
        addRow(panel, gbc, 4, "Пароль", passwordField);
        addRow(panel, gbc, 5, "Роль", roleBox);
        addRow(panel, gbc, 6, "Водительское удостоверение", driverLicenseField);

        JButton addButton = createBlueButton("Добавить пользователя");

        gbc.gridx = 1;
        gbc.gridy = 7;
        panel.add(addButton, gbc);

        addButton.addActionListener(e -> addUser());

        return panel;
    }

    private JPanel createEditUserPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        GridBagConstraints gbc = createConstraints();

        addRow(panel, gbc, 0, "Логин редактируемого пользователя", editLoginField);
        addRow(panel, gbc, 1, "Новое ФИО", editFullNameField);
        addRow(panel, gbc, 2, "Новый телефон", editPhoneField);
        addRow(panel, gbc, 3, "Новый email", editEmailField);
        addRow(panel, gbc, 4, "Новая роль", editRoleBox);
        addRow(panel, gbc, 5, "Новое водительское удостоверение", editDriverLicenseField);

        JButton editButton = createBlueButton("Сохранить изменения");

        gbc.gridx = 1;
        gbc.gridy = 6;
        panel.add(editButton, gbc);

        editButton.addActionListener(e -> updateUser());

        return panel;
    }

    private JPanel createUnblockPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        GridBagConstraints gbc = createConstraints();

        addRow(panel, gbc, 0, "Логин пользователя", unblockLoginField);

        JButton unblockButton = createBlueButton("Снять блокировку");

        gbc.gridx = 1;
        gbc.gridy = 1;
        panel.add(unblockButton, gbc);

        unblockButton.addActionListener(e -> unblockUser());

        return panel;
    }

    private GridBagConstraints createConstraints() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 6, 6, 6);
        return gbc;
    }

    private JButton createBlueButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(new Color(0, 89, 190));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        return button;
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String label, JComponent component) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.3;
        panel.add(new JLabel(label), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.7;
        panel.add(component, gbc);
    }

    private void addUser() {
        String fullName = fullNameField.getText().trim();
        String phone = phoneField.getText().trim();
        String email = emailField.getText().trim();
        String login = loginField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();
        String role = roleBox.getSelectedItem().toString();
        String driverLicense = driverLicenseField.getText().trim();

        if (fullName.isEmpty() || phone.isEmpty() || email.isEmpty()
                || login.isEmpty() || password.isEmpty() || driverLicense.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Все поля обязательны для заполнения",
                    "Ошибка заполнения",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        try {
            if (authService.loginExists(login)) {
                JOptionPane.showMessageDialog(
                        this,
                        "Пользователь с указанным логином уже существует",
                        "Ошибка добавления",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            authService.addUser(fullName, phone, email, login, password, role, driverLicense);

            JOptionPane.showMessageDialog(
                    this,
                    "Пользователь успешно добавлен",
                    "Добавление пользователя",
                    JOptionPane.INFORMATION_MESSAGE
            );

            clearAddFields();

        } catch (Exception ex) {
            showError("Произошла ошибка при добавлении пользователя");
            ex.printStackTrace();
        }
    }

    private void updateUser() {
        String login = editLoginField.getText().trim();
        String fullName = editFullNameField.getText().trim();
        String phone = editPhoneField.getText().trim();
        String email = editEmailField.getText().trim();
        String role = editRoleBox.getSelectedItem().toString();
        String driverLicense = editDriverLicenseField.getText().trim();

        if (login.isEmpty() || fullName.isEmpty() || phone.isEmpty()
                || email.isEmpty() || driverLicense.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Все поля обязательны для заполнения",
                    "Ошибка заполнения",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        try {
            if (!authService.loginExists(login)) {
                JOptionPane.showMessageDialog(
                        this,
                        "Пользователь с указанным логином не найден",
                        "Ошибка редактирования",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            authService.updateUser(login, fullName, phone, email, role, driverLicense);

            JOptionPane.showMessageDialog(
                    this,
                    "Данные пользователя успешно изменены",
                    "Редактирование пользователя",
                    JOptionPane.INFORMATION_MESSAGE
            );

            clearEditFields();

        } catch (Exception ex) {
            showError("Произошла ошибка при редактировании пользователя");
            ex.printStackTrace();
        }
    }

    private void unblockUser() {
        String login = unblockLoginField.getText().trim();

        if (login.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Введите логин пользователя",
                    "Ошибка заполнения",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        try {
            if (!authService.loginExists(login)) {
                JOptionPane.showMessageDialog(
                        this,
                        "Пользователь с указанным логином не найден",
                        "Ошибка",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            authService.unblockUser(login);

            JOptionPane.showMessageDialog(
                    this,
                    "Блокировка пользователя снята",
                    "Снятие блокировки",
                    JOptionPane.INFORMATION_MESSAGE
            );

            unblockLoginField.setText("");

        } catch (Exception ex) {
            showError("Произошла ошибка при снятии блокировки");
            ex.printStackTrace();
        }
    }

    private void clearAddFields() {
        fullNameField.setText("");
        phoneField.setText("");
        emailField.setText("");
        loginField.setText("");
        passwordField.setText("");
        driverLicenseField.setText("");
        roleBox.setSelectedIndex(0);
    }

    private void clearEditFields() {
        editLoginField.setText("");
        editFullNameField.setText("");
        editPhoneField.setText("");
        editEmailField.setText("");
        editDriverLicenseField.setText("");
        editRoleBox.setSelectedIndex(0);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(
                this,
                message,
                "Ошибка",
                JOptionPane.ERROR_MESSAGE
        );
    }
}