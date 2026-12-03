package com.acme.usage;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import static org.junit.jupiter.api.Assertions.*;
class ApiExceptionHandlerTest {
    @Test void formatsBadInputAsProblemDetail() {
        var result = new ApiExceptionHandler().badRequest(new IllegalArgumentException("bad range"));
        assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
        assertEquals(400, result.getBody().get("status")); assertEquals("bad range", result.getBody().get("detail"));
    }
    @Test void hidesUnexpectedErrorDetailsAndReturnsProblemDetail() {
        var result = new ApiExceptionHandler().internal(new RuntimeException("internal database detail"));
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, result.getStatusCode());
        assertEquals(500, result.getBody().get("status"));
        assertEquals("An unexpected error occurred.", result.getBody().get("detail"));
    }
}
