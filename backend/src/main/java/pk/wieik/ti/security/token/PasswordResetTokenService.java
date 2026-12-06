package pk.wieik.ti.security.token;

import pk.wieik.ti.model.PasswordResetToken;
import pk.wieik.ti.repository.PasswordResetTokenRepository;
import pk.wieik.ti.repository.TransactionRunner;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

public final class PasswordResetTokenService {
    static final Duration LIFETIME = Duration.ofHours(1);

    private final PasswordResetTokenRepository tokens;
    private final TransactionRunner transactions;
    private final Clock clock;

    public PasswordResetTokenService(PasswordResetTokenRepository tokens, TransactionRunner transactions) {
        this(tokens, transactions, Clock.systemUTC());
    }

    public PasswordResetTokenService(PasswordResetTokenRepository tokens, TransactionRunner transactions, Clock clock) {
        this.tokens = tokens;
        this.transactions = transactions;
        this.clock = clock;
    }

    public IssuedToken issue(long userId) {
        return transactions.inTransaction(() -> {
            LocalDateTime now = now();
            tokens.deleteExpired(now);
            tokens.invalidateAllForUser(userId, now);
            String rawToken = OpaqueTokens.generate();
            tokens.insert(PasswordResetToken.of(userId, OpaqueTokens.hash(rawToken), now, LIFETIME));
            return new IssuedToken(rawToken, LIFETIME);
        });
    }

    public Optional<PasswordResetToken> findValid(String rawToken) {
        if (!OpaqueTokens.isWellFormed(rawToken)) {
            return Optional.empty();
        }
        LocalDateTime now = now();
        return tokens.findByTokenHash(OpaqueTokens.hash(rawToken))
                .filter(token -> !token.isUsed() && !token.isExpiredAt(now));
    }

    public boolean consume(long tokenId, long userId) {
        LocalDateTime now = now();
        if (!tokens.markUsed(tokenId, now)) {
            return false;
        }
        tokens.invalidateAllForUser(userId, now);
        return true;
    }

    private LocalDateTime now() {
        return LocalDateTime.ofInstant(clock.instant(), ZoneOffset.UTC).truncatedTo(ChronoUnit.SECONDS);
    }
}
