package pk.wieik.ti.model;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

public record Repair(long id, long userId, long deviceCategoryId, String deviceName,
                     String problemDescription, RepairStatus status,
                     LocalDateTime createdAt, LocalDateTime updatedAt) {

    public Repair {
        Checks.positiveId(userId, "userId");
        Checks.positiveId(deviceCategoryId, "deviceCategoryId");
        Checks.notBlank(deviceName, "deviceName");
        Checks.notBlank(problemDescription, "problemDescription");
        Checks.notNull(status, "status");
        Checks.notNull(createdAt, "createdAt");
        Checks.notNull(updatedAt, "updatedAt");
    }

    public static Repair of(long userId, long deviceCategoryId, String deviceName, String problemDescription) {
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        return new Repair(0, userId, deviceCategoryId, deviceName, problemDescription,
                RepairStatus.NEW, now, now);
    }

    public Repair withId(long newId) {
        return new Repair(newId, userId, deviceCategoryId, deviceName, problemDescription,
                status, createdAt, updatedAt);
    }

    public Repair withStatus(RepairStatus newStatus) {
        return new Repair(id, userId, deviceCategoryId, deviceName, problemDescription,
                newStatus, createdAt, LocalDateTime.now(ZoneOffset.UTC));
    }

    public boolean belongsTo(long ownerId) {
        return userId == ownerId;
    }
}
