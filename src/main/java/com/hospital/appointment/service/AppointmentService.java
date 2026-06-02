package com.hospital.appointment.service;

import com.hospital.appointment.model.Appointment;
import com.hospital.appointment.model.AppointmentStatus;  // This import should work now
import com.hospital.appointment.model.Patient;
import com.hospital.appointment.model.Staff;
import com.hospital.appointment.repository.AppointmentRepository;
import com.hospital.appointment.repository.PatientRepository;
import com.hospital.appointment.repository.StaffRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AppointmentService {
    
    @Autowired
    private AppointmentRepository appointmentRepository;
    
    @Autowired
    private PatientRepository patientRepository;
    
    @Autowired
    private StaffRepository staffRepository;
    
    public Appointment bookAppointment(Long patientId, Long staffId, LocalDateTime appointmentDateTime, String notes) {
        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new RuntimeException("Patient not found with id: " + patientId));
        
        Staff staff = staffRepository.findById(staffId)
                .orElseThrow(() -> new RuntimeException("Staff not found with id: " + staffId));
        
        List<Appointment> existingAppointments = appointmentRepository.findStaffAppointmentsOnDate(staffId, appointmentDateTime);
        boolean isTimeSlotAvailable = existingAppointments.stream()
                .noneMatch(a -> a.getAppointmentDateTime().equals(appointmentDateTime) && 
                               a.getStatus() != AppointmentStatus.CANCELLED);
        
        if (!isTimeSlotAvailable) {
            throw new RuntimeException("Time slot is already booked for this staff member");
        }
        
        Appointment appointment = new Appointment();
        appointment.setPatient(patient);
        appointment.setStaff(staff);
        appointment.setAppointmentDateTime(appointmentDateTime);
        appointment.setNotes(notes);
        appointment.setStatus(AppointmentStatus.SCHEDULED);
        
        return appointmentRepository.save(appointment);
    }
    
    public Appointment markAsServed(Long appointmentId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new RuntimeException("Appointment not found with id: " + appointmentId));
        
        if (appointment.getStatus() == AppointmentStatus.SERVED) {
            throw new RuntimeException("Appointment already marked as served");
        }
        
        if (appointment.getStatus() == AppointmentStatus.CANCELLED) {
            throw new RuntimeException("Cannot serve a cancelled appointment");
        }
        
        appointment.setStatus(AppointmentStatus.SERVED);
        appointment.setServedAt(LocalDateTime.now());
        
        return appointmentRepository.save(appointment);
    }
    
    public Appointment cancelAppointment(Long appointmentId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new RuntimeException("Appointment not found with id: " + appointmentId));
        
        if (appointment.getStatus() == AppointmentStatus.SERVED) {
            throw new RuntimeException("Cannot cancel an already served appointment");
        }
        
        appointment.setStatus(AppointmentStatus.CANCELLED);
        return appointmentRepository.save(appointment);
    }
    
    public List<Appointment> getPatientAppointments(Long patientId) {
        return appointmentRepository.findByPatientId(patientId);
    }
    
    public List<Appointment> getAppointmentsByStatus(AppointmentStatus status) {
        return appointmentRepository.findByStatus(status);
    }
    
    public List<Appointment> getAllAppointments() {
        return appointmentRepository.findAll();
    }
}