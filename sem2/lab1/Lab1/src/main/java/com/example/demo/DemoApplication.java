package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class DemoApplication {

	public static void main(String[] args) {
		SpringApplication.run(DemoApplication.class, args);
	}

}
// Invoke-RestMethod -Uri "http://localhost:8080/messages" -Method Delete Очистка

// Invoke-RestMethod -Uri "http://localhost:8080/messages" `
//  -Method Post -ContentType "text/plain; charset=utf-8" `    Сообщение
//  -Body "Текст!"