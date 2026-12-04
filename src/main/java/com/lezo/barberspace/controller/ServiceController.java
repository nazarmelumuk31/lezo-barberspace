package com.lezo.barberspace.controller;

import com.lezo.barberspace.model.ServiceItem;
import com.lezo.barberspace.repo.AppointmentRepository;
import com.lezo.barberspace.repo.ServiceRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/services")
public class ServiceController {

    private final ServiceRepository repo;
    private final AppointmentRepository appointmentRepo;

    public ServiceController(ServiceRepository repo, AppointmentRepository appointmentRepo) {
        this.repo = repo;
        this.appointmentRepo = appointmentRepo;
    }

    @GetMapping
    public List<ServiceItem> getAll() {
        return repo.findAll();
    }

    @GetMapping("/{id}")
    public ServiceItem getById(@PathVariable Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Послугу не знайдено"));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ServiceItem create(@RequestBody ServiceItem item) {
        validate(item);
        return repo.save(item);
    }

    @PutMapping("/{id}")
    public ServiceItem update(@PathVariable Long id, @RequestBody ServiceItem item) {
        validate(item);
        if (repo.update(id, item) == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Послугу не знайдено");
        }
        item.setId(id);
        return item;
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        if (appointmentRepo.countByServiceId(id) > 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "На цю послугу вже є записи");
        }
        if (repo.delete(id) == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Послугу не знайдено");
        }
    }

    private void validate(ServiceItem item) {
        if (item.getName() == null || item.getName().isBlank()
                || item.getPrice() == null || item.getPrice().signum() <= 0
                || item.getDurationMin() == null || item.getDurationMin() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Некоректні дані послуги");
        }
        if (item.getCategory() == null || item.getCategory().isBlank()) {
            item.setCategory("HAIRCUT");
        }
    }
}
