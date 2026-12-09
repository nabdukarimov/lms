package uz.pdp.lms.auth.dto;

public record TokenResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        long expiresIn,
        UserInfo user
) {
    @Override
    public String toString() {
        return "TokenResponse{user=" + user + ", tokens='***'}";
    }
}
