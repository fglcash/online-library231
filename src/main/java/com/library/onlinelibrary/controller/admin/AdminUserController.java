package com.library.onlinelibrary.controller.admin;

import com.library.onlinelibrary.entity.User;
import com.library.onlinelibrary.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/admin/users")
public class AdminUserController {

    private final UserService userService;

    public AdminUserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public String listUsers(@RequestParam(value = "page", defaultValue = "0") int page,
                            @RequestParam(value = "size", defaultValue = "10") int size,
                            @RequestParam(value = "search", required = false) String search,
                            Model model) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<User> usersPage;

        if (search != null && !search.trim().isEmpty()) {
            // Используем существующий метод поиска
            List<User> users = userService.findUsersBySearch(search);
            // Создаем ручную пагинацию
            int start = (int) pageable.getOffset();
            int end = Math.min((start + pageable.getPageSize()), users.size());
            usersPage = new org.springframework.data.domain.PageImpl<>(
                    users.subList(start, end), pageable, users.size());

            model.addAttribute("search", search);
        } else {
            usersPage = userService.findAllPaginated(pageable);
        }

        model.addAttribute("usersPage", usersPage);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", usersPage.getTotalPages());

        return "admin/users/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        User user = new User();
        user.setEnabled(true); // По умолчанию активирован
        user.setRole("ROLE_USER"); // Роль по умолчанию

        model.addAttribute("user", user);
        model.addAttribute("isEdit", false);
        return "admin/users/form";
    }

    @PostMapping
    public String saveUser(@ModelAttribute User user,
                           @RequestParam(value = "isEdit", required = false) boolean isEdit,
                           RedirectAttributes redirectAttributes) {
        try {
            if (!isEdit) {
                // Создание нового пользователя
                userService.registerUser(user);
                redirectAttributes.addFlashAttribute("success",
                        "Пользователь " + user.getUsername() + " успешно создан!");
            } else {
                // Редактирование существующего пользователя
                userService.updateUserWithRole(user);
                redirectAttributes.addFlashAttribute("success",
                        "Пользователь " + user.getUsername() + " успешно обновлен!");
            }
            return "redirect:/admin/users";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error",
                    "Ошибка при сохранении пользователя: " + e.getMessage());
            redirectAttributes.addFlashAttribute("user", user);

            if (isEdit) {
                return "redirect:/admin/users/" + user.getId() + "/edit";
            } else {
                return "redirect:/admin/users/new";
            }
        }
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        Optional<User> userOptional = userService.findById(id);
        if (userOptional.isEmpty()) {
            model.addAttribute("error", "Пользователь не найден");
            return "redirect:/admin/users";
        }

        model.addAttribute("user", userOptional.get());
        model.addAttribute("isEdit", true);
        return "admin/users/form";
    }

    @GetMapping("/{id}")
    public String userDetails(@PathVariable Long id, Model model) {
        Optional<User> userOptional = userService.findById(id);
        if (userOptional.isEmpty()) {
            model.addAttribute("error", "Пользователь не найден");
            return "redirect:/admin/users";
        }

        model.addAttribute("user", userOptional.get());
        return "admin/users/details";
    }

    @GetMapping("/{id}/toggle-status")
    public String toggleUserStatus(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Optional<User> userOptional = userService.findById(id);
        if (userOptional.isPresent()) {
            User user = userOptional.get();
            user.setEnabled(!user.isEnabled());
            userService.updateUser(user);

            String status = user.isEnabled() ? "активирован" : "деактивирован";
            redirectAttributes.addFlashAttribute("success",
                    "Пользователь " + user.getUsername() + " " + status);
        } else {
            redirectAttributes.addFlashAttribute("error", "Пользователь не найден");
        }
        return "redirect:/admin/users";
    }

    @GetMapping("/{id}/make-admin")
    public String makeAdmin(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Optional<User> userOptional = userService.findById(id);
        if (userOptional.isPresent()) {
            User user = userOptional.get();
            user.setRole("ROLE_ADMIN");
            userService.updateUser(user);

            redirectAttributes.addFlashAttribute("success",
                    "Пользователь " + user.getUsername() + " теперь администратор");
        } else {
            redirectAttributes.addFlashAttribute("error", "Пользователь не найден");
        }
        return "redirect:/admin/users";
    }

    @GetMapping("/{id}/make-user")
    public String makeUser(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Optional<User> userOptional = userService.findById(id);
        if (userOptional.isPresent()) {
            User user = userOptional.get();
            user.setRole("ROLE_USER");
            userService.updateUser(user);

            redirectAttributes.addFlashAttribute("success",
                    "Пользователь " + user.getUsername() + " теперь обычный пользователь");
        } else {
            redirectAttributes.addFlashAttribute("error", "Пользователь не найден");
        }
        return "redirect:/admin/users";
    }

    @GetMapping("/{id}/delete")
    public String deleteUser(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            userService.deleteUser(id);
            redirectAttributes.addFlashAttribute("success", "Пользователь успешно удален!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при удалении пользователя: " + e.getMessage());
        }
        return "redirect:/admin/users";
    }
}