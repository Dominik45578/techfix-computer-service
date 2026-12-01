package pk.wieik.ti.model;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

public record Repair(long id, long userId, long deviceCategoryId, String deviceName,
                     String problemDescription, RepairStatus status,
                     LocalDateTime createdAt, LocalDateTime updatedAt,
                     Long technicianId, Long serviceId, String scope, LocalDateTime completedAt) {

    public Repair {
        Checks.positiveId(userId, "userId");
        Checks.positiveId(deviceCategoryId, "deviceCategoryId");
        Checks.notBlank(deviceName, "deviceName");
        Checks.notBlank(problemDescription, "problemDescription");
        Checks.notNull(status, "status");
        Checks.notNull(createdAt, "createdAt");
        Checks.notNull(updatedAt, "updatedAt");
        if (technicianId != null) {
            Checks.positiveId(technicianId, "technicianId");
        }
        if (serviceId != null) {
            Checks.positiveId(serviceId, "serviceId");
        }
        if ((status == RepairStatus.COMPLETED) != (completedAt != null)) {
            throw new IllegalArgumentException("Data zakończenia jest ustawiona tylko dla zleceń zakończonych");
        }
    }

    public static Repair of(long userId, long deviceCategoryId, String deviceName, String problemDescription) {
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        return new Repair(0, userId, deviceCategoryId, deviceName, problemDescription,
                RepairStatus.NEW, now, now, null, null, null, null);
    }

    public Repair withId(long newId) {
        return new Repair(newId, userId, deviceCategoryId, deviceName, problemDescription,
                status, createdAt, updatedAt, technicianId, serviceId, scope, completedAt);
    }

    public Repair withStatus(RepairStatus newStatus) {
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        return new Repair(id, userId, deviceCategoryId, deviceName, problemDescription,
                newStatus, createdAt, now, technicianId, serviceId, scope,
                newStatus == RepairStatus.COMPLETED ? now : null);
    }

    public boolean belongsTo(long ownerId) {
        return userId == ownerId;
    }
}
