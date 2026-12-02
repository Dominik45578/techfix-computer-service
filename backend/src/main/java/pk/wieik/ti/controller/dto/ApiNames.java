package pk.wieik.ti.controller.dto;

import pk.wieik.ti.model.UserRole;

public final class ApiNames {
    private ApiNames() {}

    public static String role(UserRole role) {
        return switch (role) {
            case CLIENT -> "user";
            case ADMIN -> "admin";
        };
    }
}
