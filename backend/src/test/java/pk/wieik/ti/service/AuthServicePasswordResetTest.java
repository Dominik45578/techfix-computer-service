package pk.wieik.ti.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import pk.wieik.ti.TestDatabase;
import pk.wieik.ti.model.Event;
import pk.wieik.ti.model.EventType;
import pk.wieik.ti.model.PasswordResetToken;
import pk.wieik.ti.repository.jdbc.JdbcRepositories;
import pk.wieik.ti.security.token.IssuedToken;
import pk.wieik.ti.security.token.PasswordResetTokenService;
import pk.wieik.ti.security.token.RefreshTokenService;

import java.nio.file.Path;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AuthServicePasswordResetTest {
    private static final String ANNA = "anna.kowalska@example.com";
    private static final String PIOTR = "piotr.nowak@example.com";
    private static final String NEW_PASSWORD = "NoweBezpieczneHaslo123!";

    @TempDir
    Path directory;

    private JdbcRepositories repositories;
    private MutableClock clock;
    private PasswordResetTokenService resetTokens;
    private RefreshTokenService refreshTokens;
    private AuthService auth;
    private long annaId;

    @BeforeEach
    void setUp() {
        repositories = TestDatabase.create(directory);
        clock = new MutableClock(Instant.parse("2026-12-06T12:00:00Z"));
        resetTokens = new PasswordResetTokenService(
                repositories.passwordResetTokens(), repositories.transactions(), clock);
        refreshTokens = new RefreshTokenService(repositories.refreshTokens(), repositories.transactions());
        auth = new AuthService(repositories.users(), new EventEmitter(repositories.events()),
                resetTokens, refreshTokens, repositories.transactions());
        annaId = repositories.users().findByEmail(ANNA).orElseThrow().id();
    }

    @Test
    void requestPasswordResetEmitsEventForExistingUserAndIgnoresUnknownEmail() {
        auth.requestPasswordReset("  ANNA.Kowalska@example.com ");
        auth.requestPasswordReset("nieistnieje@example.com");

        List<Event> pending = repositories.events().findOldest(10);
        assertEquals(1, pending.size());
        assertEquals(EventType.PASSWORD_RESET_REQUESTED, pending.get(0).type());
        assertEquals(annaId, pending.get(0).userId());
    }

    @Test
    void requestPasswordResetRejectsInvalidEmailFormat() {
        assertThrows(IllegalArgumentException.class, () -> auth.requestPasswordReset("niepoprawny-email"));
        assertTrue(repositories.events().findOldest(10).isEmpty());
    }

    @Test
    void resetPasswordChangesPasswordRevokesRefreshTokensAndEmitsPasswordChanged() {
        IssuedToken session = refreshTokens.issue(annaId);
        IssuedToken resetToken = resetTokens.issue(annaId);

        auth.resetPassword(resetToken.value(), ANNA.toUpperCase(), NEW_PASSWORD);

        assertTrue(auth.authenticate(ANNA, NEW_PASSWORD).isPresent());
        assertTrue(refreshTokens.rotate(session.value()).isEmpty());
        List<Event> events = repositories.events().findOldest(10);
        assertEquals(1, events.size());
        assertEquals(EventType.PASSWORD_CHANGED, events.get(0).type());
        assertEquals(annaId, events.get(0).userId());
    }

    @Test
    void resetPasswordWorksWhenEmailIsOmitted() {
        IssuedToken resetToken = resetTokens.issue(annaId);

        auth.resetPassword(resetToken.value(), null, NEW_PASSWORD);

        assertTrue(auth.authenticate(ANNA, NEW_PASSWORD).isPresent());
    }

    @Test
    void resetPasswordRejectsMismatchedEmailWithoutConsumingToken() {
        IssuedToken resetToken = resetTokens.issue(annaId);

        assertThrows(InvalidPasswordResetTokenException.class,
                () -> auth.resetPassword(resetToken.value(), PIOTR, NEW_PASSWORD));

        assertTrue(resetTokens.findValid(resetToken.value()).isPresent());
    }

    @Test
    void resetPasswordRejectsWeakPasswordWithoutConsumingToken() {
        IssuedToken resetToken = resetTokens.issue(annaId);

        assertThrows(IllegalArgumentException.class,
                () -> auth.resetPassword(resetToken.value(), ANNA, "za-krotke"));

        assertTrue(resetTokens.findValid(resetToken.value()).isPresent());
        auth.resetPassword(resetToken.value(), ANNA, NEW_PASSWORD);
        assertTrue(auth.authenticate(ANNA, NEW_PASSWORD).isPresent());
    }

    @Test
    void resetTokenIsSingleUse() {
        IssuedToken resetToken = resetTokens.issue(annaId);
        auth.resetPassword(resetToken.value(), ANNA, NEW_PASSWORD);

        assertThrows(InvalidPasswordResetTokenException.class,
                () -> auth.resetPassword(resetToken.value(), ANNA, "JeszczeInneHaslo123!"));
    }

    @Test
    void expiredResetTokenIsRejected() {
        IssuedToken resetToken = resetTokens.issue(annaId);
        clock.advance(resetToken.lifetime());

        assertThrows(InvalidPasswordResetTokenException.class,
                () -> auth.resetPassword(resetToken.value(), ANNA, NEW_PASSWORD));
    }

    @Test
    void issuingNewTokenInvalidatesPreviousOneAndStoresOnlyHash() {
        IssuedToken first = resetTokens.issue(annaId);
        IssuedToken second = resetTokens.issue(annaId);

        assertThrows(InvalidPasswordResetTokenException.class,
                () -> auth.resetPassword(first.value(), ANNA, NEW_PASSWORD));

        List<PasswordResetToken> stored = repositories.passwordResetTokens().findAll();
        assertEquals(2, stored.size());
        for (PasswordResetToken token : stored) {
            assertNotEquals(first.value(), token.tokenHash());
            assertNotEquals(second.value(), token.tokenHash());
            assertEquals(64, token.tokenHash().length());
        }

        auth.resetPassword(second.value(), ANNA, NEW_PASSWORD);
        assertTrue(auth.authenticate(ANNA, NEW_PASSWORD).isPresent());
    }

    private static final class MutableClock extends Clock {
        private Instant current;

        MutableClock(Instant initial) {
            this.current = initial;
        }

        void advance(Duration duration) {
            current = current.plus(duration);
        }

        @Override
        public ZoneOffset getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(java.time.ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return current;
        }
    }
}
