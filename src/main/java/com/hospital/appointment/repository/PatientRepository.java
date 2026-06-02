package com.hospital.appointment.repository;

import com.hospital.appointment.model.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/*
 * @Repository - Indicates this is a data access layer component
 * JpaRepository<Patient, Long> provides built-in methods:
 * - save(), findById(), findAll(), delete(), etc.
 * Long is the type of our ID field
 */
@Repository
public interface PatientRepository extends JpaRepository<Patient, Long> {
    
    // Spring Data JPA automatically implements this method based on naming
    // It will generate: SELECT * FROM patients WHERE email = ?
    Optional<Patient> findByEmail(String email);
    
    // Custom query using JPQL (Java Persistence Query Language)
    @Query("SELECT p FROM Patient p WHERE p.name LIKE %:name%")
    List<Patient> searchByName(@Param("name") String name);
    
    // Check if patient exists by email
    boolean existsByEmail(String email);
}