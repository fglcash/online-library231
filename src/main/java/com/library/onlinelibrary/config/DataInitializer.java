package com.library.onlinelibrary.config;

import com.library.onlinelibrary.entity.*;
import com.library.onlinelibrary.repository.*;
import com.library.onlinelibrary.service.UserService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Arrays;

@Component
public class DataInitializer implements CommandLineRunner {

    private final AuthorRepository authorRepository;
    private final GenreRepository genreRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;
    private final UserService userService;

    public DataInitializer(AuthorRepository authorRepository,
                           GenreRepository genreRepository,
                           BookRepository bookRepository,
                           UserRepository userRepository,
                           UserService userService) {
        this.authorRepository = authorRepository;
        this.genreRepository = genreRepository;
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
        this.userService = userService;
    }

    @Override
    public void run(String... args) throws Exception {
        initGenres();
        initAuthors();
        initBooks();
        initUsers();
    }

    private void initGenres() {
        if (genreRepository.count() == 0) {
            Genre fiction = new Genre("Фантастика", "Научная фантастика и фэнтези");
            Genre detective = new Genre("Детектив", "Криминальные романы и триллеры");
            Genre novel = new Genre("Роман", "Любовные и исторические романы");
            Genre classic = new Genre("Классика", "Классическая литература");
            Genre fantasy = new Genre("Фэнтези", "Магические миры и эпические приключения");
            Genre science = new Genre("Научная литература", "Научно-популярные книги");

            genreRepository.saveAll(Arrays.asList(fiction, detective, novel, classic, fantasy, science));
            System.out.println("✅ Жанры инициализированы");
        }
    }

    private void initAuthors() {
        if (authorRepository.count() == 0) {
            Author asimov = new Author(
                    "Айзек Азимов",
                    "Американский писатель-фантаст, биохимик. Один из известнейших мастеров научной фантастики.",
                    LocalDate.of(1920, 1, 2),
                    "США"
            );

            Author doyle = new Author(
                    "Артур Конан Дойл",
                    "Шотландский и английский врач и писатель. Создатель Шерлока Холмса.",
                    LocalDate.of(1859, 5, 22),
                    "Великобритания"
            );

            Author tolstoy = new Author(
                    "Лев Толстой",
                    "Один из наиболее известных русских писателей и мыслителей.",
                    LocalDate.of(1828, 9, 9),
                    "Россия"
            );

            Author rowling = new Author(
                    "Джоан Роулинг",
                    "Британская писательница, автор серии романов о Гарри Поттере.",
                    LocalDate.of(1965, 7, 31),
                    "Великобритания"
            );

            authorRepository.saveAll(Arrays.asList(asimov, doyle, tolstoy, rowling));
            System.out.println("✅ Авторы инициализированы");
        }
    }

    private void initBooks() {
        if (bookRepository.count() == 0) {
            Genre fiction = genreRepository.findByName("Фантастика").get();
            Genre detective = genreRepository.findByName("Детектив").get();
            Genre classic = genreRepository.findByName("Классика").get();
            Genre fantasy = genreRepository.findByName("Фэнтези").get();

            Author asimov = authorRepository.findByName("Айзек Азимов").get();
            Author doyle = authorRepository.findByName("Артур Конан Дойл").get();
            Author tolstoy = authorRepository.findByName("Лев Толстой").get();
            Author rowling = authorRepository.findByName("Джоан Роулинг").get();

            Book foundation = new Book(
                    "Основание",
                    "Эпическая сага о Галактической Империи и попытке сохранить знания человечества в период упадка.",
                    1951,
                    "978-5171502805",
                    asimov,
                    fiction
            );
            foundation.setCoverImage("/images/covers/foundation.jpg");

            Book iRobot = new Book(
                    "Я, робот",
                    "Сборник научно-фантастических рассказов, посвящённый теме взаимодействия людей и роботов.",
                    1950,
                    "978-5171502806",
                    asimov,
                    fiction
            );
            iRobot.setCoverImage("/images/covers/I_robot.jpg");

            Book sherlock = new Book(
                    "Приключения Шерлока Холмса",
                    "Сборник детективных рассказов о знаменитом сыщике Шерлоке Холмсе.",
                    1892,
                    "978-5171502807",
                    doyle,
                    detective
            );
            sherlock.setCoverImage("/images/covers/Sherlock.jpg");

            Book warAndPeace = new Book(
                    "Война и мир",
                    "Роман-эпопея, описывающий русское общество в эпоху войн против Наполеона.",
                    1869,
                    "978-5171502808",
                    tolstoy,
                    classic
            );
            warAndPeace.setCoverImage("/images/covers/warAndPeace.jpg");

            Book harryPotter = new Book(
                    "Гарри Поттер и философский камень",
                    "Первая книга серии о юном волшебнике Гарри Поттере.",
                    1997,
                    "978-5171502810",
                    rowling,
                    fantasy
            );
            harryPotter.setCoverImage("/images/covers/harry_potter.jpg");

            bookRepository.saveAll(Arrays.asList(foundation, iRobot, sherlock, warAndPeace, harryPotter));
            System.out.println("✅ Книги инициализированы");
        }
    }

    private void initUsers() {
        if (userRepository.count() == 0) {
            // Создаем пользователей через конструктор
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword("admin123"); // Будет зашифрован в сервисе
            admin.setEmail("admin@library.com");
            admin.setFirstName("Администратор");
            admin.setLastName("Системы");
            admin.setPhone("+7 (999) 123-45-67");
            admin.setRole("ROLE_ADMIN");

            User user = new User();
            user.setUsername("user");
            user.setPassword("user123");
            user.setEmail("user@library.com");
            user.setFirstName("Иван");
            user.setLastName("Петров");
            user.setPhone("+7 (999) 765-43-21");
            user.setRole("ROLE_USER");

            User reader = new User();
            reader.setUsername("reader");
            reader.setPassword("reader123");
            reader.setEmail("reader@library.com");
            reader.setFirstName("Мария");
            reader.setLastName("Сидорова");
            reader.setRole("ROLE_USER");

            // Регистрируем через сервис (пароль зашифруется)
            userService.registerUser(admin);
            userService.registerUser(user);
            userService.registerUser(reader);

            System.out.println("✅ Тестовые пользователи созданы:");
            System.out.println("   👑 Админ: admin / admin123");
            System.out.println("   👤 Пользователь: user / user123");
            System.out.println("   👤 Читатель: reader / reader123");
        }
    }
}