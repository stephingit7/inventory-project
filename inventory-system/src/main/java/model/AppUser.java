package model;

import jakarta.persistence.*;

/**
 * AppUser entity.
 * Named AppUser (not User) to avoid conflict with SQL reserved keyword.
 *
 * Roles stored as plain strings: "ROLE_ADMIN" or "ROLE_USER".
 * Spring Security expects the "ROLE_" prefix automatically.
 */
@Entity
@Table(name = "app_user")
public class AppUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private String role;          // "ROLE_ADMIN" or "ROLE_USER"

    public AppUser() {}

    public AppUser(String username, String password, String role) {
        this.username = username;
        this.password = password;
        this.role     = role;
    }

    public Long   getId()       { return id; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getRole()     { return role; }

    public void setId(Long id)           { this.id = id; }
    public void setUsername(String u)    { this.username = u; }
    public void setPassword(String p)    { this.password = p; }
    public void setRole(String role)     { this.role = role; }
}