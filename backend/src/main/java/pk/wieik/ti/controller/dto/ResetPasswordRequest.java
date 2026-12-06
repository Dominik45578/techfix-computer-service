package pk.wieik.ti.controller.dto;

public record ResetPasswordRequest(String token, String email, String password, String confirmPassword) {
    public ResetPasswordRequest {
        RequestValidator.notBlank(token, "token");
        RequestValidator.notBlank(password, "password");
        if (confirmPassword != null) {
            RequestValidator.notBlank(confirmPassword, "confirmPassword");
            RequestValidator.equals(password, confirmPassword, "password", "confirmPassword");
        }
    }

    @Override
    public String toString() {
        return "ResetPasswordRequest[]";
    }
}
