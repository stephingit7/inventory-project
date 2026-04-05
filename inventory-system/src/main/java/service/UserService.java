package service;

import model.AppUser;
import repository.UserRepository;
import exception.ResourceNotFoundException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * UserService
 *
 * Implements UserDetailsService so Spring Security can load users
 * from the database during authentication.
 *
 * Also provides:
 *   - registerUser()    : create a new user with encoded password
 *   - userExists()      : check if username is taken
 */
@Service
public class UserService implements UserDetailsService {

    private final UserRepository  userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository  userRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository  = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // ─── Spring Security: load user by username ───────────────────
    @Override
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {

        AppUser user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "User not found: " + username));

        return new User(
                user.getUsername(),
                user.getPassword(),
                List.of(new SimpleGrantedAuthority(user.getRole()))
        );
    }

    // ─── Register a new user ──────────────────────────────────────
    public AppUser registerUser(String username,
                                String rawPassword,
                                String role) {

        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException(
                    "Username already exists: " + username);
        }

        // Validate role
        if (!"ROLE_ADMIN".equals(role) && !"ROLE_USER".equals(role)) {
            throw new IllegalArgumentException(
                    "Invalid role. Must be ROLE_ADMIN or ROLE_USER.");
        }

        AppUser user = new AppUser(
                username,
                passwordEncoder.encode(rawPassword),
                role
        );

        return userRepository.save(user);
    }

    // ─── Find user by username ────────────────────────────────────
    public AppUser findByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User not found: " + username));
    }

    public boolean userExists(String username) {
        return userRepository.existsByUsername(username);
    }
}