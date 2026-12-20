package com.example.lab3;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class TaskController {

    private final TaskService service;

    public TaskController(TaskService service) {
        this.service = service;
    }

    @ModelAttribute
    public void addAccessFlags(HttpServletRequest request, Model model) {
        model.addAttribute("username", request.getUserPrincipal().getName());
        model.addAttribute("canModerate", request.isUserInRole("MODERATOR"));
        model.addAttribute("canCreateCategory", request.isUserInRole("CATEGORY_MANAGER"));
    }

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("categories", service.getAllCategories());
        model.addAttribute("tasks", service.getAllTasks());
        return "index";
    }

    @PostMapping("/addTask")
    public String addTask(@RequestParam String title,
                          @RequestParam(defaultValue = "") String description,
                          @RequestParam(required = false) Long categoryId,
                          Model model) {
        try {
            service.addTask(title, description, categoryId);
        } catch (IllegalArgumentException ex) {
            model.addAttribute("taskError", ex.getMessage());
            model.addAttribute("taskTitle", title);
            model.addAttribute("taskDescription", description);
            model.addAttribute("taskCategoryId", categoryId);
            return index(model);
        }
        return "redirect:/";
    }

    @PreAuthorize("hasRole('CATEGORY_MANAGER')")
    @PostMapping("/addCategory")
    public String addCategory(@RequestParam String name, Model model) {
        try {
            service.addCategory(name);
        } catch (IllegalArgumentException ex) {
            model.addAttribute("categoryError", ex.getMessage());
            model.addAttribute("categoryName", name);
            return index(model);
        }
        return "redirect:/";
    }

    @PreAuthorize("hasRole('MODERATOR')")
    @PostMapping("/updateTask/{id}")
    public String updateTask(@PathVariable long id, @RequestParam boolean completed) {
        service.updateStatus(id, completed);
        return "redirect:/";
    }

    @PreAuthorize("hasRole('MODERATOR')")
    @PostMapping("/deleteTask/{id}")
    public String deleteTask(@PathVariable long id) {
        service.deleteTask(id);
        return "redirect:/";
    }
}
