package com.gestion.authservice.service;

import com.gestion.authservice.dto.AuthResponse;
import com.gestion.authservice.dto.SigninRequest;
import com.gestion.authservice.dto.SignupRequest;
import com.gestion.authservice.entities.Role;
import com.gestion.authservice.entities.User;
import com.gestion.authservice.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ServiceAuth implements IServiceAuth {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public ServiceAuth(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    // Sign up : cree un compte USER avec un mot de passe hache, puis renvoie un JWT
    @Override
    public AuthResponse signup(SignupRequest demande) {
        if (userRepository.existsByEmail(demande.email())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cet email est deja utilise");
        }
        User user = new User();
        user.setEmail(demande.email());
        user.setPassword(passwordEncoder.encode(demande.password()));
        user.setRole(Role.USER);
        userRepository.save(user);
        return reponse(user);
    }

    // Sign in : verifie l'email et le mot de passe, puis renvoie un JWT
    @Override
    public AuthResponse signin(SigninRequest demande) {
        User user = userRepository.findByEmail(demande.email())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Email ou mot de passe incorrect"));
        if (!passwordEncoder.matches(demande.password(), user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Email ou mot de passe incorrect");
        }
        return reponse(user);
    }

    private AuthResponse reponse(User user) {
        return new AuthResponse(jwtService.generer(user), "Bearer", user.getEmail(), user.getRole().name());
    }
}