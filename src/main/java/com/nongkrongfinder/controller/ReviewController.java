package com.nongkrongfinder.controller;

import com.nongkrongfinder.entity.Review;
import com.nongkrongfinder.entity.Tempat;
import com.nongkrongfinder.entity.User;
import com.nongkrongfinder.repository.ReviewRepository;
import com.nongkrongfinder.repository.TempatRepository;
import com.nongkrongfinder.util.SecurityUtil;

import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class ReviewController {

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private TempatRepository tempatRepository;

    @GetMapping("/review/{id}")
    public String reviewPage(
            @PathVariable Long id,
            Model model
    ) {

        Tempat tempat = tempatRepository.findById(id).orElse(null);

        List<Review> reviewList = reviewRepository.findAll();

        model.addAttribute("tempat", tempat);
        model.addAttribute("reviewList", reviewList);

        return "review";
    }

    @PostMapping("/review/simpan/{id}")
    public String simpanReview(
            @PathVariable Long id,
            @RequestParam Integer rating,
            @RequestParam String komentar,
            HttpSession session
    ) {
        if (!SecurityUtil.isLoggedIn(session)) {
            return "redirect:/login";
        }

        User user = SecurityUtil.currentUser(session);

        Tempat tempat = tempatRepository.findById(id).orElse(null);

        Review review = new Review();

        review.setUser(user);
        review.setTempat(tempat);
        review.setRating(rating);
        review.setKomentar(komentar);

        reviewRepository.save(review);

        return "redirect:/review/" + id;
    }

    @GetMapping("/review/edit/{id}")
    public String editReviewForm(@PathVariable Long id, Model model, HttpSession session) {
        Review review = reviewRepository.findById(id).orElse(null);
        if (review == null) {
            return "redirect:/tempat";
        }

        User current = SecurityUtil.currentUser(session);
        if (current == null || !current.getId_user().equals(review.getUser().getId_user())) {
            return "redirect:/review/" + (review.getTempat() != null ? review.getTempat().getId_tempat() : "");
        }

        model.addAttribute("review", review);
        return "edit-review";
    }

    @PostMapping("/review/update/{id}")
    public String updateReview(@PathVariable Long id,
                               @RequestParam Integer rating,
                               @RequestParam String komentar,
                               HttpSession session) {
        Review existing = reviewRepository.findById(id).orElse(null);
        if (existing == null) {
            return "redirect:/tempat";
        }

        User current = SecurityUtil.currentUser(session);
        if (current == null || !current.getId_user().equals(existing.getUser().getId_user())) {
            return "redirect:/review/" + (existing.getTempat() != null ? existing.getTempat().getId_tempat() : "");
        }

        existing.setRating(rating);
        existing.setKomentar(komentar);
        reviewRepository.save(existing);

        return "redirect:/review/" + existing.getTempat().getId_tempat();
    }

    @GetMapping("/review/hapus/{id}")
    public String hapusReview(@PathVariable Long id, HttpSession session) {
        Review review = reviewRepository.findById(id).orElse(null);
        if (review == null) {
            return "redirect:/tempat";
        }

        User current = SecurityUtil.currentUser(session);
        if (current == null || !current.getId_user().equals(review.getUser().getId_user())) {
            return "redirect:/review/" + (review.getTempat() != null ? review.getTempat().getId_tempat() : "");
        }

        Long tempatId = review.getTempat() != null ? review.getTempat().getId_tempat() : null;
        reviewRepository.deleteById(id);

        return "redirect:/review/" + (tempatId != null ? tempatId : "");
    }

}