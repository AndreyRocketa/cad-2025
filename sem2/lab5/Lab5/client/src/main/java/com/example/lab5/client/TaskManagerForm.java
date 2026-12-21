package com.example.lab5.client;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.text.Collator;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableRowSorter;

public class TaskManagerForm extends JFrame {
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")
            .withZone(ZoneId.systemDefault());

    private final TaskApi api;
    private final TasksModel model = new TasksModel();
    private final JTable table = new JTable(model);
    private final JTextArea details = textArea();
    private final JLabel status = new JLabel(" ");
    private final List<JButton> actions = new ArrayList<>();
    private List<TaskApi.Category> categories = List.of();

    public TaskManagerForm(TaskApi api, TaskApi.Session session, int port) {
        super("Lab5 · Менеджер задач");
        this.api = api;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        JPanel header = new JPanel(new BorderLayout(0, 8));
        JLabel title = new JLabel("Список задач");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 24f));
        header.add(title, BorderLayout.WEST);
        header.add(new JLabel(session.username() + " · " + session.role()), BorderLayout.EAST);

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEADING, 6, 0));
        button(toolbar, "Добавить", this::addTask);
        button(toolbar, "Обновить", this::refresh);
        if (session.canModerate()) {
<<<<<<< HEAD
            button(toolbar, "Сменить статус", this::changeStatus);
=======
>>>>>>> 22f4536e3bfb00b63d42182da653b0a03e2cf1bf
            button(toolbar, "Удалить", this::deleteTask);
            button(toolbar, "История задач", this::showTaskHistory);
        }
        button(toolbar, "Мои входы", () -> showLogins(session.email()));
        button(toolbar, "Выйти", () -> {
            dispose();
            new LoginForm(port).setVisible(true);
        });

        JPanel top = new JPanel(new BorderLayout(0, 12));
        top.add(header, BorderLayout.NORTH);
        top.add(toolbar, BorderLayout.SOUTH);
        content.add(top, BorderLayout.NORTH);
        setupTable();
        details.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        JScrollPane detailPane = new JScrollPane(details);
        detailPane.setMinimumSize(new Dimension(100, 110));
        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(table), detailPane);
        split.setResizeWeight(.65);
        content.add(split, BorderLayout.CENTER);
        content.add(status, BorderLayout.SOUTH);
        setContentPane(content);
        setSize(980, 620);
        setMinimumSize(new Dimension(745, 445));
        setLocationRelativeTo(null);
        showDetails();
        refresh();
    }

    private void setupTable() {
        var sorter = new TableRowSorter<>(model);
        var collator = Collator.getInstance(Locale.forLanguageTag("ru"));
        sorter.setComparator(1, collator);
        sorter.setComparator(2, collator);
        sorter.setSortKeys(List.of(new RowSorter.SortKey(6, SortOrder.DESCENDING)));
        table.setRowSorter(sorter);
        table.setRowHeight(26);
        table.setFillsViewportHeight(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(0).setPreferredWidth(48);
        table.getColumnModel().getColumn(1).setPreferredWidth(235);
        table.getColumnModel().getColumn(6).setPreferredWidth(126);
        table.setDefaultRenderer(Instant.class, new DefaultTableCellRenderer() {
            @Override
            protected void setValue(Object value) {
                setText(value instanceof Instant instant ? DATE.format(instant) : "");
            }
        });
        table.getSelectionModel().addListSelectionListener(event -> showDetails());
    }

    private void button(JPanel panel, String label, Runnable action) {
        JButton button = new JButton(label);
        button.addActionListener(event -> action.run());
        panel.add(button);
        actions.add(button);
    }

    private TaskApi.Task selected() {
        int row = table.getSelectedRow();
        return row < 0 ? null : model.items.get(table.convertRowIndexToModel(row));
    }

    private void showDetails() {
        TaskApi.Task task = selected();
        if (task == null) {
            details.setText("Выбери задачу, чтобы увидеть описание и подзадачи.");
            return;
        }
        StringBuilder text = new StringBuilder(task.title()).append("\n\n")
                .append(task.description().isBlank() ? "Описание отсутствует." : task.description())
                .append("\n\nПодзадачи");
        if (task.subtasks().isEmpty()) {
            text.append("\nПодзадач пока нет.");
        }
        for (TaskApi.Subtask item : task.subtasks()) {
            text.append("\n").append(item.completed() ? "✓ " : "○ ").append(item.description());
        }
        details.setText(text.toString());
        details.setCaretPosition(0);
    }

    private record Dashboard(List<TaskApi.Task> tasks, List<TaskApi.Category> categories) { }

    private Dashboard fetch() throws Exception {
        return new Dashboard(api.list(), api.categories());
    }

    private void refresh() {
        run(this::fetch, this::display);
    }

    private void display(Dashboard dashboard) {
        categories = dashboard.categories();
        model.items = dashboard.tasks();
        table.clearSelection();
        model.fireTableDataChanged();
        showDetails();
        status.setText(model.items.isEmpty() ? "Задач пока нет." : "Задач: " + model.items.size());
    }

    private void addTask() {
        JTextField title = new JTextField();
        JTextArea description = new JTextArea(5, 28);
        description.setLineWrap(true);
        description.setWrapStyleWord(true);
        JComboBox<TaskApi.Priority> priority = new JComboBox<>(TaskApi.Priority.values());
        priority.setSelectedItem(TaskApi.Priority.NORMAL);
        JComboBox<TaskApi.Category> category = new JComboBox<>();
        category.addItem(new TaskApi.Category(0, "Без категории"));
        categories.forEach(category::addItem);

        JPanel fields = new JPanel(new GridLayout(0, 1, 0, 4));
        fields.add(new JLabel("Название"));
        fields.add(title);
        fields.add(new JLabel("Приоритет"));
        fields.add(priority);
        fields.add(new JLabel("Категория"));
        fields.add(category);
        JPanel form = new JPanel(new BorderLayout(0, 6));
        form.add(fields, BorderLayout.NORTH);
        JPanel notes = new JPanel(new BorderLayout());
        notes.add(new JLabel("Описание"), BorderLayout.NORTH);
        notes.add(new JScrollPane(description), BorderLayout.CENTER);
        form.add(notes, BorderLayout.CENTER);
        while (JOptionPane.showConfirmDialog(this, form, "Новая задача",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            if (title.getText().isBlank() || title.getText().strip().length() > 120) {
                JOptionPane.showMessageDialog(this, "Название должно содержать от 1 до 120 символов.");
                continue;
            }
            TaskApi.Category selectedCategory = (TaskApi.Category) category.getSelectedItem();
            TaskApi.Draft draft = new TaskApi.Draft(title.getText(), description.getText(),
                    (TaskApi.Priority) priority.getSelectedItem(),
                    selectedCategory.id() == 0 ? null : selectedCategory.id());
            run(() -> { api.add(draft); return fetch(); }, this::display);
            break;
        }
    }

<<<<<<< HEAD
    private void changeStatus() {
        TaskApi.Task task = selected();
        if (task == null) {
            status.setText("Выбери задачу для смены статуса.");
            return;
        }
        run(() -> {
            api.setCompleted(task.id(), !task.completed());
            return fetch();
        }, this::display);
    }

=======
>>>>>>> 22f4536e3bfb00b63d42182da653b0a03e2cf1bf
    private void deleteTask() {
        TaskApi.Task task = selected();
        if (task == null) {
            status.setText("Выбери задачу для удаления.");
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "Удалить задачу «" + task.title() + "»?", "Удаление задачи",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION) {
            run(() -> { api.delete(task.id()); return fetch(); }, this::display);
        }
    }

    private void showLogins(String email) {
        run(api::logins, logins -> {
            StringBuilder result = new StringBuilder(email).append("\n\n");
            for (TaskApi.Login login : logins) {
                result.append(DATE.format(Instant.parse(login.date()))).append("  ·  ")
                        .append(login.ipAddress()).append("\n");
            }
            showText("Мои входы", result.toString());
        });
    }

    private void showTaskHistory() {
        TaskApi.Task task = selected();
        run(api::historyIds, ids -> {
            if (ids.isEmpty()) {
                status.setText("История пока пуста.");
                return;
            }
            Object id = JOptionPane.showInputDialog(this, "Идентификатор задачи", "История задач",
                    JOptionPane.PLAIN_MESSAGE, null, ids.toArray(), task == null ? ids.get(0) : task.id());
            if (id instanceof Long taskId) {
                run(() -> api.history(taskId), changes -> {
                    StringBuilder text = new StringBuilder();
                    for (TaskApi.History change : changes) {
                        text.append(DATE.format(Instant.parse(change.date()))).append("\n\nДо изменения\n")
                                .append(change.oldState() == null ? "Задача создана" : change.oldState())
                                .append("\n\nПосле изменения\n").append(change.newState()).append("\n\n");
                    }
                    showText("История задачи № " + taskId, text.toString());
                });
            }
        });
    }

    private void showText(String title, String value) {
        JTextArea text = textArea();
        text.setText(value);
        text.setCaretPosition(0);
        JScrollPane scroll = new JScrollPane(text);
        scroll.setPreferredSize(new Dimension(560, 340));
        JOptionPane.showMessageDialog(this, scroll, title, JOptionPane.PLAIN_MESSAGE);
    }

    private <T> void run(Callable<T> job, Consumer<T> success) {
        actions.forEach(button -> button.setEnabled(false));
        status.setText("Запрос к серверу…");
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception { return job.call(); }

            @Override
            protected void done() {
                actions.forEach(button -> button.setEnabled(true));
                try {
                    T result = get();
                    status.setText(" ");
                    success.accept(result);
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    status.setText("Запрос прерван.");
                } catch (ExecutionException exception) {
                    status.setText("Ошибка запроса.");
                    JOptionPane.showMessageDialog(TaskManagerForm.this, exception.getCause().getMessage(),
                            "Действие не выполнено", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private static JTextArea textArea() {
        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        return area;
    }

    private static final class TasksModel extends AbstractTableModel {
        private static final String[] NAMES = {"№", "Название", "Категория", "Автор", "Приоритет", "Статус", "Создана"};
        private static final Class<?>[] TYPES = {Long.class, String.class, String.class, String.class,
                TaskApi.Priority.class, String.class, Instant.class};
        private List<TaskApi.Task> items = List.of();

        @Override public int getRowCount() { return items.size(); }
        @Override public int getColumnCount() { return NAMES.length; }
        @Override public String getColumnName(int column) { return NAMES[column]; }
        @Override public Class<?> getColumnClass(int column) { return TYPES[column]; }

        @Override
        public Object getValueAt(int row, int column) {
            TaskApi.Task task = items.get(row);
            return switch (column) {
                case 0 -> task.id();
                case 1 -> task.title();
                case 2 -> task.category() == null ? "Без категории" : task.category();
                case 3 -> task.owner();
                case 4 -> task.priority();
                case 5 -> task.completed() ? "Выполнена" : "К выполнению";
                case 6 -> Instant.parse(task.createdAt());
                default -> throw new IndexOutOfBoundsException(column);
            };
        }
    }
}
