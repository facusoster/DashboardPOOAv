package com.dashboard.service;

import com.dashboard.model.User;
import com.dashboard.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;

    public List<User> findAll() {
        return repository.findAll();
    }

    public User findById(Long id) {
        return repository.findById(id)
                .orElseThrow(()
                        -> new RuntimeException(
                                "Usuario no encontrado"));
    }

    public User save(User user) {

        if (user.getPassword() != null
                && !user.getPassword().startsWith("$2a$")
                && !user.getPassword().startsWith("$2b$")
                && !user.getPassword().startsWith("$2y$")) {

            user.setPassword(
                    passwordEncoder.encode(
                            user.getPassword()));
        }

        return repository.save(user);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }
}
