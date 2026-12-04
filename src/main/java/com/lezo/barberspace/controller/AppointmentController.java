package com.lezo.barberspace.controller;

import com.lezo.barberspace.model.Appointment;
import com.lezo.barberspace.repo.AppointmentRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    private final AppointmentRepository repo;

    public AppointmentController(AppointmentRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public List<Appointment> getAll() {
        return repo.findAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Appointment create(@RequestBody Appointment appointment) {
        if (appointment.getClientName() == null || appointment.getClientName().isBlank()
                || appointment.getPhone() == null || appointment.getPhone().isBlank()
                || appointment.getServiceId() == null || appointment.getStartTime() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Заповніть усі поля запису");
        }
        if (appointment.getStartTime().isBefore(LocalDateTime.now().plusHours(1))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Записатися можна не пізніше ніж за 1 годину до початку");
        }
        try {
            return repo.save(appointment);
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Послуги з таким id не існує");
        }
    }
}
