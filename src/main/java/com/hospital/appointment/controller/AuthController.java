package com.hospital.appointment.controller;

import com.hospital.appointment.dto.LoginRequest;
import com.hospital.appointment.dto.LoginResponse;
import com.hospital.appointment.dto.RegisterRequest;
import com.hospital.appointment.model.Patient;
import com.hospital.appointment.model.Staff;
import com.hospital.appointment.model.User;
import com.hospital.appointment.repository.PatientRepository;
import com.hospital.appointment.repository.StaffRepository;
import com.hospital.appointment.repository.UserRepository;
import com.hospital.appointment.security.JwtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    
    @Autowired
    private AuthenticationManager authenticationManager;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PatientRepository patientRepository;
    
    @Autowired
    private StaffRepository staffRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private JwtService jwtService;
    
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest loginRequest) {
        // Authenticate user
        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(
                loginRequest.getUsername(),
                loginRequest.getPassword()
            )
        );
        
        // If authentication successful, generate token
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        String token = jwtService.generateToken(userDetails);
        
        // Get user details
        User user = userRepository.findByUsername(loginRequest.getUsername()).get();
        
        return ResponseEntity.ok(new LoginResponse(
            token,
            user.getUsername(),
            user.getRole(),
            "Login successful!"
        ));
    }
    
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        // Check if username already exists
        if (userRepository.existsByUsername(request.getUsername())) {
            return ResponseEntity.badRequest().body("Username already taken!");
        }
        
        // Check if email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            return ResponseEntity.badRequest().body("Email already registered!");
        }
        
        // Create new user
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword())); // Encrypt password!
        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());
        user.setRole("ROLE_" + request.getRole()); // Add ROLE_ prefix
        user.setActive(true);
        
        User savedUser = userRepository.save(user);
        
        // Create corresponding Patient or Staff record
        if ("PATIENT".equals(request.getRole())) {
            Patient patient = new Patient();
            patient.setName(request.getFullName());
            patient.setEmail(request.getEmail());
            patient.setPhoneNumber(request.getPhoneNumber());
            patient.setUser(savedUser);
            patientRepository.save(patient);
        } else if ("STAFF".equals(request.getRole())) {
            Staff staff = new Staff();
            staff.setName(request.getFullName());
            staff.setEmail(request.getEmail());
            staff.setRole(request.getStaffRole());
            staff.setUser(savedUser);
            staffRepository.save(staff);
        }
        
        return ResponseEntity.ok("User registered successfully!");
    }
    
    @PostMapping("/logout")
    public ResponseEntity<?> logout() {
        // With JWT, logout is handled client-side by deleting the token
        return ResponseEntity.ok("Logged out successfully!");
    }
}