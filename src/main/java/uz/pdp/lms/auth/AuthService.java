package uz.pdp.lms.auth;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.pdp.lms.auth.dto.TokenResponse;
import uz.pdp.lms.auth.dto.UserInfo;
import uz.pdp.lms.common.ApiException;
import uz.pdp.lms.security.JwtProperties;
import uz.pdp.lms.security.JwtService;
import uz.pdp.lms.user.User;
import uz.pdp.lms.user.UserRepository;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;

@Service
public class AuthService {

    /** Login va parol uchun bitta xabar: qaysi biri xato ekanini aytmaymiz (login borligini bilib olishning oldini oladi). */
    static final String BAD_CREDENTIALS = "Login yoki parol noto'g'ri";

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final JwtProperties jwtProperties;
    private final SecureRandom random = new SecureRandom();

    /** Login topilmasa ham BCrypt tekshiruvi bajariladi — javob vaqti bo'yicha login borligini bilib bo'lmaydi. */
    private final String dummyHash;

    public AuthService(UserRepository userRepository, RefreshTokenRepository refreshTokenRepository,
                       PasswordEncoder passwordEncoder, JwtService jwtService, JwtProperties jwtProperties) {
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.jwtProperties = jwtProperties;
        this.dummyHash = passwordEncoder.encode("dummy-password-for-timing");
    }

    @Transactional
    public TokenResponse login(String login, String password) {
        User user = userRepository.findByLogin(login.trim()).orElse(null);
        String hash = user != null ? user.getPasswordHash() : dummyHash;
        boolean matches = passwordEncoder.matches(password, hash);
        if (user == null || !matches) {
            throw ApiException.unauthorized(BAD_CREDENTIALS);
        }
        return issueTokens(user);
    }

    /**
     * Refresh token rotatsiyasi: eski token bekor qilinadi, yangi juftlik beriladi.
     * Shunday qilib bitta refresh token faqat bir marta ishlatiladi.
     */
    @Transactional
    public TokenResponse refresh(String rawRefreshToken) {
        RefreshToken stored = refreshTokenRepository.findByTokenHash(sha256(rawRefreshToken))
                .orElseThrow(() -> ApiException.unauthorized("Refresh token yaroqsiz"));
        if (!stored.isActive(LocalDateTime.now())) {
            throw ApiException.unauthorized("Refresh token muddati tugagan yoki bekor qilingan, qaytadan kiring");
        }
        stored.revoke();
        return issueTokens(stored.getUser());
    }

    /**
     * Chiqish: refresh token bekor qilinadi. Faqat o'ziga tegishli tokenni bekor qila oladi.
     * Access token qisqa muddatli bo'lgani uchun o'z-o'zidan tugaydi.
     */
    @Transactional
    public void logout(Long currentUserId, String rawRefreshToken) {
        refreshTokenRepository.findByTokenHash(sha256(rawRefreshToken))
                .filter(t -> t.getUser().getId().equals(currentUserId))
                .ifPresent(RefreshToken::revoke);
    }

    @Transactional(readOnly = true)
    public UserInfo me(Long userId) {
        return userRepository.findById(userId)
                .map(UserInfo::from)
                .orElseThrow(() -> ApiException.unauthorized("Foydalanuvchi topilmadi"));
    }

    private TokenResponse issueTokens(User user) {
        String rawRefresh = generateRefreshToken();
        LocalDateTime expiresAt = LocalDateTime.now().plus(jwtProperties.refreshTtl());
        refreshTokenRepository.save(new RefreshToken(user, sha256(rawRefresh), expiresAt));

        return new TokenResponse(
                jwtService.generateAccessToken(user),
                rawRefresh,
                "Bearer",
                jwtService.accessTtlSeconds(),
                UserInfo.from(user));
    }

    /** 256 bit tasodifiy qiymat — taxmin qilib bo'lmaydi. */
    private String generateRefreshToken() {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    static String sha256(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
