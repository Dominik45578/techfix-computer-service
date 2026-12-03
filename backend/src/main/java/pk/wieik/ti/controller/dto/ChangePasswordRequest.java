package pk.wieik.ti.controller.dto;

public record ChangePasswordRequest(String currentPassword, String newPassword, String confirmPassword) {
    public ChangePasswordRequest {
        RequestValidator.notBlank(currentPassword, "currentPassword");
        RequestValidator.notBlank(newPassword, "newPassword");
        RequestValidator.notBlank(confirmPassword, "confirmPassword");
        RequestValidator.equals(newPassword, confirmPassword, "newPassword", "confirmPassword");
    }

    @Override
    public String toString() {
        return "ChangePasswordRequest[]";
    }
}
