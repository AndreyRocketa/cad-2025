# Отчет о лабораторной работе 4. Взаимодействие Spring и PostgreSQL

## Цель работы

получить практические навыки работы с Spring Framework.

## Выполнение работы

За основу взято приложение, разработанное в ходе выполнения лабораторной работы 3.

Вход в приложение настроен в классе `SecurityConfig`. Страницу `/login` формирует Spring Security. После успешного входа приложение записывает в `login_history` время, пользователя и IP-адрес. Контроллер `TaskController` передаёт данные в шаблоны Thymeleaf и проверяет права доступа к операциям.

Связи реализованы внешними ключами. Поля `tasks.owner_id` и `tasks.category_id` ссылаются на пользователя и категорию. Поля `sub_tasks.task_id` и `task_history.task_id` ссылаются на родительскую задачу, а `login_history.user_id` связывает вход с пользователем. У одной задачи может быть несколько подзадач и записей истории.

### Дополнительные задания

| Таблица | Что хранит и как используется |
| --- | --- |
| `tasks` | Название, описание, статус, время создания, приоритет, категорию и автора. Приоритет и категорию можно выбрать при добавлении задачи. |
| `sub_tasks` | Идентификатор, описание, статус и внешний ключ на задачу. Модератор может добавить несколько подзадач и менять их статус. |
| `app_users` | Идентификатор, логин, email, хеш пароля и роль. При добавлении задачи автор определяется по текущему сеансу. |
| `login_history` | Идентификатор, время успешного входа, пользователя и IP-адрес. Каждый пользователь видит свои записи по ссылке «Мои входы». |
| `task_history` | Идентификатор, время изменения, старое и новое состояние задачи и внешний ключ. В историю попадают создание, смена статуса, действия с подзадачами и удаление. |
| `categories` | Идентификатор и название категории. Менеджер добавляет категории, а другие пользователи могут назначать их задачам. |

Изменение задачи и запись истории выполняются в одной транзакции. При удалении задача скрывается из общего списка, а её запись и связанные данные остаются в базе для просмотра истории.

<<<<<<< HEAD:sem2/Lab4/README.md
### Запуск

На ПК установлена база данных PostgreSQL.


| Роль | Логин | Учебный пароль |
| --- | --- | --- |
| Пользователь | `user` | `user-demo` |
| Модератор | `moderator` | `moderator-demo` |
| Менеджер категорий | `category-manager` | `category-demo` |


=======
На ПК установлена база данных PostgreSQL.
Добавлена возможность установки приоритета задачам.

<img width="824" height="913" alt="image" src="https://github.com/user-attachments/assets/3bdcb306-1396-45b3-b4ec-e09c897856e0" />

Для каждой задачи можно посмотреть список изменений.

<img width="926" height="853" alt="image" src="https://github.com/user-attachments/assets/fe46690c-f209-46d3-b37e-2fa65dc425a4" />

Добавлена возможность посмотреть историю авторизаций.

<img width="410" height="315" alt="image" src="https://github.com/user-attachments/assets/02226af2-ff99-433a-b7b7-e7902808a09b" />

Все данные сохраняются в локальную базу данных. Содержимое таблицы истории задач в pgAdmin:

<img width="983" height="743" alt="image" src="https://github.com/user-attachments/assets/317458e3-9b62-4473-8fa7-b0707eb74498" />

Код класса LoginHistory:
``` Java
package com.example.lab4;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "login_history")
public class LoginHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Instant loggedInAt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private AppUser user;

    @Column(nullable = false, length = 45)
    private String ipAddress;

    protected LoginHistory() { }

    public LoginHistory(Instant loggedInAt, AppUser user, String ipAddress) {
        this.loggedInAt = loggedInAt;
        this.user = user;
        this.ipAddress = ipAddress;
    }

    public Long getId() { return id; }
    public Instant getLoggedInAt() { return loggedInAt; }
    public AppUser getUser() { return user; }
    public String getIpAddress() { return ipAddress; }
}

```
Для каждой задачи можно добавить подзадачу:

<img width="693" height="497" alt="image" src="https://github.com/user-attachments/assets/4a137a4a-1ff9-4358-99a0-93138f86b403" />

Код класса подзадач:
``` Java
package com.example.lab4;

import jakarta.persistence.*;

@Entity
@Table(name = "sub_tasks")
public class SubTask {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 500)
    private String description;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(nullable = false)
    private Task task;

    @Column(nullable = false)
    private boolean completed;

    protected SubTask() { }

    public SubTask(String description, Task task) {
        this.description = description;
        this.task = task;
    }

    public Long getId() { return id; }
    public String getDescription() { return description; }
    public Task getTask() { return task; }
    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }
}
```
Настройки подключения к БД:
```
spring.application.name=lab4
spring.config.import=optional:file:./lab4-local.properties
spring.datasource.url=${LAB4_DB_URL:jdbc:postgresql://127.0.0.1:5432/database1}
spring.datasource.username=${LAB4_DB_USER:lab4_app}
spring.datasource.password=${LAB4_DB_PASSWORD:}
spring.jpa.hibernate.ddl-auto=update
spring.jpa.open-in-view=false
server.address=127.0.0.1
```
Пароль указан в отдельном файле.
>>>>>>> 7880d2fee4ac36dff331b3f1993190f555ad4acd:sem2/lab4/Lab4/README.md
## Вывод

Список задач перенесён в PostgreSQL. Реализованы хранение дополнительных полей, связи задач с пользователями и подзадачами, а также журналы входов и изменений.
