package uz.pdp.lms;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;

/**
 * UserDetailsServiceAutoConfiguration o'chirilgan: u standart "user" foydalanuvchisini yaratib,
 * uning parolini logga yozadi. Bizda autentifikatsiya faqat JWT orqali, bu foydalanuvchi kerak emas.
 */
@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
public class LmsApplication {

    public static void main(String[] args) {
        SpringApplication.run(LmsApplication.class, args);
    }
}
