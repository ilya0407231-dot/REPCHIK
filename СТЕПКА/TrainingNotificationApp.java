import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

public class TrainingNotificationApp extends JFrame {
    private JTable trainingTable;
    private DefaultTableModel tableModel;
    private JSpinner dateSpinner;
    private JComboBox<String> hourCombo;
    private JComboBox<String> minuteCombo;
    private JComboBox<String> trainingTypeCombo;
    private JTextArea descriptionArea;
    private List<TrainingSession> trainingSessions;
    private DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
    private DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private Timer notificationTimer;
    private boolean notificationShownToday = false;

    // Цветовая палитра
    private final Color PRIMARY_COLOR = new Color(41, 128, 185);
    private final Color SECONDARY_COLOR = new Color(52, 152, 219);
    private final Color ACCENT_COLOR = new Color(46, 204, 113);
    private final Color BACKGROUND_COLOR = new Color(236, 240, 241);
    private final Color CARD_COLOR = Color.WHITE;

    // Ссылки на статистические метки
    private JLabel totalStatLabel;
    private JLabel completedStatLabel;
    private JLabel pendingStatLabel;
    private JLabel todayStatLabel;

    class TrainingSession {
        LocalDateTime dateTime;
        String type;
        String description;
        boolean completed;

        TrainingSession(LocalDateTime dateTime, String type, String description) {
            this.dateTime = dateTime;
            this.type = type;
            this.description = description;
            this.completed = false;
        }

        @Override
        public String toString() {
            return String.format("%s %s - %s",
                    dateTime.format(dateFormatter),
                    dateTime.format(timeFormatter),
                    type);
        }
    }

    public TrainingNotificationApp() {
        trainingSessions = new ArrayList<>();
        initializeSampleData();
        initializeUI();
        updateTable();
        updateStats();
        startNotificationTimer();
        showTodayTrainingNotification(); // Показываем уведомление при запуске
    }

    private void initializeSampleData() {
        LocalDateTime now = LocalDateTime.now();

        // Добавляем примеры тренировок
        trainingSessions.add(new TrainingSession(
                now.withHour(9).withMinute(0),
                "Силовая тренировка",
                "Грудь и трицепс: жим лежа, разводки, отжимания на брусьях"
        ));

        trainingSessions.add(new TrainingSession(
                now.plusDays(1).withHour(18).withMinute(30),
                "Кардио",
                "Беговая дорожка 45 минут, интервалы"
        ));

        trainingSessions.add(new TrainingSession(
                now.plusDays(2).withHour(19).withMinute(0),
                "Йога",
                "Утренняя йога для гибкости и расслабления"
        ));

        trainingSessions.add(new TrainingSession(
                now.plusDays(3).withHour(17).withMinute(45),
                "Круговая тренировка",
                "8 упражнений, 3 круга, минимальный отдых"
        ));
    }

    private void startNotificationTimer() {
        notificationTimer = new Timer(true);

        // Проверяем тренировки каждые 30 минут
        notificationTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                SwingUtilities.invokeLater(() -> {
                    checkAndShowNotifications();
                });
            }
        }, 0, 30 * 60 * 1000); // 30 минут в миллисекундах
    }

    private void checkAndShowNotifications() {
        // Проверяем, показывали ли уже уведомление сегодня
        if (!notificationShownToday) {
            showTodayTrainingNotification();
        }

        // Проверяем ближайшие тренировки (в течение 2 часов)
        checkUpcomingTrainings();
    }

    private void showTodayTrainingNotification() {
        LocalDate today = LocalDate.now();
        List<TrainingSession> todayTrainings = trainingSessions.stream()
                .filter(s -> s.dateTime.toLocalDate().equals(today) && !s.completed)
                .sorted(Comparator.comparing(s -> s.dateTime))
                .toList();

        if (!todayTrainings.isEmpty()) {
            StringBuilder notification = new StringBuilder();
            notification.append("📅 СЕГОДНЯШНИЕ ТРЕНИРОВКИ\n\n");

            for (TrainingSession session : todayTrainings) {
                notification.append(String.format("⏰ %s - %s\n",
                        session.dateTime.format(timeFormatter),
                        session.type));
                notification.append(String.format("   %s\n\n", session.description));
            }

            notification.append("💪 Не забудьте подготовиться к тренировке!");

            // Показываем уведомление в отдельном окне
            SwingUtilities.invokeLater(() -> {
                showNotificationDialog("Сегодняшние тренировки", notification.toString());
            });

            notificationShownToday = true;
        }
    }

    private void checkUpcomingTrainings() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime twoHoursLater = now.plusHours(2);

        List<TrainingSession> upcomingTrainings = trainingSessions.stream()
                .filter(s -> !s.completed &&
                        s.dateTime.isAfter(now) &&
                        s.dateTime.isBefore(twoHoursLater))
                .sorted(Comparator.comparing(s -> s.dateTime))
                .toList();

        for (TrainingSession session : upcomingTrainings) {
            long minutesUntil = java.time.Duration.between(now, session.dateTime).toMinutes();

            if (minutesUntil <= 60 && minutesUntil > 0) {
                // Тренировка через час или меньше
                String message = String.format(
                        "⏰ Через %d минут начинается тренировка:\n" +
                                "📅 %s\n" +
                                "🏃 %s\n" +
                                "📝 %s",
                        minutesUntil,
                        session.dateTime.format(dateFormatter),
                        session.type,
                        session.description
                );

                SwingUtilities.invokeLater(() -> {
                    showNotificationDialog("Скоро тренировка!", message);
                });
            }
        }
    }

    private void showNotificationDialog(String title, String message) {
        // Создаем кастомное диалоговое окно для уведомлений
        JDialog notificationDialog = new JDialog(this, title, Dialog.ModalityType.MODELESS);
        notificationDialog.setSize(400, 300);
        notificationDialog.setLayout(new BorderLayout(10, 10));
        notificationDialog.getContentPane().setBackground(new Color(240, 248, 255));

        // Заголовок
        JLabel titleLabel = new JLabel("🔔 " + title, SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setForeground(PRIMARY_COLOR);
        titleLabel.setBorder(new EmptyBorder(15, 15, 10, 15));

        // Сообщение
        JTextArea messageArea = new JTextArea(message);
        messageArea.setEditable(false);
        messageArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        messageArea.setLineWrap(true);
        messageArea.setWrapStyleWord(true);
        messageArea.setBackground(new Color(240, 248, 255));
        messageArea.setBorder(new EmptyBorder(10, 15, 10, 15));

        JScrollPane scrollPane = new JScrollPane(messageArea);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 220, 240), 2, true));

        // Кнопки
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setBackground(new Color(240, 248, 255));

        JButton okButton = new JButton("OK");
        okButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        okButton.setBackground(ACCENT_COLOR);
        okButton.setForeground(Color.WHITE);
        okButton.setFocusPainted(false);
        okButton.addActionListener(e -> notificationDialog.dispose());

        JButton showAllButton = new JButton("Показать все тренировки");
        showAllButton.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        showAllButton.setBackground(SECONDARY_COLOR);
        showAllButton.setForeground(Color.WHITE);
        showAllButton.setFocusPainted(false);
        showAllButton.addActionListener(e -> {
            notificationDialog.dispose();
            showUpcomingTrainings();
        });

        buttonPanel.add(okButton);
        buttonPanel.add(Box.createHorizontalStrut(10));
        buttonPanel.add(showAllButton);

        // Добавляем компоненты
        notificationDialog.add(titleLabel, BorderLayout.NORTH);
        notificationDialog.add(scrollPane, BorderLayout.CENTER);
        notificationDialog.add(buttonPanel, BorderLayout.SOUTH);

        // Позиционируем окно
        notificationDialog.setLocationRelativeTo(this);
        notificationDialog.setAlwaysOnTop(true);
        notificationDialog.setVisible(true);

        // Автоматически закрываем через 10 секунд
        Timer closeTimer = new Timer();
        closeTimer.schedule(new TimerTask() {
            @Override
            public void run() {
                SwingUtilities.invokeLater(() -> {
                    if (notificationDialog.isVisible()) {
                        notificationDialog.dispose();
                    }
                });
            }
        }, 10000); // 10 секунд
    }

    private void initializeUI() {
        setTitle("🎯 Планировщик тренировок");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLayout(new BorderLayout(10, 10));

        // Главная панель с отступами
        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        mainPanel.setBackground(BACKGROUND_COLOR);

        // Панель заголовка
        JPanel headerPanel = createHeaderPanel();

        // Центральная панель с двумя колонками
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(350);
        splitPane.setDividerSize(3);

        // Левая панель - форма добавления
        JPanel leftPanel = createInputPanel();

        // Правая панель - список тренировок
        JPanel rightPanel = createTrainingListPanel();

        splitPane.setLeftComponent(leftPanel);
        splitPane.setRightComponent(rightPanel);

        // Панель статистики
        JPanel statsPanel = createStatsPanel();

        // Кнопка для показа сегодняшних тренировок
        JButton todayButton = new JButton("🔔 Показать сегодняшние тренировки");
        todayButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        todayButton.setBackground(new Color(155, 89, 182));
        todayButton.setForeground(Color.WHITE);
        todayButton.setFocusPainted(false);
        todayButton.addActionListener(e -> {
            notificationShownToday = false; // Сбрасываем флаг
            showTodayTrainingNotification();
        });

        JPanel todayButtonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        todayButtonPanel.setBackground(BACKGROUND_COLOR);
        todayButtonPanel.add(todayButton);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(splitPane, BorderLayout.CENTER);
        mainPanel.add(statsPanel, BorderLayout.SOUTH);
        mainPanel.add(todayButtonPanel, BorderLayout.AFTER_LAST_LINE);

        add(mainPanel);
        centerFrame();
    }

    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(PRIMARY_COLOR);
        panel.setBorder(new EmptyBorder(15, 20, 15, 20));

        JLabel title = new JLabel("🏋️ ПЛАНИРОВЩИК ТРЕНИРОВОК");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(Color.WHITE);

        // Показываем сегодняшнюю дату в заголовке
        JLabel dateLabel = new JLabel("Сегодня: " + LocalDate.now().format(dateFormatter));
        dateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        dateLabel.setForeground(new Color(236, 240, 241));

        panel.add(title, BorderLayout.WEST);
        panel.add(dateLabel, BorderLayout.EAST);

        return panel;
    }

    private JPanel createInputPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(CARD_COLOR);
        panel.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(220, 220, 220), 1, true),
                new EmptyBorder(20, 20, 20, 20)
        ));

        // Заголовок формы
        JLabel formTitle = new JLabel("➕ Добавить новую тренировку");
        formTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        formTitle.setForeground(PRIMARY_COLOR);
        formTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Поле даты
        JPanel datePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        datePanel.setBackground(CARD_COLOR);
        datePanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel dateLabel = new JLabel("📅 Дата:");
        dateLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));

        SpinnerDateModel dateModel = new SpinnerDateModel();
        dateSpinner = new JSpinner(dateModel);
        JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(dateSpinner, "dd.MM.yyyy");
        dateSpinner.setEditor(dateEditor);
        dateSpinner.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        dateSpinner.setPreferredSize(new Dimension(120, 30));

        JButton todayButton = createStyledButton("Сегодня", SECONDARY_COLOR);
        todayButton.addActionListener(e -> dateSpinner.setValue(new java.util.Date()));

        datePanel.add(dateLabel);
        datePanel.add(dateSpinner);
        datePanel.add(todayButton);

        // Поле времени
        JPanel timePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        timePanel.setBackground(CARD_COLOR);
        timePanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel timeLabel = new JLabel("⏰ Время:");
        timeLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));

        String[] hours = new String[24];
        String[] minutes = new String[60];

        for (int i = 0; i < 24; i++) {
            hours[i] = String.format("%02d", i);
        }
        for (int i = 0; i < 60; i++) {
            minutes[i] = String.format("%02d", i);
        }

        hourCombo = new JComboBox<>(hours);
        minuteCombo = new JComboBox<>(minutes);

        hourCombo.setSelectedIndex(18); // 18:00 по умолчанию
        minuteCombo.setSelectedIndex(0);

        styleComboBox(hourCombo);
        styleComboBox(minuteCombo);

        timePanel.add(timeLabel);
        timePanel.add(new JLabel("Час:"));
        timePanel.add(hourCombo);
        timePanel.add(new JLabel("Мин:"));
        timePanel.add(minuteCombo);

        // Тип тренировки
        JPanel typePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        typePanel.setBackground(CARD_COLOR);
        typePanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel typeLabel = new JLabel("🏃 Тип тренировки:");
        typeLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));

        String[] trainingTypes = {
                "Силовая тренировка", "Кардио", "Йога", "Растяжка",
                "Круговая тренировка", "ВИИТ", "Плавание", "Велосипед",
                "Бокс", "Танцы", "Пилатес", "Кроссфит"
        };

        trainingTypeCombo = new JComboBox<>(trainingTypes);
        styleComboBox(trainingTypeCombo);

        typePanel.add(typeLabel);
        typePanel.add(trainingTypeCombo);

        // Описание
        JPanel descPanel = new JPanel(new BorderLayout(5, 5));
        descPanel.setBackground(CARD_COLOR);
        descPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel descLabel = new JLabel("📝 Описание:");
        descLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));

        descriptionArea = new JTextArea(4, 20);
        descriptionArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));

        JScrollPane scrollPane = new JScrollPane(descriptionArea);

        descPanel.add(descLabel, BorderLayout.NORTH);
        descPanel.add(scrollPane, BorderLayout.CENTER);

        // Кнопка добавления
        JButton addButton = createStyledButton("➕ Добавить тренировку", ACCENT_COLOR);
        addButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        addButton.addActionListener(e -> addTraining());

        // Добавляем компоненты с отступами
        panel.add(formTitle);
        panel.add(Box.createVerticalStrut(20));
        panel.add(datePanel);
        panel.add(Box.createVerticalStrut(15));
        panel.add(timePanel);
        panel.add(Box.createVerticalStrut(15));
        panel.add(typePanel);
        panel.add(Box.createVerticalStrut(15));
        panel.add(descPanel);
        panel.add(Box.createVerticalStrut(25));
        panel.add(addButton);

        return panel;
    }

    private JPanel createTrainingListPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(CARD_COLOR);
        panel.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(220, 220, 220), 1, true),
                new EmptyBorder(20, 20, 20, 20)
        ));

        // Заголовок
        JLabel listTitle = new JLabel("📋 Список запланированных тренировок");
        listTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        listTitle.setForeground(PRIMARY_COLOR);

        // Таблица тренировок
        String[] columns = {"Дата", "Время", "Тип", "Описание", "Статус"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 4; // Только колонка статуса редактируема
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return columnIndex == 4 ? Boolean.class : String.class;
            }
        };

        trainingTable = new JTable(tableModel);
        trainingTable.setRowHeight(35);
        trainingTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        trainingTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        trainingTable.getTableHeader().setBackground(SECONDARY_COLOR);
        trainingTable.getTableHeader().setForeground(Color.WHITE);

        // Настройка колонок
        trainingTable.getColumnModel().getColumn(0).setPreferredWidth(100);
        trainingTable.getColumnModel().getColumn(1).setPreferredWidth(70);
        trainingTable.getColumnModel().getColumn(2).setPreferredWidth(120);
        trainingTable.getColumnModel().getColumn(3).setPreferredWidth(200);
        trainingTable.getColumnModel().getColumn(4).setPreferredWidth(80);

        // Центрирование текста в ячейках
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        for (int i = 0; i < 3; i++) {
            trainingTable.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        // Рендерер для колонки статуса
        trainingTable.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (value instanceof Boolean) {
                    Boolean completed = (Boolean) value;
                    if (completed) {
                        c.setBackground(new Color(200, 255, 200));
                        setText("✅ Выполнена");
                    } else {
                        c.setBackground(new Color(255, 200, 200));
                        setText("⏳ Ожидает");
                    }
                    setHorizontalAlignment(CENTER);
                }
                return c;
            }
        });

        // Обработчик изменения статуса
        trainingTable.getModel().addTableModelListener(e -> {
            int row = e.getFirstRow();
            int column = e.getColumn();
            if (column == 4 && row >= 0 && row < trainingSessions.size()) {
                Boolean completed = (Boolean) trainingTable.getValueAt(row, column);
                trainingSessions.get(row).completed = completed;
                updateStats();
            }
        });

        JScrollPane scrollPane = new JScrollPane(trainingTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));

        // Панель кнопок управления
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        buttonPanel.setBackground(CARD_COLOR);

        JButton deleteButton = createStyledButton("🗑️ Удалить выбранное", new Color(231, 76, 60));
        deleteButton.addActionListener(e -> deleteSelectedTraining());

        JButton clearButton = createStyledButton("🧹 Очистить все", new Color(155, 89, 182));
        clearButton.addActionListener(e -> clearAllTrainings());

        JButton notifyButton = createStyledButton("🔔 Ближайшие тренировки", new Color(241, 196, 15));
        notifyButton.addActionListener(e -> showUpcomingTrainingsDialog());

        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(notifyButton);

        panel.add(listTitle, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createStatsPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 15));
        panel.setBackground(PRIMARY_COLOR);
        panel.setBorder(new EmptyBorder(15, 20, 15, 20));

        // Создаем статистические блоки
        totalStatLabel = createStatLabel("0", "Всего тренировок", new Color(52, 152, 219));
        completedStatLabel = createStatLabel("0", "Выполнено", new Color(46, 204, 113));
        pendingStatLabel = createStatLabel("0", "Ожидает", new Color(230, 126, 34));
        todayStatLabel = createStatLabel("0", "Сегодня", new Color(155, 89, 182));

        panel.add(totalStatLabel);
        panel.add(completedStatLabel);
        panel.add(pendingStatLabel);
        panel.add(todayStatLabel);

        return panel;
    }

    private JLabel createStatLabel(String value, String title, Color color) {
        JPanel statPanel = new JPanel();
        statPanel.setLayout(new BoxLayout(statPanel, BoxLayout.Y_AXIS));
        statPanel.setBackground(PRIMARY_COLOR);
        statPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        valueLabel.setForeground(Color.WHITE);
        valueLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        titleLabel.setForeground(color);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        statPanel.add(valueLabel);
        statPanel.add(titleLabel);

        // Создаем кастомный JLabel
        return new JLabel() {
            {
                setLayout(new BorderLayout());
                add(statPanel, BorderLayout.CENTER);
                setPreferredSize(new Dimension(180, 80));
                setOpaque(false);
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Рисуем фон
                g2.setColor(new Color(255, 255, 255, 20));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);

                // Рисуем границу
                g2.setColor(new Color(255, 255, 255, 50));
                g2.setStroke(new BasicStroke(2));
                g2.drawRoundRect(1, 1, getWidth()-2, getHeight()-2, 15, 15);

                g2.dispose();
                super.paintComponent(g);
            }
        };
    }

    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setForeground(Color.WHITE);
        button.setBackground(color);
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(color.brighter());
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(color);
            }

            @Override
            public void mousePressed(MouseEvent e) {
                button.setBackground(color.darker());
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                button.setBackground(color.brighter());
            }
        });

        return button;
    }

    private void styleComboBox(JComboBox<String> combo) {
        combo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        combo.setBackground(Color.WHITE);
        combo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                                                          int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setFont(new Font("Segoe UI", Font.PLAIN, 14));
                return this;
            }
        });
    }

    private void addTraining() {
        try {
            java.util.Date selectedDate = (java.util.Date) dateSpinner.getValue();
            LocalDate date = selectedDate.toInstant()
                    .atZone(java.time.ZoneId.systemDefault())
                    .toLocalDate();

            int hour = Integer.parseInt((String) hourCombo.getSelectedItem());
            int minute = Integer.parseInt((String) minuteCombo.getSelectedItem());

            LocalDateTime dateTime = LocalDateTime.of(date, LocalTime.of(hour, minute));
            String type = (String) trainingTypeCombo.getSelectedItem();
            String description = descriptionArea.getText().trim();

            if (description.isEmpty()) {
                description = "Без описания";
            }

            TrainingSession session = new TrainingSession(dateTime, type, description);
            trainingSessions.add(session);

            // Сортируем по дате
            trainingSessions.sort(Comparator.comparing(s -> s.dateTime));

            updateTable();
            updateStats();

            // Очищаем форму
            descriptionArea.setText("");

            JOptionPane.showMessageDialog(this,
                    "Тренировка успешно добавлена!",
                    "Успех",
                    JOptionPane.INFORMATION_MESSAGE);

            // Сбрасываем флаг уведомлений, так как добавили новую тренировку
            notificationShownToday = false;

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Ошибка при добавлении тренировки: " + e.getMessage(),
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateTable() {
        tableModel.setRowCount(0);

        for (TrainingSession session : trainingSessions) {
            tableModel.addRow(new Object[]{
                    session.dateTime.format(dateFormatter),
                    session.dateTime.format(timeFormatter),
                    session.type,
                    session.description.length() > 50 ?
                            session.description.substring(0, 47) + "..." : session.description,
                    session.completed
            });
        }
    }

    private void updateStats() {
        if (totalStatLabel == null || completedStatLabel == null ||
                pendingStatLabel == null || todayStatLabel == null) {
            return;
        }

        long total = trainingSessions.size();
        long completed = trainingSessions.stream().filter(s -> s.completed).count();
        long pending = total - completed;
        long today = trainingSessions.stream()
                .filter(s -> s.dateTime.toLocalDate().equals(LocalDate.now()))
                .count();

        updateStatLabel(totalStatLabel, String.valueOf(total));
        updateStatLabel(completedStatLabel, String.valueOf(completed));
        updateStatLabel(pendingStatLabel, String.valueOf(pending));
        updateStatLabel(todayStatLabel, String.valueOf(today));
    }

    private void updateStatLabel(JLabel statLabel, String value) {
        if (statLabel.getComponentCount() > 0) {
            Component component = statLabel.getComponent(0);
            if (component instanceof JPanel) {
                JPanel panel = (JPanel) component;
                if (panel.getComponentCount() > 0) {
                    Component valueComponent = panel.getComponent(0);
                    if (valueComponent instanceof JLabel) {
                        ((JLabel) valueComponent).setText(value);
                    }
                }
            }
        }
        statLabel.repaint();
    }

    private void deleteSelectedTraining() {
        int selectedRow = trainingTable.getSelectedRow();
        if (selectedRow >= 0 && selectedRow < trainingSessions.size()) {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Удалить выбранную тренировку?",
                    "Подтверждение удаления",
                    JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                trainingSessions.remove(selectedRow);
                updateTable();
                updateStats();
            }
        } else {
            JOptionPane.showMessageDialog(this,
                    "Выберите тренировку для удаления",
                    "Внимание",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    private void clearAllTrainings() {
        if (!trainingSessions.isEmpty()) {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Удалить все тренировки? Это действие нельзя отменить.",
                    "Подтверждение",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);

            if (confirm == JOptionPane.YES_OPTION) {
                trainingSessions.clear();
                updateTable();
                updateStats();
                notificationShownToday = false; // Сбрасываем флаг
            }
        }
    }

    private void showUpcomingTrainingsDialog() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime tomorrow = now.plusDays(1);

        List<TrainingSession> upcoming = trainingSessions.stream()
                .filter(s -> !s.completed && s.dateTime.isAfter(now) && s.dateTime.isBefore(tomorrow))
                .toList();

        if (upcoming.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "На ближайшие 24 часа тренировок не запланировано",
                    "Ближайшие тренировки",
                    JOptionPane.INFORMATION_MESSAGE);
        } else {
            StringBuilder message = new StringBuilder();
            message.append("📅 Ближайшие тренировки (24 часа):\n\n");

            for (TrainingSession session : upcoming) {
                message.append(String.format("⏰ %s - %s\n",
                        session.dateTime.format(timeFormatter),
                        session.type));
                message.append(String.format("   %s\n\n", session.description));
            }

            JTextArea textArea = new JTextArea(message.toString());
            textArea.setEditable(false);
            textArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            textArea.setLineWrap(true);
            textArea.setWrapStyleWord(true);

            JScrollPane scrollPane = new JScrollPane(textArea);
            scrollPane.setPreferredSize(new Dimension(400, 300));

            JOptionPane.showMessageDialog(this,
                    scrollPane,
                    "Ближайшие тренировки",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void showUpcomingTrainings() {
        // Для совместимости со старым кодом
        showUpcomingTrainingsDialog();
    }

    @Override
    public void dispose() {
        // Останавливаем таймер при закрытии приложения
        if (notificationTimer != null) {
            notificationTimer.cancel();
        }
        super.dispose();
    }

    private void centerFrame() {
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        Dimension frameSize = getSize();
        setLocation((screenSize.width - frameSize.width) / 2,
                (screenSize.height - frameSize.height) / 2);
    }

    public static void main(String[] args) {
        // Установка современного Look and Feel
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }

        SwingUtilities.invokeLater(() -> {
            TrainingNotificationApp app = new TrainingNotificationApp();
            app.setVisible(true);
        });
    }
}