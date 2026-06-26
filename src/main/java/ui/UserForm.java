package ui;

import model.User;

import javax.swing.*;

public class UserForm extends JFrame {
    public UserForm(User user) {
        setTitle("Рабочий стол пользователя");
        setSize(600, 350);
        setLocationRelativeTo(null);
        add(new JLabel("Добро пожаловать, " + user.getFullName(), SwingConstants.CENTER));
    }
}