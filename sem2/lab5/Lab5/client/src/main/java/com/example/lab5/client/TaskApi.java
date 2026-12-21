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

<<<<<<< HEAD
    public void setCompleted(long id, boolean completed) throws IOException, InterruptedException {
        send("PUT", "/api/tasks/" + id + "/status",
                json.writeValueAsString(java.util.Map.of("completed", completed)));
    }

=======
>>>>>>> 22f4536e3bfb00b63d42182da653b0a03e2cf1bf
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
<<<<<<< HEAD
=======
            // Basic authentication can rotate the cookie after each request.
>>>>>>> 22f4536e3bfb00b63d42182da653b0a03e2cf1bf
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
