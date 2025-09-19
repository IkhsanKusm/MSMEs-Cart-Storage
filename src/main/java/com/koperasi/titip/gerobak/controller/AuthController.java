package com.koperasi.titip.gerobak.controller;

import com.koperasi.titip.gerobak.entity.Admin;
import com.koperasi.titip.gerobak.repository.AdminRepository;
import com.koperasi.titip.gerobak.service.AdminService;
import com.koperasi.titip.gerobak.util.JwtUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final AdminService adminService;
    private final JwtUtil jwtUtil;

//    private AdminRepository adminRepository;
//    private PasswordEncoder passwordEncoder;

    public AuthController(AuthenticationManager authenticationManager, AdminService adminService, JwtUtil jwtUtil) {
        this.authenticationManager = authenticationManager;
        this.adminService = adminService;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword())
            );
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Invalid username or password");
        }

        final UserDetails userDetails = adminService.loadUserByUsername(loginRequest.getUsername());
        final String jwt = jwtUtil.generateToken(userDetails.getUsername());

        Map<String, String> response = new HashMap<>();
        response.put("token", jwt);
        response.put("message", "Login successful");
        response.put("username", loginRequest.getUsername());
        return ResponseEntity.ok(response);
    }

/*    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest registerRequest) {
        if (adminService.existsByUsername(registerRequest.getUsername())) {
            return ResponseEntity.badRequest().body("Username already exists");
        }

        Admin admin = adminService.createAdmin(
                registerRequest.getUsername(),
                registerRequest.getPassword(),
                registerRequest.getNama()
        );

        return ResponseEntity.ok("Admin created successfully: " + admin.getUsername());
    }

    @PostMapping("/change-password")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> changePassword(@RequestBody ChangePasswordRequest changePasswordRequest) {
        try {
            UserDetails userDetails = (UserDetails) SecurityContextHolder.getContext()
                    .getAuthentication().getPrincipal();

            Admin admin = adminRepository.findByUsername(userDetails.getUsername())
                    .orElseThrow(() -> new RuntimeException("Admin not found"));

            if (!adminService.validatePassword(changePasswordRequest.getOldPassword(), admin.getPasswordHash())) {
                return ResponseEntity.badRequest().body("Old password is incorrect");
            }

            admin.setPasswordHash(passwordEncoder.encode(changePasswordRequest.getNewPassword()));
            adminRepository.save(admin);

            return ResponseEntity.ok("Password changed successfully");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error changing password");
        }
    }

    public static class ChangePasswordRequest {
        private String oldPassword;
        private String newPassword;
        // getters and setters
        public String getOldPassword() { return oldPassword; }
        public void setOldPassword(String oldPassword) { this.oldPassword = oldPassword; }
        public String getNewPassword() { return newPassword; }
        public void setNewPassword(String newPassword) { this.newPassword = newPassword; }
    }
*/
    // DTO Classes
    public static class LoginRequest {
        private String username;
        private String password;

        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public String getPassword() {return password;}
        public void setPassword(String password) { this.password = password; }
    }

/*    public static class RegisterRequest {
        private String username;
        private String password;
        private String nama;
        // getters and setters
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public String getPassword() {
            return password;
        }
        public void setPassword(String password) { this.password = password; }
        public String getNama() {
            return nama;
        }
        public void setNama(String nama) {
            this.nama = nama;
        }
    } */
}