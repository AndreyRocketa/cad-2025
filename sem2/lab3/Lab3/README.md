# Отчет о лабораторной работе 3. Spring Security

## Цель работы

Получить практические навыки работы с Spring Framework.

## Выполнение работы

За основу взято приложение со списком задач и категориями из лабораторной работы № 2. В Maven добавлена зависимость `spring-boot-starter-security`.

В классе `SecurityConfig` настроены стандартная форма входа, выход из системы и три учебные учётные записи в памяти. Пароли обрабатываются через `PasswordEncoder`. Метод `TaskController`, отвечает за смену статуса, удаление и создание категорий, а контроллер проверяет права при обработке запросов. Формы отправляют POST-запросы.

Таблица 1 - Роли

| Роль | Логин | Пароль           | Доступ |
| --- | --- |------------------| --- |
| `USER` | `user` | `user-demo`      | Просмотр и добавление задач с выбором категории |
| `MODERATOR` | `moderator` | `moderator-demo` | Просмотр и добавление задач, смена статуса, удаление |
| `CATEGORY_MANAGER` | `category-manager` | `category-demo`  | Просмотр и добавление задач, создание категорий |


Роль CATEGORY_MANAGER использует функцию создания категорий из лабораторной работы № 2. Менеджер вводит название, после сохранения категория становится доступной всем трём ролям в форме добавления задачи. Повторяющиеся названия отклоняются.

На рисунке 1 представлено окно авторизации.

<img width="430" height="256" alt="image" src="https://github.com/user-attachments/assets/c8979b5e-fef1-4221-af72-bbc0465a047b" />

Рисунок 1 - Окно авторизации

Авторизация под ролью "CATEGORY_MANAGER" дает возможность управлять категориями и создавать задачи.

<img width="820" height="485" alt="image" src="https://github.com/user-attachments/assets/9a29183f-2131-4cb7-873b-6dd2ab0eb392" />

Рисунок 2 - Окно CATEGORY_MANAGER

Роль "USER" позволяет добавлять задачи, но не категории. Также не позволяет управлять статусом задачи.

<img width="942" height="913" alt="image" src="https://github.com/user-attachments/assets/6a92e2d9-4298-4b33-a4a0-4b22e74bfa51" />

Рисунок 3 - Окно USER

Роль "модератор" позволяет управлять статусом задачи и удалять задачи, но не может управлять категориями. Все три роли имеют возможность добавлять задачи.

<img width="605" height="959" alt="image" src="https://github.com/user-attachments/assets/49912e41-97ec-47da-b32d-d692c9821501" />

Рисунок 4 - Окно модератора

Код класса SecurityConfig:
``` Java
package com.example.lab3;

import jakarta.servlet.DispatcherType;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .authorizeHttpRequests(requests -> requests
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers("/styles.css").permitAll()
                        .anyRequest().authenticated())
                .formLogin(Customizer.withDefaults())
                .logout(Customizer.withDefaults())
                .build();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    @Bean
    InMemoryUserDetailsManager userDetailsService(PasswordEncoder encoder) {
        return new InMemoryUserDetailsManager(
                User.withUsername("user").password(encoder.encode("user-demo")).roles("USER").build(),
                User.withUsername("moderator").password(encoder.encode("moderator-demo")).roles("MODERATOR").build(),
                User.withUsername("category-manager").password(encoder.encode("category-demo"))
                        .roles("CATEGORY_MANAGER").build());
    }
}
```
Код класса TaskController:
```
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
```

## Вывод

Доработано приложение из Лабораторной работы 2. В приложении настроена аутентификация и разграничены права на операции с задачами и категориями.
