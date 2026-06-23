package com.nongkrongfinder.controller;

import com.nongkrongfinder.entity.User;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice(annotations = Controller.class)
public class GlobalControllerAdvice {

    @ModelAttribute
    public void addUserAttributes(Model model, HttpSession session) {
        User user = (User) session.getAttribute("user");
        model.addAttribute("currentUser", user);
        model.addAttribute("isLoggedIn", user != null);
        model.addAttribute("isAdmin", user != null && "ADMIN".equals(user.getRole()));
        model.addAttribute("isUser", user != null && "USER".equals(user.getRole()));
    }
}
