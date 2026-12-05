package pk.wieik.ti.model;

import java.util.Set;

/**
 * Cykl życia zgłoszenia:
 * <pre>
 *   NEW ──przejęcie──▶ ACCEPTED ──▶ IN_REPAIR ──▶ COMPLETED
 *    │                    │             │
 *    ├──▶ REJECTED        └──▶ CANCELLED ◀┘
 *    └──▶ CANCELLED
 * </pre>
 */
public enum RepairStatus {
    NEW,
    ACCEPTED,
    IN_REPAIR,
    COMPLETED,
    CANCELLED,
    REJECTED;

    public Set<RepairStatus> allowedTransitions() {
        return switch (this) {
            case NEW -> Set.of(ACCEPTED, REJECTED, CANCELLED);
            case ACCEPTED -> Set.of(IN_REPAIR, CANCELLED);
            case IN_REPAIR -> Set.of(COMPLETED, CANCELLED);
            case COMPLETED, CANCELLED, REJECTED -> Set.of();
        };
    }

    public boolean canTransitionTo(RepairStatus next) {
        return allowedTransitions().contains(next);
    }

    public boolean isFinal() {
        return allowedTransitions().isEmpty();
    }

    public boolean isInProgress() {
        return this == ACCEPTED || this == IN_REPAIR;
    }

    public boolean requiresTechnician() {
        return this == ACCEPTED || this == IN_REPAIR || this == COMPLETED;
    }
}
