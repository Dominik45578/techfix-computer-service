package pk.wieik.ti.controller.dto;

import java.time.LocalDate;

public record UpdateProfileRequest(String firstName, String lastName, String email, String phone,
                                   LocalDate dateOfBirth) {
    public UpdateProfileRequest {
        RequestValidator.notBlank(firstName, "firstName");
        RequestValidator.notBlank(lastName, "lastName");
        RequestValidator.notBlank(email, "email");
    }
}
