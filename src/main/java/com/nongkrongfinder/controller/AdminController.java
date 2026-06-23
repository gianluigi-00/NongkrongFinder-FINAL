package com.nongkrongfinder.controller;

import com.nongkrongfinder.entity.User;
import com.nongkrongfinder.repository.UserRepository;
import com.nongkrongfinder.util.SecurityUtil;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/users")
public class AdminController {

    @Autowired
    private UserRepository userRepository;

    @GetMapping
    public String listUsers(Model model, HttpSession session) {
        if (!SecurityUtil.isAdmin(session)) {
            return "redirect:/dashboard";
        }

        model.addAttribute("userList", userRepository.findAll());
        return "admin-users";
    }

    @GetMapping("/tambah")
    public String createUserForm(Model model, HttpSession session) {
        if (!SecurityUtil.isAdmin(session)) {
            return "redirect:/dashboard";
        }

        model.addAttribute("user", new User());
        return "admin-user-form";
    }

    @PostMapping("/simpan")
    public String saveUser(@ModelAttribute User user, HttpSession session) {
        if (!SecurityUtil.isAdmin(session)) {
            return "redirect:/dashboard";
        }

        if (user.getPassword() == null || user.getPassword().isBlank()) {
            user.setPassword("password");
        }
        userRepository.save(user);
        return "redirect:/admin/users";
    }

    @GetMapping("/edit/{id}")
    public String editUserForm(@PathVariable Long id, Model model, HttpSession session) {
        if (!SecurityUtil.isAdmin(session)) {
            return "redirect:/dashboard";
        }

        User user = userRepository.findById(id).orElse(null);
        if (user == null) {
            return "redirect:/admin/users";
        }

        model.addAttribute("user", user);
        return "admin-user-form";
    }

    @PostMapping("/update")
    public String updateUser(@ModelAttribute User user, HttpSession session) {
        if (!SecurityUtil.isAdmin(session)) {
            return "redirect:/dashboard";
        }

        User existing = userRepository.findById(user.getId_user()).orElse(null);
        if (existing == null) {
            return "redirect:/admin/users";
        }

        existing.setNama(user.getNama());
        existing.setEmail(user.getEmail());
        if (user.getPassword() != null && !user.getPassword().isBlank()) {
            existing.setPassword(user.getPassword());
        }
        existing.setRole(user.getRole());
        existing.setFoto_profil(user.getFoto_profil());
        userRepository.save(existing);

        return "redirect:/admin/users";
    }

    @GetMapping("/hapus/{id}")
    public String deleteUser(@PathVariable Long id, HttpSession session) {
        if (!SecurityUtil.isAdmin(session)) {
            return "redirect:/dashboard";
        }

        User currentUser = SecurityUtil.currentUser(session);
        if (currentUser != null && currentUser.getId_user().equals(id)) {
            return "redirect:/admin/users";
        }

        userRepository.deleteById(id);
        return "redirect:/admin/users";
    }
}
