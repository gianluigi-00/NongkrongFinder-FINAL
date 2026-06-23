package com.nongkrongfinder.controller;

import com.nongkrongfinder.entity.Event;
import com.nongkrongfinder.entity.PesertaEvent;
import com.nongkrongfinder.entity.User;
import com.nongkrongfinder.repository.EventRepository;
import com.nongkrongfinder.repository.PesertaEventRepository;
import com.nongkrongfinder.service.EventService;
import com.nongkrongfinder.util.SecurityUtil;


import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class EventController {

    @Autowired
    private EventService eventService;

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private PesertaEventRepository pesertaEventRepository;

    // ========= USER/ADMIN: LIST & DETAIL =========
    @GetMapping("/events")
    public String daftarEvent(Model model) {
        model.addAttribute("eventList", eventService.findAll());
        return "event";
    }

    @GetMapping("/events/{id}")
    public String detailEvent(@PathVariable Long id, Model model) {
        Event event = eventService.findByIdOrNull(id);
        if (event == null) return "redirect:/events";
        model.addAttribute("event", event);
        return "detail-event";
    }

    // ========= ADMIN: CREATE =========
    @GetMapping("/events/tambah")
    public String tambahEventPage(HttpSession session) {
        if (!SecurityUtil.isLoggedIn(session) || !SecurityUtil.isAdmin(session)) {
            return "access-denied";
        }
        return "tambah-event";
    }

    @PostMapping("/events")
    public String createEvent(@ModelAttribute Event event, HttpSession session) {
        try {
            eventService.create(event, session);
            return "redirect:/events";
        } catch (SecurityException e) {
            return "access-denied";
        } catch (IllegalArgumentException e) {
            // simple fallback: redirect back
            return "redirect:/events/tambah";
        }
    }

    // ========= ADMIN: UPDATE & DELETE =========
    @GetMapping("/events/edit/{id}")
    public String editEventForm(@PathVariable Long id, Model model, HttpSession session) {
        if (!SecurityUtil.isLoggedIn(session) || !SecurityUtil.isAdmin(session)) {
            return "access-denied";
        }

        Event event = eventService.findByIdOrNull(id);
        if (event == null) return "redirect:/events";

        model.addAttribute("event", event);
        return "edit-event";
    }

    @PutMapping("/events/{id}")
    public String updateEvent(@PathVariable Long id, @ModelAttribute Event event, HttpSession session) {
        try {
            eventService.update(id, event, session);
            return "redirect:/events";
        } catch (SecurityException e) {
            return "access-denied";
        } catch (IllegalArgumentException e) {
            return "redirect:/events/edit/" + id;
        }
    }

    // ========= ADMIN (POST fallback): update/delete via form POST to avoid relying on _method override =========
    @PostMapping("/events/{id}/update")
    public String updateEventPost(@PathVariable Long id, @ModelAttribute Event event, HttpSession session) {
        return updateEvent(id, event, session);
    }

    @PostMapping("/events/{id}/delete")
    public String deleteEventPost(@PathVariable Long id, HttpSession session) {
        return deleteEvent(id, session);
    }

    @DeleteMapping("/events/{id}")
    public String deleteEvent(@PathVariable Long id, HttpSession session) {
        try {
            eventService.delete(id, session);
            return "redirect:/events";
        } catch (SecurityException e) {
            return "access-denied";
        }
    }


    // ========= USER/ADMIN: JOIN & PESERTA =========
    @GetMapping("/events/join/{id}")
    public String joinEvent(@PathVariable Long id, HttpSession session) {
        if (!SecurityUtil.isLoggedIn(session) || SecurityUtil.isAdmin(session)) {
            return "redirect:/events";
        }

        User user = SecurityUtil.currentUser(session);
        Event event = eventService.findByIdOrNull(id);
        if (event == null) return "redirect:/events";

        PesertaEvent peserta = new PesertaEvent();
        peserta.setUser(user);
        peserta.setEvent(event);
        pesertaEventRepository.save(peserta);

        return "redirect:/events";
    }

    @GetMapping("/events/peserta/{id}")
    public String pesertaEvent(@PathVariable Long id, Model model, HttpSession session) {
        if (!SecurityUtil.isLoggedIn(session)) {
            return "access-denied";
        }

        Event event = eventService.findByIdOrNull(id);
        if (event == null) return "redirect:/events";

        List<PesertaEvent> pesertaList = pesertaEventRepository.findByEvent(event);
        model.addAttribute("event", event);
        model.addAttribute("pesertaList", pesertaList);

        return "peserta-event";
    }

    // ========= Backward compatibility: redirect old routes =========
    @GetMapping("/event")
    public String oldEventRedirect() {
        return "redirect:/events";
    }

    @GetMapping("/event/tambah")
    public String oldTambahRedirect() {
        return "redirect:/events/tambah";
    }

    @PostMapping("/event/simpan")
    public String oldSimpanRedirect(@ModelAttribute Event event, HttpSession session) {
        return createEvent(event, session);
    }

    @GetMapping("/event/join/{id}")
    public String oldJoin(@PathVariable Long id, HttpSession session) {
        return joinEvent(id, session);
    }

    @GetMapping("/event/peserta/{id}")
    public String oldPeserta(@PathVariable Long id, Model model, HttpSession session) {
        return pesertaEvent(id, model, session);
    }
}

