package uz.pdp.lms.auth.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "Login kiritilmagan") String login,
        @NotBlank(message = "Parol kiritilmagan") String password
) {
    /** Record'ning standart toString'i parolni ham chiqaradi — logga tushmasligi uchun yashiramiz. */
    @Override
    public String toString() {
        return "LoginRequest{login='" + login + "', password='***'}";
    }
}
