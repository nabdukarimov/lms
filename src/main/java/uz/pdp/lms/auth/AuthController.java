package uz.pdp.lms.auth;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import uz.pdp.lms.auth.dto.LoginRequest;
import uz.pdp.lms.auth.dto.RefreshRequest;
import uz.pdp.lms.auth.dto.TokenResponse;
import uz.pdp.lms.auth.dto.UserInfo;
import uz.pdp.lms.security.AuthUser;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request.login(), request.password());
    }

    @PostMapping("/refresh")
    public TokenResponse refresh(@Valid @RequestBody RefreshRequest request) {
        return authService.refresh(request.refreshToken());
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@AuthenticationPrincipal AuthUser user,
                                       @Valid @RequestBody RefreshRequest request) {
        authService.logout(user.id(), request.refreshToken());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me")
    public UserInfo me(@AuthenticationPrincipal AuthUser user) {
        return authService.me(user.id());
    }
}
