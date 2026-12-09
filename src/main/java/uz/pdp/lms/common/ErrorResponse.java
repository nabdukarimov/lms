package uz.pdp.lms.common;

import com.fasterxml.jackson.annotation.JsonInclude;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;

import java.time.Instant;
import java.util.Map;

/** Barcha xatolar uchun yagona JSON format (docs/API.md). */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorResponse(
        int status,
        String error,
        String message,
        String requestId,
        Instant timestamp,
        Map<String, String> fieldErrors
) {
    /** MDC'dagi request_id 5-bosqichda (logging filtri) to'ldiriladi. */
    public static ErrorResponse of(HttpStatus status, String message, Map<String, String> fieldErrors) {
        return new ErrorResponse(status.value(), status.getReasonPhrase(), message,
                MDC.get("requestId"), Instant.now(), fieldErrors);
    }

    public static ErrorResponse of(HttpStatus status, String message) {
        return of(status, message, null);
    }
}
