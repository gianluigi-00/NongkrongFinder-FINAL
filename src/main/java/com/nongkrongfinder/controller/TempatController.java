package com.nongkrongfinder.controller;

import com.nongkrongfinder.entity.Favorit;
import com.nongkrongfinder.entity.Tempat;
import com.nongkrongfinder.entity.User;
import com.nongkrongfinder.repository.FavoritRepository;
import com.nongkrongfinder.repository.TempatRepository;
import com.nongkrongfinder.util.SecurityUtil;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Controller
public class TempatController {

    @Autowired
    private TempatRepository tempatRepository;

    @Autowired
    private FavoritRepository favoritRepository;

    @GetMapping("/tempat")
    public String daftarTempat(Model model, HttpSession session) {
        return daftarTempat(model, null, null, session);
    }

    @GetMapping(value = "/tempat", params = {"q"})
    public String daftarTempat(Model model,
                               @RequestParam(required = false) String q,
                               @RequestParam(required = false) String kategori,
                               HttpSession session) {

        List<Tempat> tempatList;

        boolean hasQ = q != null && !q.isBlank();
        boolean hasKategori = kategori != null && !kategori.isBlank();

        if (hasQ && hasKategori) {
            tempatList = tempatRepository.searchByNamaAndKategori(q, kategori);
        } else if (hasQ) {
            tempatList = tempatRepository.searchByNama(q);
        } else if (hasKategori) {
            tempatList = tempatRepository.findByKategori(kategori);
        } else {
            tempatList = tempatRepository.findAll();
        }

        Set<Long> favoritIds = new HashSet<>();

        User user = (User) session.getAttribute("user");

        if (user != null) {
            List<Favorit> favoritList = favoritRepository.findByUser(user);

            for (Favorit favorit : favoritList) {
                favoritIds.add(favorit.getTempat().getId_tempat());
            }
        }

        model.addAttribute("favoritIds", favoritIds);
        model.addAttribute("tempatList", tempatList);
        model.addAttribute("q", q);
        model.addAttribute("selectedKategori", kategori);
        model.addAttribute("kategoriList", tempatRepository.findDistinctKategori());

        return "tempat";
    }

    @GetMapping("/tempat/tambah")
    public String formTambahTempat(Model model, HttpSession session) {

        if (!SecurityUtil.isLoggedIn(session)) {
            return "redirect:/login";
        }

        model.addAttribute("tempat", new Tempat());

        return "tambah-tempat";
    }

    @PostMapping("/tempat/simpan")
    public String simpanTempat(@ModelAttribute Tempat tempat, HttpSession session) {

        if (!SecurityUtil.isLoggedIn(session)) {
            return "redirect:/login";
        }

        tempatRepository.save(tempat);

        return "redirect:/tempat";
    }

    @GetMapping("/tempat/detail/{id}")
    public String detailTempat(@PathVariable Long id, Model model) {

        Tempat tempat = tempatRepository.findById(id).orElse(null);

        model.addAttribute("tempat", tempat);

        return "detail-tempat";
    }

    @GetMapping("/tempat/hapus/{id}")
    public String hapusTempat(@PathVariable Long id, HttpSession session) {

        if (!SecurityUtil.isLoggedIn(session)) {
            return "redirect:/login";
        }

        tempatRepository.deleteById(id);

        return "redirect:/tempat";
    }

    @GetMapping("/tempat/edit/{id}")
    public String formEditTempat(@PathVariable Long id, Model model, HttpSession session) {

        if (!SecurityUtil.isLoggedIn(session)) {
            return "redirect:/login";
        }

        Tempat tempat = tempatRepository.findById(id).orElse(null);

        model.addAttribute("tempat", tempat);

        return "edit-tempat";
    }

    @PostMapping("/tempat/update")
    public String updateTempat(@ModelAttribute Tempat tempat, HttpSession session) {

        if (!SecurityUtil.isLoggedIn(session)) {
            return "redirect:/login";
        }

        tempatRepository.save(tempat);

        return "redirect:/tempat";
    }
}