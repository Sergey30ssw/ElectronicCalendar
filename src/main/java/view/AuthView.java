package view;

import controller.AuthController;
import javax.swing.*;
import java.awt.*;

public class AuthView extends JFrame {
    private AuthController authController;
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JTextField emailField;
    private JButton loginButton;
    private JButton registerButton;
    private Runnable loginSuccessListener;

    public AuthView(AuthController authController) {
        this.authController = authController;
        initializeUI();

        // Проверяем соединение с базой данных при запуске
        if (!authController.isDatabaseConnected()) {
            JOptionPane.showMessageDialog(this,
                    "Ошибка соединения с базой данных. Проверьте права доступа.",
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void initializeUI() {
        setTitle("Электронный календарь - Авторизация");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400, 300);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel panel = new JPanel(new GridLayout(4, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        panel.add(new JLabel("Имя пользователя:"));
        usernameField = new JTextField();
        panel.add(usernameField);

        panel.add(new JLabel("Пароль:"));
        passwordField = new JPasswordField();
        panel.add(passwordField);

        panel.add(new JLabel("Email (для регистрации):"));
        emailField = new JTextField();
        panel.add(emailField);

        // Добавляем пустые ячейки для выравнивания
        panel.add(new JLabel(""));
        panel.add(new JLabel(""));

        loginButton = new JButton("Войти");
        registerButton = new JButton("Зарегистрироваться");

        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        buttonPanel.add(loginButton);
        buttonPanel.add(registerButton);

        mainPanel.add(panel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);

        setupEventListeners();
    }

    private void setupEventListeners() {
        loginButton.addActionListener(e -> handleLogin());
        registerButton.addActionListener(e -> handleRegister());

        // Добавляем обработку нажатия Enter в полях ввода
        usernameField.addActionListener(e -> handleLogin());
        passwordField.addActionListener(e -> handleLogin());
        emailField.addActionListener(e -> handleRegister());
    }

    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Заполните все поля для входа",
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!authController.isDatabaseConnected()) {
            JOptionPane.showMessageDialog(this,
                    "Нет соединения с базой данных",
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (authController.login(username, password)) {
            JOptionPane.showMessageDialog(this,
                    "Вход выполнен успешно",
                    "Успех",
                    JOptionPane.INFORMATION_MESSAGE);

            // Вызываем колбэк успешного входа
            if (loginSuccessListener != null) {
                loginSuccessListener.run();
            }
        } else {
            JOptionPane.showMessageDialog(this,
                    "Неверные учетные данные",
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleRegister() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();
        String email = emailField.getText().trim();

        if (username.isEmpty() || password.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Заполните все поля для регистрации",
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!authController.isDatabaseConnected()) {
            JOptionPane.showMessageDialog(this,
                    "Нет соединения с базой данных",
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (authController.register(username, password, email)) {
            JOptionPane.showMessageDialog(this,
                    "Регистрация выполнена успешно. Теперь вы можете войти.",
                    "Успех",
                    JOptionPane.INFORMATION_MESSAGE);

            // Очищаем поле email после успешной регистрации
            emailField.setText("");
        } else {
            JOptionPane.showMessageDialog(this,
                    "Ошибка регистрации. Возможно, пользователь с таким именем или email уже существует.",
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public void setLoginSuccessListener(Runnable listener) {
        this.loginSuccessListener = listener;
    }

    public void clearFields() {
        usernameField.setText("");
        passwordField.setText("");
        emailField.setText("");
    }

    public void showWindow() {
        setVisible(true);
        usernameField.requestFocus();
    }
}