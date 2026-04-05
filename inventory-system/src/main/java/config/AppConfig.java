package config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

@Configuration
public class AppConfig {

    // ─── RestTemplate Bean ────────────────────────────────────────
    // Used by MLService to call Python ML API
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}