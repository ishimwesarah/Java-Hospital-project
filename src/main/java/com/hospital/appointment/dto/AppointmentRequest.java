package com.hospital.appointment.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class AppointmentRequest {
    private Long patientId;
    private Long staffId;
    private LocalDateTime appointmentDateTime;
    private String notes;
}