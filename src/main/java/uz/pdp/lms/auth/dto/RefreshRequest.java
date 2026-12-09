package uz.pdp.lms.auth.dto;

import jakarta.validation.constraints.NotBlank;

/** /refresh va /logout uchun. */
public record RefreshRequest(
        @NotBlank(message = "Refresh token kiritilmagan") String refreshToken
) {
    @Override
    public String toString() {
        return "RefreshRequest{refreshToken='***'}";
    }
}
