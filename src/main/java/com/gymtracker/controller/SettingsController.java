package com.gymtracker.controller;

import com.gymtracker.model.entity.User;
import com.gymtracker.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;

import java.security.Principal;

@Controller
@RequestMapping("/settings")
public class SettingsController {

    private final UserService userService;

    public SettingsController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public String settingsPage(Principal principal, Model model,
            @RequestHeader(value = "HX-Request", required = false) String hxRequest) {
        User user = userService.findByUsername(principal.getName());
        model.addAttribute("user", user);
        model.addAttribute("activeTab", "settings");

        if (hxRequest != null) {
            return "settings/partials/content :: content";
        }
        return "settings/index";
    }

    @PostMapping("/delete-data")
    public String deleteAllData(Principal principal) {
        User user = userService.findByUsername(principal.getName());
        userService.deleteAllUserData(user);
        return "redirect:/login?deleted";
    }
}
