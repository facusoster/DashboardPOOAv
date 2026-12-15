package com.dashboard.config;

import com.dashboard.model.Role;
import com.dashboard.model.User;
import com.dashboard.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    CommandLineRunner initializeUsers() {

        return args -> {

            if (userRepository.findByUsername("admin").isEmpty()) {

                User admin = User.builder()
                        .username("admin")
                        .password(
                                passwordEncoder.encode(
                                        "admin123"))
                        .role(Role.ADMIN)
                        .build();

                userRepository.save(admin);
            }

            if (userRepository.findByUsername("user").isEmpty()) {

                User user = User.builder()
                        .username("user")
                        .password(
                                passwordEncoder.encode(
                                        "user123"))
                        .role(Role.USER)
                        .build();

                userRepository.save(user);
            }
        };
    }
}
