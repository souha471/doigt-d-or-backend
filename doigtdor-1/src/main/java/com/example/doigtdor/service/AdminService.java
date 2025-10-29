package com.example.doigtdor.service;

import com.example.doigtdor.entity.User;
import com.example.doigtdor.repositorie.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
public class AdminService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    public User createAdmin(User admin) {
        if (userRepository.existsByEmail(admin.getEmail())) {
            throw new RuntimeException("Email already exists");
        }
        admin.setPassword(passwordEncoder.encode(admin.getPassword()));
        admin.setRole("ADMIN");
        return userRepository.save(admin);
    }
    
    public User login(String email, String password) {
        User admin = userRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("Admin not found"));
        
        if (!passwordEncoder.matches(password, admin.getPassword())) {
            throw new RuntimeException("Invalid password");
        }
        
        if (!"ADMIN".equals(admin.getRole())) {
            throw new RuntimeException("Access denied. Admin role required.");
        }
        
        return admin;
    }
    
    public boolean isAdmin(Long userId) {
        Optional<User> user = userRepository.findById(userId);
        return user.isPresent() && "ADMIN".equals(user.get().getRole());
    }
    
    // Méthode pour initialiser un admin par défaut
    public void initDefaultAdmin() {
        if (!userRepository.existsByEmail("admin@doigtdor.com")) {
            User admin = new User();
            admin.setEmail("admin@doigtdor.com");
            admin.setPassword("admin123");
            admin.setNom("Admin");
            admin.setPrenom("System");
            admin.setPhone("0123456789");
            createAdmin(admin);
            System.out.println("Default admin created: admin@doigtdor.com / admin123");
        }
    }
}