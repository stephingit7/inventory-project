package config;

import model.AppUser;
import repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * DataInitializer
 *
 * Seeds two default users on application startup
 * if they don't already exist in the database.
 *
 *   admin / admin123  → ROLE_ADMIN
 *   user  / user123   → ROLE_USER
 *
 * Safe to run repeatedly — checks existence before inserting.
 */
@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner seedUsers(UserRepository  userRepository,
                                       PasswordEncoder passwordEncoder) {
        return args -> {

            if (!userRepository.existsByUsername("admin")) {
                userRepository.save(new AppUser(
                        "admin",
                        passwordEncoder.encode("admin123"),
                        "ROLE_ADMIN"
                ));
                System.out.println("[DataInitializer] Admin user created.");
            }

            if (!userRepository.existsByUsername("user")) {
                userRepository.save(new AppUser(
                        "user",
                        passwordEncoder.encode("user123"),
                        "ROLE_USER"
                ));
                System.out.println("[DataInitializer] Regular user created.");
            }
        };
    }
}