# Отчёт о лабораторной работе 5. Разработка клиента

## Цель работы

получить практические навыки работы с Spring Framework.
Разработать клиент.

## Выполнение работы

`LoginForm` проверяет учётные данные через сервер, а `TaskManagerForm` выводит задачи и выполняет операции через `TaskApi`. Сервер проверяет роль для каждой защищённой операции. Успешный вход в клиент записывается в журнал.

| Запрос | Назначение |
| --- | --- |
| `GET /api` | Получить список задач и подзадач |
| `GET /api/csrf` и `POST /api/session` | Получить токен и зарегистрировать успешный вход |
| `GET /api/categories` | Получить категории для формы |
| `POST /api/tasks` | Создать задачу |
| `DELETE /api/tasks/{id}` | Удалить задачу под ролью `MODERATOR` |
| `GET /api/login-history` | Получить историю входов текущего пользователя |
| `GET /api/task-history` и `GET /api/tasks/{id}/history` | Просмотреть журнал изменений под ролью `MODERATOR` |

### Дополнительные задания

1. В таблице отображаются время создания, приоритет, категория, автор и статус. При выборе строки видны описание и подзадачи. В отдельном окне доступен журнал собственных входов, а модератор может просматривать историю задач, включая удалённые.
2. Удаление выполняется только модератором. В базе сохраняется признак удаления, а запись скрывается из общего списка. История остаётся доступной.
3. Форма добавления принимает название, описание, приоритет и категорию. Задача сохраняется в PostgreSQL, после чего клиент обновляет таблицу.
4. Щелчок по заголовку столбца меняет порядок сортировки. Дата, идентификатор и приоритет сортируются по их значениям. По умолчанию новые задачи показаны первыми.
5. Интерфейс разделён на таблицу, панель действий и область подробностей. Сетевые запросы выполняются в фоновом потоке Swing, а удаление требует подтверждения.


Клиент подключается к `127.0.0.1:8085`. На этом же порту можно открыть веб-версию.

<img width="416" height="243" alt="image" src="https://github.com/user-attachments/assets/c284ff0a-c50c-48b8-b20a-d07ddc22fafe" />

Рисунок 1 - Окно авторизации

Выполним авторизацию под ролью модератора.

<img width="966" height="613" alt="image" src="https://github.com/user-attachments/assets/308797e9-98f2-4585-9660-1fc6c3af91c4" />

Рисунок 2 - Окно модератора

Клиентское приложение полностью повторяет функционал веб-версии.
Код класса LogitForm:
``` Java
package com.example.lab5.client;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.net.ConnectException;
import java.util.Arrays;
import java.util.concurrent.ExecutionException;
import javax.swing.*;

public class LoginForm extends JFrame {
    private final int port;
    private final JTextField username = new JTextField();
    private final JPasswordField password = new JPasswordField();
    private final JButton login = new JButton("Войти");
    private final JLabel status = new JLabel(" ");

    LoginForm(int port) {
        super("Lab5 · Вход");
        this.port = port;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        JPanel content = new JPanel(new BorderLayout(0, 14));
        content.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        JPanel fields = new JPanel(new GridLayout(0, 1, 0, 5));
        JLabel userLabel = new JLabel("Логин");
        userLabel.setLabelFor(username);
        JLabel passwordLabel = new JLabel("Пароль");
        passwordLabel.setLabelFor(password);
        fields.add(userLabel);
        fields.add(username);
        fields.add(passwordLabel);
        fields.add(password);
        JPanel footer = new JPanel(new BorderLayout(10, 0));
        footer.add(status, BorderLayout.CENTER);
        footer.add(login, BorderLayout.EAST);
        content.add(new JLabel("Сервер Lab5 · 127.0.0.1:" + port), BorderLayout.NORTH);
        content.add(fields, BorderLayout.CENTER);
        content.add(footer, BorderLayout.SOUTH);
        setContentPane(content);
        getRootPane().setDefaultButton(login);
        login.addActionListener(event -> signIn());
        setSize(430, 250);
        setLocationRelativeTo(null);
    }

    private void signIn() {
        String name = username.getText().strip();
        char[] secret = password.getPassword();
        try {
            if (name.isEmpty() || name.contains(":") || secret.length == 0) {
                status.setText("Введи логин и пароль.");
                return;
            }
            TaskApi api = new TaskApi(port, name, secret);
            login.setEnabled(false);
            status.setText("Подключение…");
            new SwingWorker<TaskApi.Session, Void>() {
                @Override
                protected TaskApi.Session doInBackground() throws Exception {
                    return api.login();
                }

                @Override
                protected void done() {
                    try {
                        TaskApi.Session session = get();
                        new TaskManagerForm(api, session, port).setVisible(true);
                        dispose();
                    } catch (InterruptedException exception) {
                        Thread.currentThread().interrupt();
                        status.setText("Вход прерван.");
                    } catch (ExecutionException exception) {
                        Throwable cause = exception.getCause();
                        status.setText(cause instanceof ConnectException
                                ? "Сервер не запущен." : cause.getMessage());
                    } finally {
                        login.setEnabled(true);
                    }
                }
            }.execute();
        } finally {
            Arrays.fill(secret, '\0');
            password.setText("");
        }
    }

    public static void main(String[] args) {
        int port = args.length == 0 ? 8085 : Integer.parseInt(args[0]);
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (ReflectiveOperationException | UnsupportedLookAndFeelException ignored) {

            }
            new LoginForm(port).setVisible(true);
        });
    }
}

```
Код класса TaskApi:
``` Java
package com.example.lab5.client;

import java.io.IOException;
import java.net.CookieManager;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;
import java.util.List;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.cfg.EnumFeature;
import tools.jackson.databind.json.JsonMapper;

public class TaskApi {
    public enum Priority {
        LOW("Низкий"), NORMAL("Обычный"), HIGH("Высокий");

        private final String label;

        Priority(String label) {
            this.label = label;
        }

        @Override
        public String toString() { return label; }
    }

    public record Category(long id, String name) {
        @Override
        public String toString() { return name; }
    }

    public record Session(String username, String email, String role) {
        boolean canModerate() { return "MODERATOR".equals(role); }
    }

    public record Subtask(long id, String description, boolean completed) { }
    public record Task(long id, String title, String description, boolean completed, String createdAt,
                       Priority priority, String category, String owner, List<Subtask> subtasks) { }
    public record Draft(String title, String description, Priority priority, Long categoryId) { }
    public record Login(String date, String ipAddress) { }
    public record History(String date, String oldState, String newState) { }
    private record Csrf(String headerName, String token) { }

    private final JsonMapper json = JsonMapper.builder()
            .disable(EnumFeature.READ_ENUMS_USING_TO_STRING, EnumFeature.WRITE_ENUMS_USING_TO_STRING)
            .build();
    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(4)).cookieHandler(new CookieManager()).build();
    private final URI base;
    private final String authorization;

    public TaskApi(int port, String username, char[] password) {
        base = URI.create("http://127.0.0.1:" + port);
        authorization = "Basic " + Base64.getEncoder().encodeToString(
                (username + ":" + new String(password)).getBytes(StandardCharsets.UTF_8));
    }

    public Session login() throws IOException, InterruptedException {
        return json.readValue(send("POST", "/api/session", null), Session.class);
    }

    public List<Task> list() throws IOException, InterruptedException {
        return json.readValue(send("GET", "/api", null), new TypeReference<List<Task>>() { });
    }

    public List<Category> categories() throws IOException, InterruptedException {
        return json.readValue(send("GET", "/api/categories", null), new TypeReference<List<Category>>() { });
    }

    public void add(Draft draft) throws IOException, InterruptedException {
        send("POST", "/api/tasks", json.writeValueAsString(draft));
    }

    public void setCompleted(long id, boolean completed) throws IOException, InterruptedException {
        send("PUT", "/api/tasks/" + id + "/status",
                json.writeValueAsString(java.util.Map.of("completed", completed)));
    }

    public void delete(long id) throws IOException, InterruptedException {
        send("DELETE", "/api/tasks/" + id, null);
    }

    public List<Login> logins() throws IOException, InterruptedException {
        return json.readValue(send("GET", "/api/login-history", null), new TypeReference<List<Login>>() { });
    }

    public List<Long> historyIds() throws IOException, InterruptedException {
        return json.readValue(send("GET", "/api/task-history", null), new TypeReference<List<Long>>() { });
    }

    public List<History> history(long id) throws IOException, InterruptedException {
        return json.readValue(send("GET", "/api/tasks/" + id + "/history", null),
                new TypeReference<List<History>>() { });
    }

    private String send(String method, String path, String body) throws IOException, InterruptedException {
        var request = HttpRequest.newBuilder(base.resolve(path))
                .timeout(Duration.ofSeconds(8))
                .header("Accept", "application/json")
                .header("Authorization", authorization);
        if (!"GET".equals(method)) {
            Csrf csrf = json.readValue(send("GET", "/api/csrf", null), Csrf.class);
            request.header(csrf.headerName(), csrf.token());
        }
        if (body != null) {
            request.header("Content-Type", "application/json");
        }
        var response = http.send(request.method(method, body == null
                        ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofString(body)).build(),
                HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if (response.statusCode() / 100 == 2) {
            return response.body();
        }
        String message = switch (response.statusCode()) {
            case 401 -> "Сервер отклонил логин или пароль.";
            case 403 -> "Действие недоступно для текущей роли или сеанса.";
            case 400 -> validationMessage(response.body());
            default -> "Сервер вернул HTTP " + response.statusCode() + ".";
        };
        throw new IOException(message);
    }

    private String validationMessage(String body) {
        try {
            return json.readTree(body).path("detail").asString("Проверь поля задачи.");
        } catch (RuntimeException exception) {
            return "Проверь поля задачи.";
        }
    }
}

```
Код класса TaskManagerForm:
``` Java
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
            button(toolbar, "Сменить статус", this::changeStatus);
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
```

## Вывод

Был разработан клиент для работы с серверной частью приложения. Клиент отображает подробности задач и выполняет операции добавления и удаления. PostgreSQL хранит данные и журналы, а сервер ограничивает удаление ролью модератора.
