package controller;

import model.AppUser;
import service.UserService;
import util.JwtUtil;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * AuthController
 *
 * POST /api/auth/login     → returns JWT token (public)
 * POST /api/auth/register  → creates new user (public)
 * GET  /api/auth/me        → current user info (authenticated)
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UserService           userService;
    private final JwtUtil               jwtUtil;

    public AuthController(AuthenticationManager authenticationManager,
                          UserService           userService,
                          JwtUtil               jwtUtil) {
        this.authenticationManager = authenticationManager;
        this.userService           = userService;
        this.jwtUtil               = jwtUtil;
    }

    // ─── Login ────────────────────────────────────────────────────
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(
            @RequestBody Map<String, String> request) {

        String username = request.get("username");
        String password = request.get("password");

        try {
            Authentication auth = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(username, password));

            // Extract role from authenticated principal
            String role = auth.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .findFirst()
                    .orElse("ROLE_USER");

            String token = jwtUtil.generateToken(username, role);

            Map<String, Object> response = new LinkedHashMap<>();
            response.put("message",  "Login successful");
            response.put("username", username);
            response.put("role",     role);
            response.put("token",    token);

            return ResponseEntity.ok(response);

        } catch (BadCredentialsException e) {
            Map<String, Object> error = new LinkedHashMap<>();
            error.put("status",  401);
            error.put("error",   "Unauthorized");
            error.put("message", "Invalid username or password.");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
        }
    }

    // ─── Register ─────────────────────────────────────────────────
    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(
            @RequestBody Map<String, String> request) {

        String username = request.get("username");
        String password = request.get("password");
        String role     = request.getOrDefault("role", "ROLE_USER");

        try {
            AppUser created = userService.registerUser(username, password, role);

            Map<String, Object> response = new LinkedHashMap<>();
            response.put("message",  "User registered successfully.");
            response.put("userId",   created.getId());
            response.put("username", created.getUsername());
            response.put("role",     created.getRole());

            return ResponseEntity.status(HttpStatus.CREATED).body(response);

        } catch (IllegalArgumentException e) {
            Map<String, Object> error = new LinkedHashMap<>();
            error.put("status",  400);
            error.put("error",   "Bad Request");
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    // ─── Current user info ────────────────────────────────────────
    @GetMapping("/me")
    public ResponseEntity<Map<String, Object>> me(
            org.springframework.security.core.Authentication auth) {

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("username", auth.getName());
        response.put("role", auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .findFirst().orElse("Unknown"));

        return ResponseEntity.ok(response);
    }
}