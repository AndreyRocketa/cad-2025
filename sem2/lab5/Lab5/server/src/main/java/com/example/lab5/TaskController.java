package com.example.lab5;

import java.security.Principal;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class TaskController {
    private final TaskService service;
    private final LoginHistoryRepository logins;

    public TaskController(TaskService service, LoginHistoryRepository logins) {
        this.service = service;
        this.logins = logins;
    }

    @GetMapping("/")
    public String index(HttpServletRequest request, Model model) {
        model.addAttribute("username", request.getUserPrincipal().getName());
        model.addAttribute("canModerate", request.isUserInRole("MODERATOR"));
        model.addAttribute("canCreateCategory", request.isUserInRole("CATEGORY_MANAGER"));
        model.addAttribute("tasks", service.listTasks());
        model.addAttribute("categories", service.listCategories());
        model.addAttribute("priorities", Priority.values());
        if (request.isUserInRole("MODERATOR")) {
            model.addAttribute("historyIds", service.taskIdsWithHistory());
        }
        return "index";
    }

    @PostMapping("/addTask")
    public String addTask(@RequestParam String title, @RequestParam(defaultValue = "") String description,
                          @RequestParam(defaultValue = "NORMAL") Priority priority,
                          @RequestParam(required = false) Long categoryId, Principal principal,
                          RedirectAttributes redirect) {
        return change(() -> service.addTask(title, description, priority, categoryId, principal.getName()), redirect);
    }

    @PreAuthorize("hasRole('CATEGORY_MANAGER')")
    @PostMapping("/addCategory")
    public String addCategory(@RequestParam String name, RedirectAttributes redirect) {
        try {
            return change(() -> service.addCategory(name), redirect);
        } catch (DataIntegrityViolationException ex) {
            redirect.addFlashAttribute("error", "Такая категория уже существует.");
            return "redirect:/";
        }
    }

    @PreAuthorize("hasRole('MODERATOR')")
    @PostMapping("/updateTask/{id}")
    public String updateTask(@PathVariable long id, @RequestParam boolean completed, RedirectAttributes redirect) {
        return change(() -> service.setCompleted(id, completed), redirect);
    }

    @PreAuthorize("hasRole('MODERATOR')")
    @PostMapping("/deleteTask/{id}")
    public String deleteTask(@PathVariable long id, RedirectAttributes redirect) {
        return change(() -> service.delete(id), redirect);
    }

    @PreAuthorize("hasRole('MODERATOR')")
    @PostMapping("/tasks/{id}/subtasks")
    public String addSubtask(@PathVariable long id, @RequestParam String description, RedirectAttributes redirect) {
        return change(() -> service.addSubtask(id, description), redirect);
    }

    @PreAuthorize("hasRole('MODERATOR')")
    @PostMapping("/tasks/{id}/subtasks/{subtaskId}")
    public String updateSubtask(@PathVariable long id, @PathVariable long subtaskId,
                                @RequestParam boolean completed, RedirectAttributes redirect) {
        return change(() -> service.setSubtaskCompleted(id, subtaskId, completed), redirect);
    }

    @PreAuthorize("hasRole('MODERATOR')")
    @GetMapping("/tasks/{id}/history")
    public String taskHistory(@PathVariable long id, Model model) {
        model.addAttribute("taskId", id);
        model.addAttribute("changes", service.history(id));
        return "task-history";
    }

    @GetMapping("/login-history")
    public String loginHistory(Principal principal, Model model) {
        model.addAttribute("logins", logins.findByUserUsernameOrderByIdDesc(principal.getName()));
        return "login-history";
    }

    private String change(Runnable action, RedirectAttributes redirect) {
        try {
            action.run();
        } catch (IllegalArgumentException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/";
    }
}
