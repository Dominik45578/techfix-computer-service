package pk.wieik.ti.model;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

public record PasswordResetToken(long id, long userId, String tokenHash,
                                 LocalDateTime createdAt, LocalDateTime expiresAt, LocalDateTime usedAt) {

    public PasswordResetToken {
        Checks.positiveId(userId, "userId");
        Checks.notBlank(tokenHash, "tokenHash");
        Checks.notNull(createdAt, "createdAt");
        Checks.notNull(expiresAt, "expiresAt");
    }

    public static PasswordResetToken of(long userId, String tokenHash, LocalDateTime createdAt, Duration lifetime) {
        return new PasswordResetToken(0, userId, tokenHash, createdAt, createdAt.plus(lifetime), null);
    }

    public static PasswordResetToken of(long userId, String tokenHash, Duration lifetime) {
        return of(userId, tokenHash, LocalDateTime.now(ZoneOffset.UTC), lifetime);
    }

    public PasswordResetToken withId(long newId) {
        return new PasswordResetToken(newId, userId, tokenHash, createdAt, expiresAt, usedAt);
    }

    public boolean isUsed() {
        return usedAt != null;
    }

    public boolean isExpiredAt(LocalDateTime now) {
        return !now.isBefore(expiresAt);
    }

    @Override
    public String toString() {
        return "PasswordResetToken[id=" + id + ", userId=" + userId + "]";
    }
}
