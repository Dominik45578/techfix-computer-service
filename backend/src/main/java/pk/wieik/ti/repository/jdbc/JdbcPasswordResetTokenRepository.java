package pk.wieik.ti.repository.jdbc;

import pk.wieik.ti.model.PasswordResetToken;
import pk.wieik.ti.repository.PasswordResetTokenRepository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Optional;

import static pk.wieik.ti.repository.jdbc.SqlTypes.*;

final class JdbcPasswordResetTokenRepository extends JdbcRepository<PasswordResetToken>
        implements PasswordResetTokenRepository {

    JdbcPasswordResetTokenRepository(Jdbc jdbc) {
        super(jdbc, "password_reset_tokens", JdbcPasswordResetTokenRepository::map);
    }

    @Override
    public Optional<PasswordResetToken> findByTokenHash(String tokenHash) {
        return findOneWhere("token_hash = ?", tokenHash);
    }

    @Override
    public boolean markUsed(long id, LocalDateTime now) {
        String timestamp = toDb(now);
        return jdbc.update(
                "UPDATE password_reset_tokens SET used_at = ? WHERE id = ? AND used_at IS NULL AND expires_at > ?",
                timestamp, id, timestamp) == 1;
    }

    @Override
    public int invalidateAllForUser(long userId, LocalDateTime usedAt) {
        return jdbc.update(
                "UPDATE password_reset_tokens SET used_at = ? WHERE user_id = ? AND used_at IS NULL",
                toDb(usedAt), userId);
    }

    @Override
    public int deleteExpired(LocalDateTime now) {
        return jdbc.update("DELETE FROM password_reset_tokens WHERE expires_at <= ?", toDb(now));
    }

    @Override
    public PasswordResetToken insert(PasswordResetToken token) {
        long id = jdbc.insert("""
                INSERT INTO password_reset_tokens (user_id, token_hash, created_at, expires_at, used_at)
                VALUES (?, ?, ?, ?, ?)
                """,
                token.userId(), token.tokenHash(),
                toDb(token.createdAt()), toDb(token.expiresAt()), toDb(token.usedAt()));
        return token.withId(id);
    }

    @Override
    public boolean update(PasswordResetToken token) {
        return jdbc.update("UPDATE password_reset_tokens SET used_at = ? WHERE id = ?",
                toDb(token.usedAt()), token.id()) == 1;
    }

    private static PasswordResetToken map(ResultSet rs) throws SQLException {
        return new PasswordResetToken(
                rs.getLong("id"),
                rs.getLong("user_id"),
                rs.getString("token_hash"),
                getDateTime(rs, "created_at"),
                getDateTime(rs, "expires_at"),
                getDateTime(rs, "used_at"));
    }
}
