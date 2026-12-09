package uz.pdp.lms.auth;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** app.admin.* — birinchi admin uchun .env'dagi qiymatlar. */
@ConfigurationProperties(prefix = "app.admin")
public record AdminProperties(String login, String password, String fullName) {
}
