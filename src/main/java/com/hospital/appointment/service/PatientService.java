package com.hospital.appointment.service;

import com.hospital.appointment.model.Patient;
import com.hospital.appointment.repository.PatientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/*
 * @Service - Marks this as a service class containing business logic
 * Services handle the "what to do" part, while repositories handle "how to do it"
 */
@Service
public class PatientService {
    
    @Autowired // Spring automatically injects the PatientRepository dependency
    private PatientRepository patientRepository;
    
    // Create or update a patient
    public Patient savePatient(Patient patient) {
        // Check if email already exists
        if (patientRepository.existsByEmail(patient.getEmail())) {
            throw new RuntimeException("Email already registered: " + patient.getEmail());
        }
        return patientRepository.save(patient);
    }
    
    // Get patient by ID
    public Optional<Patient> getPatientById(Long id) {
        return patientRepository.findById(id);
    }
    
    // Get all patients
    public List<Patient> getAllPatients() {
        return patientRepository.findAll();
    }
    
    // Search patients by name
    public List<Patient> searchPatientsByName(String name) {
        return patientRepository.searchByName(name);
    }
    
    // Get patient by email
    public Optional<Patient> getPatientByEmail(String email) {
        return patientRepository.findByEmail(email);
    }
    
    // Delete patient
    public boolean deletePatient(Long id) {
        if (patientRepository.existsById(id)) {
            patientRepository.deleteById(id);
            return true;
        }
        return false;
    }
}