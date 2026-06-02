package com.hospital.appointment.repository;

import com.hospital.appointment.model.Appointment;
import com.hospital.appointment.model.AppointmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    
    List<Appointment> findByPatientId(Long patientId);
    
    List<Appointment> findByStatus(AppointmentStatus status);
    
    @Query("SELECT a FROM Appointment a WHERE a.staff.id = :staffId AND DATE(a.appointmentDateTime) = DATE(:date)")
    List<Appointment> findStaffAppointmentsOnDate(@Param("staffId") Long staffId, @Param("date") LocalDateTime date);
    
    @Modifying
    @Transactional
    @Query("UPDATE Appointment a SET a.status = :status, a.servedAt = :servedAt WHERE a.id = :appointmentId")
    int updateAppointmentStatus(@Param("appointmentId") Long appointmentId, 
                                @Param("status") AppointmentStatus status,
                                @Param("servedAt") LocalDateTime servedAt);
}