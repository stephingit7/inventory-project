package util;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;

/**
 * JwtUtil
 *
 * Handles JWT token generation, parsing, and validation.
 *
 * Token lifetime : 24 hours
 * Algorithm      : HS256 (HMAC-SHA256)
 *
 * Extension point: move SECRET_KEY to application.properties
 * and inject via @Value for production use.
 */
@Component
public class JwtUtil {

    // ─── In production: move this to application.properties ──────
    private static final String SECRET =
            "inventory_optimization_secret_key_must_be_32_chars_min!!";

    private static final long EXPIRATION_MS = 24 * 60 * 60 * 1000L; // 24 hours

    private final Key key = Keys.hmacShaKeyFor(SECRET.getBytes());

    // ─── Generate token for a username ────────────────────────────
    public String generateToken(String username, String role) {
        return Jwts.builder()
                .setSubject(username)
                .claim("role", role)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_MS))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    // ─── Extract username from token ──────────────────────────────
    public String extractUsername(String token) {
        return parseClaims(token).getSubject();
    }

    // ─── Extract role from token ──────────────────────────────────
    public String extractRole(String token) {
        return (String) parseClaims(token).get("role");
    }

    // ─── Validate token ───────────────────────────────────────────
    public boolean isTokenValid(String token) {
        try {
            parseClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    // ─── Parse claims from token ──────────────────────────────────
    private Claims parseClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}