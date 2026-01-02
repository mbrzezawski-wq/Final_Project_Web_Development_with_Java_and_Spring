package com.example.store.service;

import com.example.store.error.UnauthorizedException;
import com.example.store.model.Session;
import com.example.store.model.User;
import com.example.store.repo.SessionRepository;
import com.example.store.repo.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class AuthService {

    private final UserRepository userRepo;
    private final SessionRepository sessionRepo;
    private final BCryptPasswordEncoder encoder;

    private static final long SESSION_SECONDS = 30 * 60;

    public AuthService(UserRepository userRepo, SessionRepository sessionRepo, BCryptPasswordEncoder encoder) {
        this.userRepo = userRepo;
        this.sessionRepo = sessionRepo;
        this.encoder = encoder;
    }

    public Session login(String email, String password) {
        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> new UnauthorizedException("Bad credentials"));

        if (!encoder.matches(password, user.getPasswordHash())) {
            throw new UnauthorizedException("Bad credentials");
        }

        Instant now = Instant.now();
        Session session = new Session(user, now.plusSeconds(SESSION_SECONDS));
        return sessionRepo.save(session);
    }
}
