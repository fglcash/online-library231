package com.library.onlinelibrary.config;

import com.library.onlinelibrary.entity.User;
import com.library.onlinelibrary.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserService userService;

    @Override
    public void run(String... args) throws Exception {
        // Создаем администратора, если его нет
        if (!userService.findAll().stream().anyMatch(u -> u.getUsername().equals("admin"))) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword("admin123");
            admin.setEmail("admin@library.com");
            admin.setRole("ROLE_ADMIN");
            userService.registerUser(admin);
            System.out.println("✅ Администратор создан: admin / admin123");
        }

        // Создаем тестового пользователя
        if (!userService.findAll().stream().anyMatch(u -> u.getUsername().equals("user"))) {
            User user = new User();
            user.setUsername("user");
            user.setPassword("user123");
            user.setEmail("user@library.com");
            user.setRole("ROLE_USER");
            userService.registerUser(user);
            System.out.println("✅ Тестовый пользователь создан: user / user123");
        }
    }
}