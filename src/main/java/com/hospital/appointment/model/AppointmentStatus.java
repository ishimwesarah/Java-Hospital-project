package com.hospital.appointment.model;

public enum AppointmentStatus {
    SCHEDULED,   // Patient booked but not served yet
    SERVED,      // Staff marked as served
    CANCELLED    // Patient/staff cancelled
}