package com.lezo.barberspace.model;

import java.time.LocalDateTime;

public class Appointment {
    private Long id;
    private String clientName;
    private String phone;
    private String barberName;
    private LocalDateTime startTime;
    private Long serviceId;
    private String serviceName;

    public Appointment() {
    }

    public Appointment(Long id, String clientName, String phone, String barberName, LocalDateTime startTime,
                       Long serviceId, String serviceName) {
        this.id = id;
        this.clientName = clientName;
        this.phone = phone;
        this.barberName = barberName;
        this.startTime = startTime;
        this.serviceId = serviceId;
        this.serviceName = serviceName;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getClientName() { return clientName; }
    public void setClientName(String clientName) { this.clientName = clientName; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getBarberName() { return barberName; }
    public void setBarberName(String barberName) { this.barberName = barberName; }
    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }
    public Long getServiceId() { return serviceId; }
    public void setServiceId(Long serviceId) { this.serviceId = serviceId; }
    public String getServiceName() { return serviceName; }
    public void setServiceName(String serviceName) { this.serviceName = serviceName; }
}
