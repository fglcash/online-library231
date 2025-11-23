package com.library.onlinelibrary.controller;

import com.library.onlinelibrary.entity.Author;
import com.library.onlinelibrary.repository.AuthorRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/authors")
public class AuthorController {


    @GetMapping
                              Model model) {



        return "authors/list";
    }

    @GetMapping("/{id}")
    public String authorDetails(@PathVariable Long id, Model model) {
        Optional<Author> authorOptional = authorRepository.findById(id);

        if (authorOptional.isEmpty()) {
            model.addAttribute("error", "Автор не найден");
            return "error/404";
        }

        Author author = authorOptional.get();
        model.addAttribute("author", author);

        return "authors/details";
    }

    @GetMapping("/popular")
    public String popularAuthors(Model model) {
        List<Author> popularAuthors = authorRepository.findPopularAuthors();
        model.addAttribute("authors", popularAuthors);
        model.addAttribute("title", "Популярные авторы");
        }

    }
}