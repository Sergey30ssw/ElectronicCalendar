import controller.MainController;
import view.AuthView;
import view.MainView;
import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("Ошибка установки системного Look and Feel");
        }

        SwingUtilities.invokeLater(() -> {
            MainController mainController = new MainController();

            AuthView authView = new AuthView(mainController.getAuthController());
            authView.setVisible(true);

            // Добавляем слушатель для успешной авторизации
            authView.setLoginSuccessListener(() -> {
                authView.dispose();
                mainController.initializeNotifications();
                MainView mainView = new MainView(mainController);
                mainView.setVisible(true);
            });
        });
    }
}