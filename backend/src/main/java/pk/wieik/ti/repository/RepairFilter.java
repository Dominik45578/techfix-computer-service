package pk.wieik.ti.repository;

import pk.wieik.ti.model.RepairStatus;

import java.time.LocalDate;
import java.util.EnumSet;
import java.util.Set;

/**
 * Kryteria wyszukiwania zleceń. Puste kryterium ({@code null}, {@code false}) jest pomijane.
 * {@code statuses} równe {@code null} to dowolny status, pusty zbiór nie pasuje do niczego.
 */
public record RepairFilter(Set<RepairStatus> statuses, Long technicianId, boolean unassigned,
                           Long serviceId, LocalDate createdFrom, LocalDate createdTo) {

    public RepairFilter {
        statuses = statuses == null ? null : Set.copyOf(statuses);
        if (createdFrom != null && createdTo != null && createdFrom.isAfter(createdTo)) {
            throw new IllegalArgumentException("Data początkowa nie może być późniejsza niż końcowa");
        }
        if (unassigned && technicianId != null) {
            throw new IllegalArgumentException("Zlecenie nie może być jednocześnie bez technika i przypisane");
        }
    }

    public static RepairFilter any() {
        return new RepairFilter(null, null, false, null, null, null);
    }

    public static RepairFilter waitingForTechnician() {
        return new RepairFilter(Set.of(RepairStatus.NEW), null, true, null, null, null);
    }

    public static RepairFilter inProgressBy(long technicianId) {
        return new RepairFilter(Set.of(RepairStatus.ACCEPTED, RepairStatus.IN_REPAIR), technicianId, false,
                null, null, null);
    }

    public static RepairFilter completedBy(long technicianId) {
        return new RepairFilter(Set.of(RepairStatus.COMPLETED), technicianId, false, null, null, null);
    }

    /** Zawęża do jednego statusu. Status spoza bieżących daje filtr, który niczego nie zwróci. */
    public RepairFilter withStatus(RepairStatus status) {
        Set<RepairStatus> narrowed = EnumSet.noneOf(RepairStatus.class);
        if (statuses == null || statuses.contains(status)) {
            narrowed.add(status);
        }
        return new RepairFilter(narrowed, technicianId, unassigned, serviceId, createdFrom, createdTo);
    }

    public RepairFilter withService(long newServiceId) {
        return new RepairFilter(statuses, technicianId, unassigned, newServiceId, createdFrom, createdTo);
    }

    public RepairFilter createdBetween(LocalDate from, LocalDate to) {
        return new RepairFilter(statuses, technicianId, unassigned, serviceId, from, to);
    }

    public boolean matchesNothing() {
        return statuses != null && statuses.isEmpty();
    }
}
