package com.dashboard.controller.web;

import com.dashboard.model.User;
import com.dashboard.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import org.springframework.validation.BindingResult;

@Controller
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService service;

    @GetMapping
    public String list(Model model) {

        model.addAttribute(
                "users",
                service.findAll());

        return "users/list";
    }

    @GetMapping("/new")
    public String create(Model model) {

        model.addAttribute(
                "user",
                new User());

        return "users/form";
    }

    @GetMapping("/edit/{id}")
    public String edit(
            @PathVariable Long id,
            Model model) {

        model.addAttribute(
                "user",
                service.findById(id));

        return "users/form";
    }

    @PostMapping("/save")
    public String save(
            @Valid
            @ModelAttribute("user") User user,
            BindingResult result) {

        if (result.hasErrors()) {
            return "users/form";
        }

        service.save(user);

        return "redirect:/users";
    }

    @PostMapping("/delete/{id}")
    public String delete(
            @PathVariable Long id) {

        service.delete(id);

        return "redirect:/users";
    }
}
