package com.hospital.appointment.dto;

import lombok.Data;

@Data
public class PatientRequest {
    private String name;
    private String email;
    private String phoneNumber;
}