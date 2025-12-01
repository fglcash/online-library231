package com.library.onlinelibrary.service;

import com.library.onlinelibrary.entity.User;
import com.library.onlinelibrary.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Пользователь не найден: " + username));

        user.setLastLogin(LocalDateTime.now());
        userRepository.save(user);

        return user;
    }

    public User registerUser(User user) {
        // Проверка уникальности username
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new RuntimeException("Имя пользователя '" + user.getUsername() + "' уже занято");
        }

        // Проверка уникальности email
        if (user.getEmail() != null && userRepository.existsByEmail(user.getEmail())) {
            throw new RuntimeException("Email '" + user.getEmail() + "' уже зарегистрирован");
        }

        // Проверка уникальности телефона
        if (user.getPhone() != null && !user.getPhone().trim().isEmpty() &&
                userRepository.existsByPhone(user.getPhone())) {
            throw new RuntimeException("Телефон '" + user.getPhone() + "' уже зарегистрирован");
        }

        // Проверка пароля для нового пользователя
        if (user.getPassword() == null || user.getPassword().trim().isEmpty()) {
            throw new RuntimeException("Пароль обязателен для нового пользователя");
        }

        if (user.getPassword().length() < 6) {
            throw new RuntimeException("Пароль должен содержать минимум 6 символов");
        }

        // Шифрование пароля
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        // Установка роли по умолчанию, если не указана
        if (user.getRole() == null) {
            user.setRole("ROLE_USER");
        }

        // Установка даты создания
        user.setCreatedAt(LocalDateTime.now());
        user.setEnabled(true);

        return userRepository.save(user);
    }

    // Метод для обновления пользователя с изменением роли и пароля
    public User updateUserWithRole(User user) {
        User existingUser = userRepository.findById(user.getId())
                .orElseThrow(() -> new RuntimeException("Пользователь не найден"));

        // Проверка уникальности email (исключая текущего пользователя)
        if (user.getEmail() != null && !user.getEmail().equals(existingUser.getEmail()) &&
                userRepository.existsByEmail(user.getEmail())) {
            throw new RuntimeException("Email '" + user.getEmail() + "' уже зарегистрирован");
        }

        // Проверка уникальности телефона (исключая текущего пользователя)
        if (user.getPhone() != null && !user.getPhone().trim().isEmpty() &&
                !user.getPhone().equals(existingUser.getPhone()) &&
                userRepository.existsByPhone(user.getPhone())) {
            throw new RuntimeException("Телефон '" + user.getPhone() + "' уже зарегистрирован");
        }

        // Обновление полей
        existingUser.setFirstName(user.getFirstName());
        existingUser.setLastName(user.getLastName());
        existingUser.setEmail(user.getEmail());
        existingUser.setPhone(user.getPhone());
        existingUser.setRole(user.getRole());
        existingUser.setEnabled(user.isEnabled());

        // Обновление пароля, если он указан
        if (user.getPassword() != null && !user.getPassword().trim().isEmpty()) {
            if (user.getPassword().length() < 6) {
                throw new RuntimeException("Пароль должен содержать минимум 6 символов");
            }
            existingUser.setPassword(passwordEncoder.encode(user.getPassword()));
        }

        return userRepository.save(existingUser);
    }

    // Простой метод для обновления базовой информации
    public User updateUser(User user) {
        User existingUser = userRepository.findById(user.getId())
                .orElseThrow(() -> new RuntimeException("Пользователь не найден"));

        existingUser.setFirstName(user.getFirstName());
        existingUser.setLastName(user.getLastName());
        existingUser.setEmail(user.getEmail());
        existingUser.setPhone(user.getPhone());
        existingUser.setEnabled(user.isEnabled());

        return userRepository.save(existingUser);
    }

    public void changePassword(Long userId, String newPassword) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Пользователь не найден"));

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    public List<User> findAll() {
        return userRepository.findAll();
    }

    public Page<User> findAllPaginated(Pageable pageable) {
        return userRepository.findAll(pageable);
    }

    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }

    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }

    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    public boolean existsByPhone(String phone) {
        return userRepository.existsByPhone(phone);
    }

    public long getUserCount() {
        return userRepository.count();
    }

    public List<User> findUsersByRole(String role) {
        return userRepository.findByRole(role);
    }

    // Метод для поиска пользователей
    public List<User> findUsersBySearch(String search) {
        List<User> allUsers = userRepository.findAll();
        return allUsers.stream()
                .filter(user -> user.getFullName().toLowerCase().contains(search.toLowerCase()) ||
                        user.getUsername().toLowerCase().contains(search.toLowerCase()) ||
                        (user.getEmail() != null && user.getEmail().toLowerCase().contains(search.toLowerCase())))
                .collect(Collectors.toList());
    }
}