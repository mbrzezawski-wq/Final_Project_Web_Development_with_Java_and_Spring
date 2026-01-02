package com.example.store.service;

import com.example.store.error.ConflictException;
import com.example.store.model.User;
import com.example.store.repo.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    private final UserRepository userRepo;
    private final BCryptPasswordEncoder encoder;

    public UserService(UserRepository userRepo, BCryptPasswordEncoder encoder) {
        this.userRepo = userRepo;
        this.encoder = encoder;
    }

    public void register(String email, String password) {
        if (userRepo.existsByEmail(email)) throw new ConflictException("User already exists");
        String hash = encoder.encode(password);
        userRepo.save(new User(email, hash));
    }
}
