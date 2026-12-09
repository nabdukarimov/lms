package uz.pdp.lms.security;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * Har so'rovda "Authorization: Bearer ..." sarlavhasini o'qiydi.
 * Token to'g'ri bo'lsa — foydalanuvchini SecurityContext'ga qo'yadi.
 * Noto'g'ri bo'lsa — hech narsa qo'ymaydi; himoyalangan manzilda RestAuthenticationEntryPoint 401 qaytaradi.
 *
 * Ataylab @Component emas: aks holda Spring Boot uni oddiy servlet filtri sifatida ham ro'yxatga oladi
 * va u Security zanjiridan tashqarida ishlab qoladi. Filtr faqat SecurityConfig ichida yaratiladi.
 */
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    /** Entry point muddati o'tgan tokenni alohida xabar bilan ko'rsatishi uchun. */
    public static final String TOKEN_ERROR_ATTR = "lms.tokenError";

    private static final String PREFIX = "Bearer ";

    private final JwtService jwtService;

    public JwtAuthenticationFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (header != null && header.startsWith(PREFIX)) {
            String token = header.substring(PREFIX.length());
            try {
                AuthUser user = jwtService.parse(token);
                var authority = new SimpleGrantedAuthority("ROLE_" + user.role().name());
                var auth = new UsernamePasswordAuthenticationToken(user, null, List.of(authority));
                SecurityContextHolder.getContext().setAuthentication(auth);
            } catch (ExpiredJwtException e) {
                request.setAttribute(TOKEN_ERROR_ATTR, "expired");
            } catch (JwtException | IllegalArgumentException e) {
                // Tokenning o'zi hech qachon logga yozilmaydi.
                request.setAttribute(TOKEN_ERROR_ATTR, "invalid");
            }
        }
        chain.doFilter(request, response);
    }
}
