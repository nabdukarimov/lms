package uz.pdp.lms.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

/** application.yml'dagi app.jwt.* sozlamalari. Kalitning o'zi .env'dan keladi. */
@ConfigurationProperties(prefix = "app.jwt")
public record JwtProperties(String secret, Duration accessTtl, Duration refreshTtl) {
}
