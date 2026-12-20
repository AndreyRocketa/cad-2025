# Отчет о лабораторной работе 2. Spring MVC
## Цель работы
Получить практические навыки работы с Spring Framework.
## Выполнение работы

На Java и Spring Boot разработано веб-приложение для управления задачами.

- `Task` хранит идентификатор, название, описание, статус выполнения и категорию задачи. `Category` хранит идентификатор и название категории.
- `TaskController` принимает запросы, передаёт данные шаблону `index.html` и вызывает методы `TaskService`. Сервис проверяет введённые данные, а `TaskRepository` хранит задачи и категории в памяти приложения. При перезапуске список очищается.
- На главной странице можно добавить задачу, отметить её выполненной, вернуть в работу или удалить. После успешного изменения контроллер перенаправляет браузер на главную страницу. Обновление статуса и удаление выполняются через POST.

### Дополнительное задание
Пользовательский интерфейс приложения представлен на рисунке 1.

<img width="1021" height="677" alt="image" src="https://github.com/user-attachments/assets/7ccf87ef-33f1-47cd-a424-a51a00dd6a2e" />

Рисунок 1 - Интерфейс

В разделе «Категории» можно создать категорию, например «Учеба», «Личные дела» или «Работа». После сохранения категория появляется в списке и становится доступной в форме «Новая задача». У каждой задачи отображается выбранная категория. Задачу можно создать и без категории.
Приложение убирает пробелы по краям названия и отклоняет пустые названия, названия длиннее 80 символов и повторы без учёта регистра.

### Демонстрация работы
Заполняем формы и нажимаем на кнопку "Добавить задачу".

<img width="786" height="468" alt="image" src="https://github.com/user-attachments/assets/99cf1e8a-932d-4146-807d-0465d29531e5" />

Рисунок 2 - Добавление задачи
Новая задача появилась в списке.

<img width="361" height="256" alt="image" src="https://github.com/user-attachments/assets/aff53a61-ac5e-432b-b313-cb5da1b8090b" />

Рисунок 3 - Новая задача

После нажатия на кнопку "Отметить выполненной" статус задачи меняется на "Выполнена"

<img width="291" height="243" alt="image" src="https://github.com/user-attachments/assets/815e394b-b653-417f-9fb8-7b04ae4313e8" />

Рисунок 4 - Измененный статус задачи

Код Методов addCategory, addTask:

``` Java
 public void addCategory(String name) {
        String normalizedName = name.strip();
        if (normalizedName.isEmpty() || normalizedName.length() > 80) {
            throw new IllegalArgumentException("Введите название категории длиной от 1 до 80 символов.");
        }
        if (!repository.addCategory(normalizedName)) {
            throw new IllegalArgumentException("Категория с таким названием уже есть.");
        }
    }

    public void addTask(String title, String description, Long categoryId) {
        String normalizedTitle = title.strip();
        if (normalizedTitle.isEmpty() || normalizedTitle.length() > 120) {
            throw new IllegalArgumentException("Введите название задачи длиной от 1 до 120 символов.");
        }

        Category category = null;
        if (categoryId != null) {
            category = repository.findCategory(categoryId);
            if (category == null) {
                throw new IllegalArgumentException("Выберите существующую категорию.");
            }
        }
        repository.addTask(normalizedTitle, description.strip(), category);
    }
```
## Вывод
В ходе работы реализовано приложение на Spring MVC с разделением на модель, представление, контроллер, сервис и репозиторий. Дополнительное задание выполнено: пользователь может создавать категории и назначать их задачам через веб-интерфейс.
