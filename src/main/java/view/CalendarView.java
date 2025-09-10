package view;

import controller.MainController;
import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;

public class CalendarView extends JPanel {
    private MainController mainController;
    private JComboBox<String> viewTypeCombo;
    private JPanel calendarPanel;
    private JLabel monthYearLabel;
    private LocalDate currentDate;

    public CalendarView(MainController mainController) {
        this.mainController = mainController;
        this.currentDate = LocalDate.now();
        initializeUI();
    }

    private void initializeUI() {
        setLayout(new BorderLayout());

        // Панель управления
        JPanel controlPanel = new JPanel(new FlowLayout());
        viewTypeCombo = new JComboBox<>(new String[]{"День", "Неделя", "Месяц"});
        controlPanel.add(new JLabel("Вид:"));
        controlPanel.add(viewTypeCombo);

        JButton prevButton = new JButton("←");
        JButton nextButton = new JButton("→");
        JButton todayButton = new JButton("Сегодня");

        monthYearLabel = new JLabel("", SwingConstants.CENTER);
        monthYearLabel.setFont(new Font("Arial", Font.BOLD, 16));

        controlPanel.add(prevButton);
        controlPanel.add(todayButton);
        controlPanel.add(nextButton);
        controlPanel.add(monthYearLabel);

        add(controlPanel, BorderLayout.NORTH);

        // Панель календаря
        calendarPanel = new JPanel();
        add(new JScrollPane(calendarPanel), BorderLayout.CENTER);

        // Обработчики событий
        viewTypeCombo.addActionListener(e -> updateCalendarView());
        prevButton.addActionListener(e -> navigate(-1));
        nextButton.addActionListener(e -> navigate(1));
        todayButton.addActionListener(e -> showToday());

        updateCalendarView();
    }

    private void updateCalendarView() {
        String viewType = (String) viewTypeCombo.getSelectedItem();

        switch (viewType) {
            case "Месяц":
                showMonthView();
                break;
            case "Неделя":
                showWeekView();
                break;
            case "День":
                showDayView();
                break;
        }
    }

    private void showMonthView() {
        YearMonth currentMonth = YearMonth.from(currentDate);
        LocalDate firstOfMonth = currentMonth.atDay(1);

        calendarPanel.removeAll();
        calendarPanel.setLayout(new GridLayout(0, 7, 5, 5));

        // Обновляем заголовок
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMMM yyyy");
        monthYearLabel.setText(currentMonth.format(formatter));

        // Заголовки дней недели
        String[] daysOfWeek = {"Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс"};
        for (String day : daysOfWeek) {
            JLabel dayLabel = new JLabel(day, SwingConstants.CENTER);
            dayLabel.setFont(new Font("Arial", Font.BOLD, 12));
            calendarPanel.add(dayLabel);
        }

        // Пустые ячейки до первого дня месяца
        int firstDayOfWeek = firstOfMonth.getDayOfWeek().getValue() - 1;
        for (int i = 0; i < firstDayOfWeek; i++) {
            calendarPanel.add(new JLabel(""));
        }

        // Дни месяца
        for (int day = 1; day <= currentMonth.lengthOfMonth(); day++) {
            final LocalDate currentDay = LocalDate.of(
                    currentMonth.getYear(),
                    currentMonth.getMonth(),
                    day
            );

            JButton dayButton = new JButton(String.valueOf(day));
            dayButton.addActionListener(e -> showDayDetails(currentDay));

            // Выделяем текущий день
            if (currentDay.equals(LocalDate.now())) {
                dayButton.setBackground(new Color(220, 240, 255));
                dayButton.setOpaque(true);
                dayButton.setBorderPainted(false);
            }

            // Выделяем выходные
            if (currentDay.getDayOfWeek().getValue() >= 6) {
                dayButton.setForeground(Color.RED);
            }

            calendarPanel.add(dayButton);
        }

        calendarPanel.revalidate();
        calendarPanel.repaint();
    }

    private void showWeekView() {
        calendarPanel.removeAll();
        calendarPanel.setLayout(new GridLayout(0, 1, 5, 5));

        LocalDate startOfWeek = currentDate.with(java.time.DayOfWeek.MONDAY);
        LocalDate endOfWeek = startOfWeek.plusDays(6);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMMM yyyy");
        monthYearLabel.setText("Неделя: " + startOfWeek.format(formatter) + " - " + endOfWeek.format(formatter));

        for (int i = 0; i < 7; i++) {
            final LocalDate day = startOfWeek.plusDays(i);
            JButton dayButton = new JButton(day.format(DateTimeFormatter.ofPattern("EEEE, dd MMMM")));
            dayButton.addActionListener(e -> showDayDetails(day));

            if (day.equals(LocalDate.now())) {
                dayButton.setBackground(new Color(220, 240, 255));
                dayButton.setOpaque(true);
                dayButton.setBorderPainted(false);
            }

            if (day.getDayOfWeek().getValue() >= 6) {
                dayButton.setForeground(Color.RED);
            }

            calendarPanel.add(dayButton);
        }

        calendarPanel.revalidate();
        calendarPanel.repaint();
    }

    private void showDayView() {
        calendarPanel.removeAll();
        calendarPanel.setLayout(new GridLayout(0, 1, 5, 5));

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy");
        monthYearLabel.setText(currentDate.format(formatter));

        // Заглушка для дневного вида
        JLabel dayLabel = new JLabel("Дневной вид для: " + currentDate.format(formatter), SwingConstants.CENTER);
        dayLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        calendarPanel.add(dayLabel);

        // Здесь можно добавить список событий на выбранный день
        JButton detailsButton = new JButton("Показать детали дня");
        detailsButton.addActionListener(e -> showDayDetails(currentDate));
        calendarPanel.add(detailsButton);

        calendarPanel.revalidate();
        calendarPanel.repaint();
    }

    private void navigate(int days) {
        String viewType = (String) viewTypeCombo.getSelectedItem();

        switch (viewType) {
            case "Месяц":
                currentDate = currentDate.plusMonths(days);
                break;
            case "Неделя":
                currentDate = currentDate.plusWeeks(days);
                break;
            case "День":
                currentDate = currentDate.plusDays(days);
                break;
        }

        updateCalendarView();
    }

    private void showToday() {
        currentDate = LocalDate.now();
        updateCalendarView();
    }

    private void showDayDetails(LocalDate date) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");
        String message = "Детали дня: " + date.format(formatter) + "\n\n";

        // Здесь можно добавить получение событий и задач на выбранный день
        message += "События:\n";
        message += "- Совещание в 10:00\n";
        message += "- Обед в 13:00\n\n";
        message += "Задачи:\n";
        message += "- Завершить отчет (высокий приоритет)\n";
        message += "- Ответить на письма\n";

        JOptionPane.showMessageDialog(this, message, "Детали дня", JOptionPane.INFORMATION_MESSAGE);
    }

    public void refresh() {
        updateCalendarView();
    }
}