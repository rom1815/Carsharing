package ui;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CaptchaForm extends JDialog {

    private final List<Integer> currentOrder = new ArrayList<>();
    private final JButton[] puzzleButtons = new JButton[4];

    private int firstSelectedIndex = -1;
    private boolean captchaPassed = false;

    public CaptchaForm(JFrame parent) {
        super(parent, "Проверка капчи", true);

        setSize(430, 430);
        setLocationRelativeTo(parent);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        mainPanel.setBackground(Color.WHITE);

        JLabel titleLabel = new JLabel("Соберите изображение", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));

        JLabel infoLabel = new JLabel(
                "Нажмите на два фрагмента, чтобы поменять их местами",
                SwingConstants.CENTER
        );
        infoLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JPanel topPanel = new JPanel(new GridLayout(2, 1));
        topPanel.setBackground(Color.WHITE);
        topPanel.add(titleLabel);
        topPanel.add(infoLabel);

        JPanel puzzlePanel = new JPanel(new GridLayout(2, 2, 5, 5));
        puzzlePanel.setBackground(Color.WHITE);

        for (int i = 1; i <= 4; i++) {
            currentOrder.add(i);
        }

        Collections.shuffle(currentOrder);

        for (int i = 0; i < 4; i++) {
            JButton button = new JButton();
            button.setFocusPainted(false);

            final int index = i;
            button.addActionListener(e -> selectFragment(index));

            puzzleButtons[i] = button;
            puzzlePanel.add(button);
        }

        updateImages();

        JButton checkButton = new JButton("Проверить");
        checkButton.setBackground(new Color(0, 89, 190));
        checkButton.setForeground(Color.WHITE);
        checkButton.setFocusPainted(false);
        checkButton.setFont(new Font("Segoe UI", Font.BOLD, 14));

        checkButton.addActionListener(e -> checkCaptcha());

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(puzzlePanel, BorderLayout.CENTER);
        mainPanel.add(checkButton, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private void selectFragment(int index) {
        if (firstSelectedIndex == -1) {
            firstSelectedIndex = index;
            puzzleButtons[index].setBorder(BorderFactory.createLineBorder(Color.BLUE, 3));
        } else {
            Collections.swap(currentOrder, firstSelectedIndex, index);

            puzzleButtons[firstSelectedIndex].setBorder(UIManager.getBorder("Button.border"));
            firstSelectedIndex = -1;

            updateImages();
        }
    }

    private void updateImages() {
        for (int i = 0; i < 4; i++) {
            int imageNumber = currentOrder.get(i);

            ImageIcon icon = new ImageIcon(
                    getClass().getResource("/" + imageNumber + ".png")
            );

            Image scaledImage = icon.getImage().getScaledInstance(
                    160,
                    120,
                    Image.SCALE_SMOOTH
            );

            puzzleButtons[i].setIcon(new ImageIcon(scaledImage));
        }
    }

    private void checkCaptcha() {
        boolean correct =
                currentOrder.get(0) == 1 &&
                        currentOrder.get(1) == 2 &&
                        currentOrder.get(2) == 3 &&
                        currentOrder.get(3) == 4;

        if (correct) {
            captchaPassed = true;

            JOptionPane.showMessageDialog(
                    this,
                    "Капча успешно пройдена",
                    "Проверка капчи",
                    JOptionPane.INFORMATION_MESSAGE
            );

            dispose();
        } else {
            captchaPassed = false;

            JOptionPane.showMessageDialog(
                    this,
                    "Изображение собрано неверно",
                    "Ошибка капчи",
                    JOptionPane.ERROR_MESSAGE
            );

            dispose();
        }
    }

    public boolean isCaptchaPassed() {
        return captchaPassed;
    }
}