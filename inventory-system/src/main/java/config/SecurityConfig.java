package config;

import filter.JwtFilter;
import service.UserService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtFilter       jwtFilter;
    private final UserService     userService;
    private final PasswordEncoder passwordEncoder;

    public SecurityConfig(JwtFilter       jwtFilter,
                          @Lazy UserService     userService,
                          PasswordEncoder passwordEncoder) {
        this.jwtFilter       = jwtFilter;
        this.userService     = userService;
        this.passwordEncoder = passwordEncoder;
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userService);
        provider.setPasswordEncoder(passwordEncoder);
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session
                    .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth

                // ── Public ────────────────────────────────────────
                .requestMatchers(
                        "/api/auth/login",
                        "/api/auth/register").permitAll()

                // ── USER + ADMIN: read access ─────────────────────
                .requestMatchers(HttpMethod.GET,
                        "/api/products/**",
                        "/api/sales/**",
                        "/api/forecast/**",
                        "/api/decision/**",
                        "/api/reports/**").hasAnyAuthority("ROLE_USER", "ROLE_ADMIN")

                // ── ADMIN only: export and alerts ─────────────────
                .requestMatchers("/api/export/**").hasAuthority("ROLE_ADMIN")
                .requestMatchers("/api/alerts/**").hasAuthority("ROLE_ADMIN")

                // ── ADMIN only: write operations ──────────────────
                .requestMatchers(HttpMethod.POST,
                        "/api/products/**",
                        "/api/sales/**").hasAuthority("ROLE_ADMIN")
                .requestMatchers(HttpMethod.PUT,
                        "/api/products/**",
                        "/api/sales/**").hasAuthority("ROLE_ADMIN")
                .requestMatchers(HttpMethod.DELETE,
                        "/api/products/**",
                        "/api/sales/**").hasAuthority("ROLE_ADMIN")

                // ── ADMIN only: user management ───────────────────
                .requestMatchers("/api/auth/users/**").hasAuthority("ROLE_ADMIN")

                // ── Everything else: must be authenticated ────────
                .anyRequest().authenticated()
            )
            .authenticationProvider(authenticationProvider())
            .addFilterBefore(jwtFilter,
                    UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}