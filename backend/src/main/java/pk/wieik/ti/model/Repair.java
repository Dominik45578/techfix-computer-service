package pk.wieik.ti.model;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

/**
 * Zgłoszenie naprawy. Klient zgłasza je do usługi z katalogu ({@code serviceId}) w wybranym zakresie
 * ({@code scope}), technik przejmuje je z kolejki i prowadzi aż do zakończenia.
 */
public record Repair(long id, long userId, Long serviceId, Long technicianId, String deviceName, String scope,
                     String problemDescription, RepairStatus status,
                     LocalDateTime createdAt, LocalDateTime updatedAt, LocalDateTime completedAt) {

    public Repair {
        Checks.positiveId(userId, "userId");
        if (serviceId != null) {
            Checks.positiveId(serviceId, "serviceId");
        }
        if (technicianId != null) {
            Checks.positiveId(technicianId, "technicianId");
        }
        Checks.notBlank(deviceName, "deviceName");
        Checks.notBlank(problemDescription, "problemDescription");
        Checks.notNull(status, "status");
        Checks.notNull(createdAt, "createdAt");
        Checks.notNull(updatedAt, "updatedAt");
        if ((status == RepairStatus.COMPLETED) != (completedAt != null)) {
            throw new IllegalArgumentException("Data zakończenia jest ustawiona tylko dla zleceń zakończonych");
        }
        if (status.requiresTechnician() && technicianId == null) {
            throw new IllegalArgumentException("Zlecenie o statusie " + status + " musi mieć technika");
        }
    }

    public static Repair of(long userId, long serviceId, String scope, String deviceName, String problemDescription) {
        LocalDateTime now = now();
        return new Repair(0, userId, serviceId, null, deviceName, scope, problemDescription,
                RepairStatus.NEW, now, now, null);
    }

    public Repair withId(long newId) {
        return new Repair(newId, userId, serviceId, technicianId, deviceName, scope, problemDescription,
                status, createdAt, updatedAt, completedAt);
    }

    public Repair withStatus(RepairStatus newStatus) {
        LocalDateTime now = now();
        return new Repair(id, userId, serviceId, technicianId, deviceName, scope, problemDescription,
                newStatus, createdAt, now, newStatus == RepairStatus.COMPLETED ? now : null);
    }

    public Repair claimedBy(long newTechnicianId) {
        LocalDateTime now = now();
        return new Repair(id, userId, serviceId, newTechnicianId, deviceName, scope, problemDescription,
                RepairStatus.ACCEPTED, createdAt, now, null);
    }

    public Repair touched() {
        return new Repair(id, userId, serviceId, technicianId, deviceName, scope, problemDescription,
                status, createdAt, now(), completedAt);
    }

    public boolean belongsTo(long ownerId) {
        return userId == ownerId;
    }

    public boolean isAssignedTo(long technician) {
        return technicianId != null && technicianId == technician;
    }

    public boolean isWaitingForTechnician() {
        return status == RepairStatus.NEW && technicianId == null;
    }

    private static LocalDateTime now() {
        return LocalDateTime.now(ZoneOffset.UTC);
    }
}
