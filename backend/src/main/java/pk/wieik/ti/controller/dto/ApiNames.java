package pk.wieik.ti.controller.dto;

import pk.wieik.ti.model.RepairCommentKind;
import pk.wieik.ti.model.RepairStatus;
import pk.wieik.ti.model.UserRole;

import java.util.Arrays;

/** Nazwy statusów, rodzajów notatek i ról w JSON-ie, tak jak na froncie. Wartości w bazie i w kodzie zostają bez zmian. */
public final class ApiNames {
    private ApiNames() {}

    public static String status(RepairStatus status) {
        return switch (status) {
            case NEW -> "pending";
            case ACCEPTED -> "accepted";
            case IN_REPAIR -> "in_progress";
            case COMPLETED -> "completed";
            case CANCELLED -> "cancelled";
            case REJECTED -> "rejected";
        };
    }

    public static RepairStatus parseStatus(String value) {
        String name = value == null ? "" : value.trim();
        return Arrays.stream(RepairStatus.values())
                .filter(status -> status(status).equals(name))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Nieznany status zgłoszenia. Dozwolone: "
                        + Arrays.stream(RepairStatus.values()).map(ApiNames::status).toList()));
    }

    public static String transitionError(RepairStatus from, RepairStatus to) {
        if (from.isFinal()) {
            return "Zgłoszenie ma status " + status(from) + " i nie można go już zmienić";
        }
        return "Nie można zmienić statusu z " + status(from) + " na " + status(to) + ". Dozwolone: "
                + from.allowedTransitions().stream().map(ApiNames::status).sorted().toList();
    }

    public static String noteType(RepairCommentKind kind) {
        return switch (kind) {
            case MESSAGE -> "note";
            case QUOTE -> "settlement";
        };
    }

    public static String role(UserRole role) {
        return switch (role) {
            case CLIENT -> "user";
            case ADMIN -> "admin";
        };
    }
}
