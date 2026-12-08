# Отчет о лабораторной работе 1. Введение в Spring Boot

## Цель работы
Получить практические навыки работы с Spring Framework. 
## Выполнение работы
Сгенерировали проект Spring со следующими параметрами:
<img width="842" height="837" alt="image" src="https://github.com/user-attachments/assets/30418f3e-f1c1-4f04-87b4-251e5349443b" />

Рисунок 1 - Параметры проекта

Структура проекта представлена на рисунке 2.

<img width="370" height="516" alt="image" src="https://github.com/user-attachments/assets/7e976b02-e58e-4f38-8380-ab4b474a73e1" />

Рисунок 2 - Структура проекта

После запуска в терминале появилось сообщение с версией Spring.

<img width="486" height="255" alt="image" src="https://github.com/user-attachments/assets/00ab8437-f492-47ad-a538-839c85525648" />

Рисунок 3 - Вывод консоли

Было разработано Веб-приложение для выполнения запросов.
Для реализации функций обработки сообщений создан класс MessageController, в котором реализованы все методы приложения. Полный код класса:
```java
package com.example.demo;
import java.util.ArrayList;
import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
@RestController
public class MessageController {

    private final List<String> userMessages = new ArrayList<>();

    @GetMapping("/")
    public String helloWorld() {
        return "Hello, World!";
    }

    @GetMapping("/messages")
    public synchronized List<String> getAllMessages() {
        return List.copyOf(userMessages);
    }

    @PostMapping("/messages")
    public synchronized String publishMessage(@RequestBody String message) {
        userMessages.add(message);
        return "Message published successfully!";
    }

    @PutMapping("/messages/{index}")
    public synchronized String updateMessage(@PathVariable("index") int index, @RequestBody String message) {
        if (index >= 0 && index < userMessages.size()) {
            userMessages.set(index, message);
            return "Message updated successfully!";
        }
        return "Message not found at index " + index;
    }

    @DeleteMapping("/messages/{index}")
    public synchronized String deleteMessage(@PathVariable("index") int index) {
        if (index >= 0 && index < userMessages.size()) {
            userMessages.remove(index);
            return "Message deleted successfully!";
        }
        return "Message not found at index " + index;
    }

    @DeleteMapping("/messages")
    public synchronized String clearAllMessages() {
        userMessages.clear();
        return "All messages cleared successfully!";
    }
}

```
После запуска приложения, в браузере по адресу localhost:8080 открывается страница приветствия.

<img width="444" height="143" alt="image" src="https://github.com/user-attachments/assets/b3671a45-7f6a-4a7a-97c1-1821fd593237" />

Рисунок 4 - Окно браузера

По адресу localhost:8080/messages открывается пустой список сообщений.

<img width="957" height="167" alt="image" src="https://github.com/user-attachments/assets/694ab257-41ba-4623-8bbd-c92ccf08a416" />

Рисунок 5 - Окно браузера

Были добавлены 2 сообщения.

<img width="1215" height="218" alt="image" src="https://github.com/user-attachments/assets/7fa5b1db-cf10-48b4-b4ea-b1d907a52ef1" />

Рисунок 6 - Терминал

<img width="244" height="126" alt="image" src="https://github.com/user-attachments/assets/a1b1a0ff-7a77-4ae2-8f07-ae57d340fb89" />

Рисунок 7 - Окно браузера

Выполним замену второго сообщения.

<img width="1816" height="115" alt="image" src="https://github.com/user-attachments/assets/a6a0f5aa-cecf-4048-95cb-23d15c05b9a8" />

Рисунок 8 - Терминал

<img width="256" height="94" alt="image" src="https://github.com/user-attachments/assets/b4456557-bf20-4008-b6f9-74868265ce99" />

Рисунок 9 - замененное сообщение

Реализован новый метод очистки всех сообщений. Код метода:
```Java
@DeleteMapping("/messages")
    public synchronized String clearAllMessages() {
        userMessages.clear();
        return "All messages cleared successfully!";
    }
```
Метод вызывается командой ```Invoke-RestMethod -Uri "http://localhost:8080/messages" -Method Delete```
Метод удаляет сообщения и отправляет в терминал "All messages cleared successfully!"

<img width="502" height="178" alt="image" src="https://github.com/user-attachments/assets/adf7f710-f8c0-4b2c-b54a-8193880308ad" />

Рисунок 10 - Очищенный список сообщений

## Вывод
Получил практические навыки работы с Spring Framework.
