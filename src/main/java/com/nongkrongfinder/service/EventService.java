package com.nongkrongfinder.service;

import com.nongkrongfinder.entity.Event;
import com.nongkrongfinder.entity.User;
import com.nongkrongfinder.repository.EventRepository;
import com.nongkrongfinder.util.SecurityUtil;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Locale;

@Service
public class EventService {

    @Autowired
    private EventRepository eventRepository;

    public java.util.List<Event> findAll() {
        return eventRepository.findAll();
    }

    public Event findByIdOrNull(Long id) {
        if (id == null) return null;
        return eventRepository.findById(id).orElse(null);
    }

    public Event create(Event incoming, HttpSession session) {
        User admin = requireAdmin(session);

        if (incoming == null) {
            throw new IllegalArgumentException("Event data is required");
        }

        validateEvent(incoming);

        Event event = new Event();
        applyUpdatableFields(event, incoming);
        event.setUser(admin);

        return eventRepository.save(event);
    }

    public Event update(Long id, Event incoming, HttpSession session) {
        requireAdmin(session);

        if (id == null) {
            throw new IllegalArgumentException("Event id is required");
        }
        Event existing = eventRepository.findById(id).orElse(null);
        if (existing == null) {
            throw new IllegalArgumentException("Event not found");
        }

        validateEvent(incoming);
        applyUpdatableFields(existing, incoming);

        return eventRepository.save(existing);
    }

    public void delete(Long id, HttpSession session) {
        requireAdmin(session);

        if (id == null) return;
        eventRepository.deleteById(id);
    }

    private User requireAdmin(HttpSession session) {
        User admin = SecurityUtil.currentUser(session);
        if (admin == null || !"ADMIN".equals(admin.getRole())) {
            throw new SecurityException("Access denied");
        }
        return admin;
    }

    private void applyUpdatableFields(Event target, Event source) {
        target.setNama_event(normalizeRequired(source.getNama_event(), "nama_event"));
        target.setDeskripsi(source.getDeskripsi() != null ? source.getDeskripsi().trim() : null);
        target.setLokasi(normalizeRequired(source.getLokasi(), "lokasi"));
        target.setTanggal_event(source.getTanggal_event());
        target.setMaks_peserta(source.getMaks_peserta());
        target.setStatus(normalizeStatus(source.getStatus()));
    }

    private void validateEvent(Event e) {
        normalizeRequired(e.getNama_event(), "nama_event");
        normalizeRequired(e.getLokasi(), "lokasi");

        if (e.getTanggal_event() == null) {
            throw new IllegalArgumentException("tanggal_event tidak boleh kosong");
        }

        Integer max = e.getMaks_peserta();
        if (max == null || max <= 0) {
            throw new IllegalArgumentException("maks_peserta harus > 0");
        }

        // will throw if invalid
        normalizeStatus(e.getStatus());
    }

    private String normalizeRequired(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " tidak boleh kosong");
        }
        return value.trim();
    }

    private String normalizeStatus(String status) {
        if (status == null || status.isBlank()) {
            throw new IllegalArgumentException("status tidak boleh kosong");
        }

        String s = status.trim();
        String upper = s.toUpperCase(Locale.ROOT);

        // Acceptable values
        if ("AKTIF".equals(upper) || "SELESAI".equals(upper) || "DIBATALKAN".equals(upper)) {
            return upper;
        }

        if ("DIBATALKAN".equalsIgnoreCase(s)) {
            return "DIBATALKAN";
        }

        // Allow user to input Aktif/Selesai/Dibatalkan in any casing
        if ("AKTIF".equalsIgnoreCase(s)) return "AKTIF";
        if ("SELESAI".equalsIgnoreCase(s)) return "SELESAI";
        if ("DIBATALKAN".equalsIgnoreCase(s) || "Dibatalkan".equalsIgnoreCase(s)) return "DIBATALKAN";

        throw new IllegalArgumentException("status tidak valid. Gunakan: Aktif/Selesai/Dibatalkan");
    }
}

