package com.example.lab5;

import java.time.Instant;
import java.util.List;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class TaskApiController {
    private final TaskService tasks;
    private final AppUserRepository users;
    private final LoginHistoryRepository logins;

    public TaskApiController(TaskService tasks, AppUserRepository users, LoginHistoryRepository logins) {
        this.tasks = tasks;
        this.users = users;
        this.logins = logins;
    }

    @GetMapping("/csrf")
    public CsrfResponse csrf(CsrfToken token) {
        return new CsrfResponse(token.getHeaderName(), token.getToken());
    }

    @PostMapping("/session")
    public SessionResponse login(Authentication authentication, HttpServletRequest request) {
        AppUser user = users.findByUsername(authentication.getName()).orElseThrow();
        logins.save(new LoginHistory(Instant.now(), user, request.getRemoteAddr()));
        return new SessionResponse(user.getUsername(), user.getEmail(), user.getRole());
    }

    @GetMapping({"", "/tasks"})
    public List<TaskResponse> list() {
        return tasks.listTasks().stream().map(TaskResponse::from).toList();
    }

    @GetMapping("/categories")
    public List<CategoryResponse> categories() {
        return tasks.listCategories().stream()
                .map(category -> new CategoryResponse(category.getId(), category.getName()))
                .toList();
    }

    @PostMapping(path = "/tasks", consumes = "application/json")
    @ResponseStatus(HttpStatus.CREATED)
    public void add(@RequestBody CreateTask input, Authentication authentication) {
        if (input.title() == null) {
            throw new IllegalArgumentException("Укажи название задачи.");
        }
        tasks.addTask(input.title(), input.description() == null ? "" : input.description(),
                input.priority() == null ? Priority.NORMAL : input.priority(),
                input.categoryId(), authentication.getName());
    }

<<<<<<< HEAD
    @PutMapping(path = "/tasks/{id}/status", consumes = "application/json")
    @PreAuthorize("hasRole('MODERATOR')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateStatus(@PathVariable long id, @RequestBody TaskStatus input) {
        if (input.completed() == null) {
            throw new IllegalArgumentException("Укажи новый статус задачи.");
        }
        tasks.setCompleted(id, input.completed());
    }

=======
>>>>>>> 22f4536e3bfb00b63d42182da653b0a03e2cf1bf
    @DeleteMapping("/tasks/{id}")
    @PreAuthorize("hasRole('MODERATOR')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        tasks.delete(id);
    }

    @GetMapping("/login-history")
    public List<LoginResponse> loginHistory(Authentication authentication) {
        return logins.findByUserUsernameOrderByIdDesc(authentication.getName()).stream()
                .map(login -> new LoginResponse(login.getLoggedInAt().toString(), login.getIpAddress()))
                .toList();
    }

    @GetMapping("/task-history")
    @PreAuthorize("hasRole('MODERATOR')")
    public List<Long> historyIds() {
        return tasks.taskIdsWithHistory();
    }

    @GetMapping("/tasks/{id}/history")
    @PreAuthorize("hasRole('MODERATOR')")
    public List<HistoryResponse> taskHistory(@PathVariable long id) {
        return tasks.history(id).stream()
                .map(change -> new HistoryResponse(change.getChangedAt().toString(),
                        change.getOldState(), change.getNewState()))
                .toList();
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail invalidInput(IllegalArgumentException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, exception.getMessage());
    }

    public record CsrfResponse(String headerName, String token) { }
    public record SessionResponse(String username, String email, String role) { }
    public record CategoryResponse(long id, String name) { }
    public record CreateTask(String title, String description, Priority priority, Long categoryId) { }
<<<<<<< HEAD
    public record TaskStatus(Boolean completed) { }
=======
>>>>>>> 22f4536e3bfb00b63d42182da653b0a03e2cf1bf
    public record LoginResponse(String date, String ipAddress) { }
    public record HistoryResponse(String date, String oldState, String newState) { }
    public record SubtaskResponse(long id, String description, boolean completed) { }

    public record TaskResponse(long id, String title, String description, boolean completed, String createdAt,
                               Priority priority, String category, String owner, List<SubtaskResponse> subtasks) {
        static TaskResponse from(TaskService.TaskView view) {
            Task task = view.task();
            List<SubtaskResponse> subtasks = view.subtasks().stream()
                    .map(item -> new SubtaskResponse(item.getId(), item.getDescription(), item.isCompleted()))
                    .toList();
            return new TaskResponse(task.getId(), task.getTitle(), task.getDescription(), task.isCompleted(),
                    task.getCreatedAt().toString(), task.getPriority(),
                    task.getCategory() == null ? null : task.getCategory().getName(), task.getOwner().getUsername(), subtasks);
        }
    }
}
