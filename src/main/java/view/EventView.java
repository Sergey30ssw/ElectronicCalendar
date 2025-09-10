package view;

import controller.MainController;
import model.Event;
import javax.swing.*;
import java.awt.*;
import java.time.LocalDateTime;
import java.util.List;

public class EventView extends JPanel {
    private MainController mainController;
    private JList<Event> eventList;
    private DefaultListModel<Event> listModel;
    private JTextField searchField;

    public EventView(MainController mainController) {
        this.mainController = mainController;
        initializeUI();
        loadEvents();
    }

    private void initializeUI() {
        setLayout(new BorderLayout());

        // Панель управления
        JPanel controlPanel = new JPanel(new FlowLayout());
        JButton addButton = new JButton("Добавить");
        JButton editButton = new JButton("Редактировать");
        JButton deleteButton = new JButton("Удалить");

        searchField = new JTextField(20);
        JButton searchButton = new JButton("Поиск");

        controlPanel.add(addButton);
        controlPanel.add(editButton);
        controlPanel.add(deleteButton);
        controlPanel.add(new JLabel("Поиск:"));
        controlPanel.add(searchField);
        controlPanel.add(searchButton);

        add(controlPanel, BorderLayout.NORTH);

        // Список событий
        listModel = new DefaultListModel<>();
        eventList = new JList<>(listModel);
        eventList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        add(new JScrollPane(eventList), BorderLayout.CENTER);

        // Обработчики событий
        addButton.addActionListener(e -> showAddEventDialog());
        editButton.addActionListener(e -> showEditEventDialog());
        deleteButton.addActionListener(e -> deleteSelectedEvent());
        searchButton.addActionListener(e -> searchEvents());
    }

    private void loadEvents() {
        listModel.clear();
        List<Event> events = mainController.getEventController().getUserEvents();
        for (Event event : events) {
            listModel.addElement(event);
        }
    }

    private void showAddEventDialog() {
        JTextField titleField = new JTextField();
        JTextArea descriptionArea = new JTextArea(5, 20);
        JTextField startTimeField = new JTextField(LocalDateTime.now().toString());
        JTextField endTimeField = new JTextField(LocalDateTime.now().plusHours(1).toString());
        JTextField categoryField = new JTextField();
        JCheckBox reminderCheckbox = new JCheckBox("Напоминание");

        JPanel panel = new JPanel(new GridLayout(6, 2));
        panel.add(new JLabel("Название:"));
        panel.add(titleField);
        panel.add(new JLabel("Описание:"));
        panel.add(new JScrollPane(descriptionArea));
        panel.add(new JLabel("Начало:"));
        panel.add(startTimeField);
        panel.add(new JLabel("Окончание:"));
        panel.add(endTimeField);
        panel.add(new JLabel("Категория:"));
        panel.add(categoryField);
        panel.add(new JLabel(""));
        panel.add(reminderCheckbox);

        int result = JOptionPane.showConfirmDialog(this, panel, "Добавить событие",
                JOptionPane.OK_CANCEL_OPTION);

        if (result == JOptionPane.OK_OPTION) {
            try {
                LocalDateTime startTime = LocalDateTime.parse(startTimeField.getText());
                LocalDateTime endTime = LocalDateTime.parse(endTimeField.getText());

                boolean success = mainController.getEventController().addEvent(
                        titleField.getText(),
                        descriptionArea.getText(),
                        startTime,
                        endTime,
                        categoryField.getText(),
                        reminderCheckbox.isSelected()
                );

                if (success) {
                    loadEvents();
                    JOptionPane.showMessageDialog(this, "Событие добавлено");
                } else {
                    JOptionPane.showMessageDialog(this, "Ошибка добавления события");
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Ошибка формата времени");
            }
        }
    }

    private void showEditEventDialog() {
        Event selected = eventList.getSelectedValue();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Выберите событие для редактирования");
            return;
        }

        // Аналогично showAddEventDialog, но с предзаполненными значениями
        JOptionPane.showMessageDialog(this, "Редактирование события (заглушка)");
    }

    private void deleteSelectedEvent() {
        Event selected = eventList.getSelectedValue();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Выберите событие для удаления");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Удалить событие '" + selected.getTitle() + "'?",
                "Подтверждение удаления", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = mainController.getEventController().deleteEvent(selected.getId());
            if (success) {
                loadEvents();
                JOptionPane.showMessageDialog(this, "Событие удалено");
            } else {
                JOptionPane.showMessageDialog(this, "Ошибка удаления события");
            }
        }
    }

    private void searchEvents() {
        String searchTerm = searchField.getText();
        if (searchTerm.isEmpty()) {
            loadEvents();
            return;
        }

        listModel.clear();
        List<Event> events = mainController.getEventController().searchEvents(searchTerm);
        for (Event event : events) {
            listModel.addElement(event);
        }
    }
}