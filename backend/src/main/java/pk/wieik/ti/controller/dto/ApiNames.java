package pk.wieik.ti.controller.dto;

import pk.wieik.ti.model.UserRole;

/** Nazwy ról w JSON-ie. Wartości w bazie i w kodzie zostają bez zmian. */
public final class ApiNames {
    private ApiNames() {}

    public static String role(UserRole role) {
        return switch (role) {
            case CLIENT -> "user";
            case ADMIN -> "admin";
        };
    }
}
