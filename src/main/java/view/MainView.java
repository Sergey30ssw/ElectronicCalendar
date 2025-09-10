package view;

import controller.MainController;
import javax.swing.*;
import java.awt.*;

public class MainView extends JFrame {
    private MainController mainController;
    private JTabbedPane tabbedPane;

    public MainView(MainController mainController) {
        this.mainController = mainController;
        initializeUI();
    }

    private void initializeUI() {
        setTitle("Электронный календарь");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);

        tabbedPane = new JTabbedPane();

        // Добавление вкладок
        tabbedPane.addTab("Календарь", new CalendarView(mainController));
        tabbedPane.addTab("События", new EventView(mainController));
        tabbedPane.addTab("Задачи", new TaskView(mainController));

        add(tabbedPane, BorderLayout.CENTER);

        // Меню
        JMenuBar menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("Файл");
        JMenuItem exitItem = new JMenuItem("Выход");
        exitItem.addActionListener(e -> System.exit(0));
        fileMenu.add(exitItem);

        JMenu profileMenu = new JMenu("Профиль");
        JMenuItem profileItem = new JMenuItem("Редактировать профиль");
        profileItem.addActionListener(e -> showProfileDialog());
        profileMenu.add(profileItem);

        menuBar.add(fileMenu);
        menuBar.add(profileMenu);
        setJMenuBar(menuBar);
    }

    private void showProfileDialog() {
        // Реализация диалога редактирования профиля
        JTextField usernameField = new JTextField(mainController.getAuthController().getCurrentUser().getUsername());
        JPasswordField passwordField = new JPasswordField();
        JTextField emailField = new JTextField(mainController.getAuthController().getCurrentUser().getEmail());

        JPanel panel = new JPanel(new GridLayout(3, 2));
        panel.add(new JLabel("Имя пользователя:"));
        panel.add(usernameField);
        panel.add(new JLabel("Новый пароль:"));
        panel.add(passwordField);
        panel.add(new JLabel("Email:"));
        panel.add(emailField);

        int result = JOptionPane.showConfirmDialog(this, panel, "Редактирование профиля",
                JOptionPane.OK_CANCEL_OPTION);

        if (result == JOptionPane.OK_OPTION) {
            String newPassword = new String(passwordField.getPassword());
            if (newPassword.isEmpty()) {
                newPassword = null;
            }

            boolean success = mainController.getAuthController().updateProfile(
                    usernameField.getText(), newPassword, emailField.getText());

            if (success) {
                JOptionPane.showMessageDialog(this, "Профиль обновлен");
            } else {
                JOptionPane.showMessageDialog(this, "Ошибка обновления профиля");
            }
        }
    }
}