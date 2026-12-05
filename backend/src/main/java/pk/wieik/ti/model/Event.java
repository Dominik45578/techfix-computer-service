package pk.wieik.ti.model;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

public record Event(long id, EventType type, long userId, Long referenceId,
                    LocalDateTime createdAt, LocalDateTime processedAt) {

    public Event {
        Checks.notNull(type, "type");
        Checks.positiveId(userId, "userId");
        if (referenceId != null) {
            Checks.positiveId(referenceId, "referenceId");
        }
        Checks.notNull(createdAt, "createdAt");
    }

    public static Event of(EventType type, long userId) {
        return of(type, userId, null);
    }

    public static Event of(EventType type, long userId, Long referenceId) {
        return new Event(0, type, userId, referenceId, LocalDateTime.now(ZoneOffset.UTC), null);
    }

    public Event withId(long newId) {
        return new Event(newId, type, userId, referenceId, createdAt, processedAt);
    }

    public Event processed(LocalDateTime at) {
        return new Event(id, type, userId, referenceId, createdAt, Checks.notNull(at, "processedAt"));
    }

    public boolean isPending() {
        return processedAt == null;
    }
}
