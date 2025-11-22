package com.library.onlinelibrary.repository;

import com.library.onlinelibrary.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // Поиск по username
    Optional<User> findByUsername(String username);

    // Поиск по email
    Optional<User> findByEmail(String email);

    // Проверка существования
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);

    // Поиск по роли
    List<User> findByRole(String role);

    // Поиск активных пользователей
    List<User> findByEnabledTrue();

    // Поиск по имени/фамилии
    @Query("SELECT u FROM User u WHERE " +
            "LOWER(u.firstName) LIKE LOWER(CONCAT('%', :name, '%')) OR " +
            "LOWER(u.lastName) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<User> findByFirstNameOrLastNameContainingIgnoreCase(String name);

    // Количество пользователей по роли
    long countByRole(String role);
}