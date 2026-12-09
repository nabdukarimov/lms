package uz.pdp.lms.auth;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import uz.pdp.lms.user.Role;
import uz.pdp.lms.user.User;
import uz.pdp.lms.user.UserRepository;

/**
 * Ilova ishga tushganda birinchi adminni yaratadi (agar shu login bazada bo'lmasa).
 * Admin paroli kodda yoki migratsiyada emas — faqat .env'da; bazaga hash holida yoziladi.
 */
@Component
@EnableConfigurationProperties(AdminProperties.class)
public class AdminInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminInitializer.class);

    private final AdminProperties props;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminInitializer(AdminProperties props, UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.props = props;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (isBlank(props.login()) || isBlank(props.password())) {
            log.warn("ADMIN_LOGIN yoki ADMIN_PASSWORD berilmagan — admin yaratilmadi");
            return;
        }
        if (userRepository.existsByLogin(props.login())) {
            return;
        }
        String fullName = isBlank(props.fullName()) ? "Administrator" : props.fullName();
        userRepository.save(new User(props.login(), passwordEncoder.encode(props.password()), fullName, Role.ADMIN));
        // Parol logga yozilmaydi — faqat login.
        log.info("Birinchi admin yaratildi: login={}", props.login());
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
