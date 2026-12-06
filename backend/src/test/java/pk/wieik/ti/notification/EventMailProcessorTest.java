package pk.wieik.ti.notification;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import pk.wieik.ti.TestDatabase;
import pk.wieik.ti.repository.jdbc.JdbcRepositories;
import pk.wieik.ti.security.token.PasswordResetTokenService;
import pk.wieik.ti.security.token.RefreshTokenService;
import pk.wieik.ti.service.AuthService;
import pk.wieik.ti.service.EventEmitter;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class EventMailProcessorTest {
    private static final String ANNA = "anna.kowalska@example.com";

    @TempDir
    Path directory;

    private JdbcRepositories repositories;
    private AuthService auth;
    private List<Email> sent;
    private EventMailProcessor processor;

    @BeforeEach
    void setUp() {
        repositories = TestDatabase.create(directory);
        PasswordResetTokenService resetTokens = new PasswordResetTokenService(
                repositories.passwordResetTokens(), repositories.transactions());
        RefreshTokenService refreshTokens = new RefreshTokenService(
                repositories.refreshTokens(), repositories.transactions());
        auth = new AuthService(repositories.users(), new EventEmitter(repositories.events()),
                resetTokens, refreshTokens, repositories.transactions());
        sent = new ArrayList<>();
        processor = new EventMailProcessor(
                repositories.events(), repositories.users(), repositories.repairs(), resetTokens, sent::add);
    }

    @Test
    void passwordResetEventSendsResetLink() {
        auth.requestPasswordReset(ANNA);

        processor.run();

        assertEquals(1, sent.size());
        assertTrue(repositories.events().findOldest(10).isEmpty());

        Email email = sent.get(0);
        assertEquals(ANNA, email.to());
        String actionPath = email.action().path();
        assertTrue(actionPath.startsWith("/reset-password?"));

        Map<String, String> params = parseQueryParams(actionPath);
        assertEquals(ANNA, params.get("email"));
        assertNotNull(params.get("token"));
        assertFalse(params.get("token").isBlank());

        EmailLayout layout = new EmailLayout("http://localhost:8090");
        assertTrue(layout.html(email).contains("http://localhost:8090/reset-password?token="));
        assertTrue(layout.text(email).contains("http://localhost:8090/reset-password?token="));

        auth.resetPassword(params.get("token"), params.get("email"), "NoweHasloZLinku123!");
        assertTrue(auth.authenticate(ANNA, "NoweHasloZLinku123!").isPresent());
    }

    @Test
    void multipleQueuedPasswordResetEventsSendOnlyOneEmail() {
        auth.requestPasswordReset(ANNA);
        auth.requestPasswordReset(ANNA);

        processor.run();

        assertEquals(1, sent.size());
        assertTrue(repositories.events().findOldest(10).isEmpty());
    }

    private static Map<String, String> parseQueryParams(String path) {
        String query = URI.create("http://localhost" + path).getRawQuery();
        Map<String, String> params = new HashMap<>();
        for (String pair : query.split("&")) {
            String[] parts = pair.split("=", 2);
            params.put(
                    URLDecoder.decode(parts[0], StandardCharsets.UTF_8),
                    URLDecoder.decode(parts[1], StandardCharsets.UTF_8));
        }
        return params;
    }
}
