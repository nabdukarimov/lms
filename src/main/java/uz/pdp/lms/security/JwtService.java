package uz.pdp.lms.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;
import uz.pdp.lms.user.Role;
import uz.pdp.lms.user.User;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;

/**
 * Access token (JWT, HS256) yaratish va tekshirish.
 * Token ichida: sub = foydalanuvchi id, login, role, exp. Parol yoki boshqa maxfiy narsa yo'q.
 */
@Service
public class JwtService {

    private final SecretKey key;
    private final JwtProperties props;

    public JwtService(JwtProperties props) {
        this.props = props;
        // Kalit .env'da base64 ko'rinishida. 256 bitdan qisqa bo'lsa, Keys.hmacShaKeyFor xato tashlaydi:
        // ilova zaif kalit bilan umuman ishga tushmaydi.
        this.key = Keys.hmacShaKeyFor(decode(props.secret()));
    }

    public String generateAccessToken(User user) {
        Instant now = Instant.now();
        return Jwts.builder()
                .subject(String.valueOf(user.getId()))
                .claim("login", user.getLogin())
                .claim("role", user.getRole().name())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(props.accessTtl())))
                .signWith(key)
                .compact();
    }

    /**
     * Imzo va muddatni tekshiradi. Muddati o'tgan bo'lsa ExpiredJwtException,
     * boshqa har qanday buzilishda JwtException tashlanadi.
     */
    public AuthUser parse(String token) throws JwtException {
        Claims claims = Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
        return new AuthUser(
                Long.valueOf(claims.getSubject()),
                claims.get("login", String.class),
                Role.valueOf(claims.get("role", String.class)));
    }

    public long accessTtlSeconds() {
        return props.accessTtl().toSeconds();
    }

    private static byte[] decode(String secret) {
        try {
            return Decoders.BASE64.decode(secret);
        } catch (RuntimeException e) {
            // base64 bo'lmasa — oddiy matn sifatida
            return secret.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        }
    }
}
