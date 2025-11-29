package com.library.onlinelibrary;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;


@SpringBootApplication
@EnableConfigurationProperties
public class OnlineLibraryApplication {

	public static void main(String[] args) {
		SpringApplication.run(OnlineLibraryApplication.class, args);

		// Вывод информации о приложении после запуска
		printApplicationInfo();
	}

	/**
	 * Выводит информацию о приложении в консоль
	 */
	private static void printApplicationInfo() {
		try {
			// Небольшая задержка для полной инициализации Spring контекста
			Thread.sleep(1000);

			System.out.println("\n" +
					"╔═════════════════════════════════════════════════════════════╗\n" +
					"║                   ОНЛАЙН БИБЛИОТЕКА                         ║\n" +
					"║                    Успешно запущена!                        ║\n" +
					"╠═════════════════════════════════════════════════════════════╣\n" +
					"║  🌐 Локальный сервер: http://localhost:8080                 ║\n" +
					"║  📚 Главная страница: http://localhost:8080/                ║\n" +
					"║  🔐 Админ панель: http://localhost:8080/admin/books         ║\n" +
					"║  👤 Админ доступ: admin / admin123                          ║\n" +
					"║  👥 Пользователь: user / user123                            ║\n" +
					"╠═════════════════════════════════════════════════════════════╣\n" +
					"║  📊 База данных: MySQL - online_library                     ║\n" +
					"║  🎨 Frontend: Thymeleaf + Bootstrap 5                       ║\n" +
					"║  🔒 Безопасность: Spring Security                           ║\n" +
					"╚═════════════════════════════════════════════════════════════╝\n"
			);

			// Дополнительная информация для разработчика
			System.out.println("🚀 Приложение готово к работе!");
			System.out.println("📖 Доступные функции:");
			System.out.println("   • Просмотр каталога книг");
			System.out.println("   • Поиск и фильтрация книг");
			System.out.println("   • Регистрация и авторизация пользователей");
			System.out.println("   • CRUD операции для администраторов");
			System.out.println("   • Управление авторами и жанрами");
			System.out.println("");

		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			System.out.println("✅ Приложение Online Library запущено");
		}
	}
}