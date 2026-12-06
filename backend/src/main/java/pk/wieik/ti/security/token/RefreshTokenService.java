package pk.wieik.ti.security.token;

import pk.wieik.ti.model.RefreshToken;
import pk.wieik.ti.repository.RefreshTokenRepository;
import pk.wieik.ti.repository.TransactionRunner;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;

/**
 * Nieprzezroczyste refresh tokeny z rotacją: każde odświeżenie unieważnia stary token i wydaje nowy
 * w tej samej rodzinie. Ponowne użycie unieważnionego tokena oznacza kradzież, więc cała rodzina wygasa.
 */
public final class RefreshTokenService {
    private static final Duration LIFETIME = Duration.ofDays(7);

    private final RefreshTokenRepository tokens;
    private final TransactionRunner transactions;

    public RefreshTokenService(RefreshTokenRepository tokens, TransactionRunner transactions) {
        this.tokens = tokens;
        this.transactions = transactions;
    }

    public IssuedToken issue(long userId) {
        return transactions.inTransaction(() -> {
            tokens.deleteExpired(now());
            return store(userId, UUID.randomUUID().toString());
        });
    }

    public Optional<RefreshTokenRotation> rotate(String rawToken) {
        if (!OpaqueTokens.isWellFormed(rawToken)) {
            return Optional.empty();
        }
        return transactions.inTransaction(() -> {
            Optional<RefreshToken> found = tokens.findByTokenHash(OpaqueTokens.hash(rawToken));
            if (found.isEmpty()) {
                return Optional.empty();
            }
            RefreshToken token = found.get();
            LocalDateTime now = now();
            if (token.isExpiredAt(now)) {
                return Optional.empty();
            }
            if (token.isRevoked() || !tokens.revoke(token.id(), now)) {
                tokens.revokeFamily(token.familyId(), now);
                return Optional.empty();
            }
            return Optional.of(new RefreshTokenRotation(token.userId(), store(token.userId(), token.familyId())));
        });
    }

    public void revoke(String rawToken) {
        if (!OpaqueTokens.isWellFormed(rawToken)) {
            return;
        }
        tokens.findByTokenHash(OpaqueTokens.hash(rawToken))
                .ifPresent(token -> tokens.revokeFamily(token.familyId(), now()));
    }

    public void revokeAll(long userId) {
        tokens.revokeAllForUser(userId, now());
    }

    private IssuedToken store(long userId, String familyId) {
        String rawToken = OpaqueTokens.generate();
        tokens.insert(RefreshToken.of(userId, OpaqueTokens.hash(rawToken), familyId, LIFETIME));
        return new IssuedToken(rawToken, LIFETIME);
    }

    private static LocalDateTime now() {
        return LocalDateTime.now(ZoneOffset.UTC);
    }
}
