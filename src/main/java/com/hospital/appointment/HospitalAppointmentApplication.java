package com.hospital.appointment;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication // Combines @Configuration, @EnableAutoConfiguration, @ComponentScan
public class HospitalAppointmentApplication {
    public static void main(String[] args) {
        SpringApplication.run(HospitalAppointmentApplication.class, args);
        System.out.println("Hospital Appointment System is running!");
        System.out.println("Access API at: http://localhost:8080");
    }
}