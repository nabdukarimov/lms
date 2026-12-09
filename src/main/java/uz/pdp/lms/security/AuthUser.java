package uz.pdp.lms.security;

import uz.pdp.lms.user.Role;

/**
 * Joriy so'rovdagi foydalanuvchi (access token ichidan olinadi).
 * Controller'larda @AuthenticationPrincipal AuthUser orqali olinadi — egalik tekshiruvi shu id'ga tayanadi.
 */
public record AuthUser(Long id, String login, Role role) {
}
