package com.gestion.authservice.service;

import com.gestion.authservice.entities.Role;
import com.gestion.authservice.entities.User;
import com.gestion.authservice.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

// Au demarrage, cree le compte ADMIN s'il n'existe pas (le signup ne cree que des USER)
@Component
public class AdminInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final String email;
    private final String motDePasse;

    public AdminInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder,
                            @Value("${app.admin.email}") String email,
                            @Value("${app.admin.password}") String motDePasse) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.email = email;
        this.motDePasse = motDePasse;
    }

    @Override
    public void run(String... args) {
        if (!userRepository.existsByEmail(email)) {
            User admin = new User();
            admin.setEmail(email);
            admin.setPassword(passwordEncoder.encode(motDePasse));
            admin.setRole(Role.ADMIN);
            userRepository.save(admin);
        }
    }
}