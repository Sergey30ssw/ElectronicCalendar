package view;

import controller.MainController;
import model.Task;
import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

public class TaskView extends JPanel {
    private MainController mainController;
    private JList<Task> taskList;
    private DefaultListModel<Task> listModel;
    private JComboBox<String> filterCombo;

    public TaskView(MainController mainController) {
        this.mainController = mainController;
        initializeUI();
        loadTasks();
    }

    private void initializeUI() {
        setLayout(new BorderLayout());

        // Панель управления
        JPanel controlPanel = new JPanel(new FlowLayout());
        JButton addButton = new JButton("Добавить");
        JButton editButton = new JButton("Редактировать");
        JButton deleteButton = new JButton("Удалить");
        JButton completeButton = new JButton("Отметить выполненной");

        filterCombo = new JComboBox<>(new String[]{"Все", "Высокий приоритет", "Средний приоритет", "Низкий приоритет", "Просроченные"});

        controlPanel.add(addButton);
        controlPanel.add(editButton);
        controlPanel.add(deleteButton);
        controlPanel.add(completeButton);
        controlPanel.add(new JLabel("Фильтр:"));
        controlPanel.add(filterCombo);

        add(controlPanel, BorderLayout.NORTH);

        // Список задач
        listModel = new DefaultListModel<>();
        taskList = new JList<>(listModel);
        taskList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        add(new JScrollPane(taskList), BorderLayout.CENTER);

        // Обработчики событий
        addButton.addActionListener(e -> showAddTaskDialog());
        editButton.addActionListener(e -> showEditTaskDialog());
        deleteButton.addActionListener(e -> deleteSelectedTask());
        completeButton.addActionListener(e -> toggleTaskCompletion());
        filterCombo.addActionListener(e -> filterTasks());
    }

    private void loadTasks() {
        listModel.clear();
        List<Task> tasks = mainController.getTaskController().getUserTasks();
        for (Task task : tasks) {
            listModel.addElement(task);
        }
    }

    private void filterTasks() {
        String filter = (String) filterCombo.getSelectedItem();
        listModel.clear();

        List<Task> tasks;
        switch (filter) {
            case "Высокий приоритет":
                tasks = mainController.getTaskController().getTasksByPriority(2);
                break;
            case "Средний приоритет":
                tasks = mainController.getTaskController().getTasksByPriority(1);
                break;
            case "Низкий приоритет":
                tasks = mainController.getTaskController().getTasksByPriority(0);
                break;
            case "Просроченные":
                tasks = mainController.getTaskController().getUserTasks().stream()
                        .filter(Task::isOverdue)
                        .toList();
                break;
            default:
                tasks = mainController.getTaskController().getUserTasks();
        }

        for (Task task : tasks) {
            listModel.addElement(task);
        }
    }

    private void showAddTaskDialog() {
        JTextField titleField = new JTextField();
        JTextArea descriptionArea = new JTextArea(5, 20);
        JComboBox<String> priorityCombo = new JComboBox<>(new String[]{"Низкий", "Средний", "Высокий"});
        JTextField deadlineField = new JTextField(LocalDate.now().toString());
        JTextField categoryField = new JTextField();

        JPanel panel = new JPanel(new GridLayout(5, 2));
        panel.add(new JLabel("Название:"));
        panel.add(titleField);
        panel.add(new JLabel("Описание:"));
        panel.add(new JScrollPane(descriptionArea));
        panel.add(new JLabel("Приоритет:"));
        panel.add(priorityCombo);
        panel.add(new JLabel("Дедлайн:"));
        panel.add(deadlineField);
        panel.add(new JLabel("Категория:"));
        panel.add(categoryField);

        int result = JOptionPane.showConfirmDialog(this, panel, "Добавить задачу",
                JOptionPane.OK_CANCEL_OPTION);

        if (result == JOptionPane.OK_OPTION) {
            try {
                LocalDate deadline = LocalDate.parse(deadlineField.getText());
                int priority = priorityCombo.getSelectedIndex();

                boolean success = mainController.getTaskController().addTask(
                        titleField.getText(),
                        descriptionArea.getText(),
                        priority,
                        deadline,
                        categoryField.getText()
                );

                if (success) {
                    loadTasks();
                    JOptionPane.showMessageDialog(this, "Задача добавлена");
                } else {
                    JOptionPane.showMessageDialog(this, "Ошибка добавления задачи");
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Ошибка формата даты");
            }
        }
    }

    private void showEditTaskDialog() {
        Task selected = taskList.getSelectedValue();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Выберите задачу для редактирования");
            return;
        }

        // Аналогично showAddTaskDialog, но с предзаполненными значениями
        JOptionPane.showMessageDialog(this, "Редактирование задачи (заглушка)");
    }

    private void deleteSelectedTask() {
        Task selected = taskList.getSelectedValue();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Выберите задачу для удаления");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Удалить задачу '" + selected.getTitle() + "'?",
                "Подтверждение удаления", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = mainController.getTaskController().deleteTask(selected.getId());
            if (success) {
                loadTasks();
                JOptionPane.showMessageDialog(this, "Задача удалена");
            } else {
                JOptionPane.showMessageDialog(this, "Ошибка удаления задачи");
            }
        }
    }

    private void toggleTaskCompletion() {
        Task selected = taskList.getSelectedValue();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Выберите задачу");
            return;
        }

        boolean newCompletedState = !selected.isCompleted();
        boolean success = mainController.getTaskController().markTaskCompleted(
                selected.getId(), newCompletedState);

        if (success) {
            loadTasks();
            JOptionPane.showMessageDialog(this, "Статус задачи обновлен");
        } else {
            JOptionPane.showMessageDialog(this, "Ошибка обновления статуса");
        }
    }
}