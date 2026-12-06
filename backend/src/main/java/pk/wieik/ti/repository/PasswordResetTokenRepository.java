package pk.wieik.ti.repository;

import pk.wieik.ti.model.PasswordResetToken;

import java.time.LocalDateTime;
import java.util.Optional;

public interface PasswordResetTokenRepository extends CrudRepository<PasswordResetToken> {

    Optional<PasswordResetToken> findByTokenHash(String tokenHash);

    boolean markUsed(long id, LocalDateTime now);

    int invalidateAllForUser(long userId, LocalDateTime usedAt);

    int deleteExpired(LocalDateTime now);
}
