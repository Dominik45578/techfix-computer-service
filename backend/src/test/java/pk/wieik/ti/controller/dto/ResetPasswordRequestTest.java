package pk.wieik.ti.controller.dto;

import org.junit.jupiter.api.Test;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

import static org.junit.jupiter.api.Assertions.*;

class ResetPasswordRequestTest {
    private final JsonMapper json = JsonMapper.builder().build();

    @Test
    void readsAllFields() {
        ResetPasswordRequest request = json.readValue("""
                {
                  "token": "abc123",
                  "email": "anna@example.com",
                  "password": "NoweHaslo123!",
                  "confirmPassword": "NoweHaslo123!"
                }
                """, ResetPasswordRequest.class);

        assertEquals("abc123", request.token());
        assertEquals("anna@example.com", request.email());
        assertEquals("NoweHaslo123!", request.password());
        assertEquals("NoweHaslo123!", request.confirmPassword());
    }

    @Test
    void emailAndConfirmPasswordAreOptional() {
        ResetPasswordRequest request = json.readValue("""
                {
                  "token": "abc123",
                  "password": "NoweHaslo123!"
                }
                """, ResetPasswordRequest.class);

        assertEquals("abc123", request.token());
        assertNull(request.email());
        assertEquals("NoweHaslo123!", request.password());
        assertNull(request.confirmPassword());
    }

    @Test
    void rejectsMismatchedConfirmPassword() {
        JacksonException ex = assertThrows(JacksonException.class, () -> json.readValue("""
                {
                  "token": "abc123",
                  "password": "NoweHaslo123!",
                  "confirmPassword": "InneHaslo123!"
                }
                """, ResetPasswordRequest.class));

        assertInstanceOf(IllegalArgumentException.class, ex.getCause());
    }

    @Test
    void forgotPasswordRequestRejectsBlankEmail() {
        JacksonException ex = assertThrows(JacksonException.class, () -> json.readValue("""
                { "email": "   " }
                """, ForgotPasswordRequest.class));

        assertInstanceOf(IllegalArgumentException.class, ex.getCause());
    }
}
