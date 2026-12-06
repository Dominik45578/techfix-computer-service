package pk.wieik.ti.controller.dto;

public record ForgotPasswordRequest(String email) {
    public ForgotPasswordRequest {
        RequestValidator.notBlank(email, "email");
    }
}
