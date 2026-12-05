package pk.wieik.ti.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import pk.wieik.ti.TestDatabase;
import pk.wieik.ti.model.User;
import pk.wieik.ti.repository.jdbc.JdbcRepositories;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class ProfileServiceTest {
    private static final String ANNA = "anna.kowalska@example.com";
    private static final String PIOTR = "piotr.nowak@example.com";

    @TempDir
    Path directory;

    private JdbcRepositories repositories;
    private ProfileService profiles;
    private long annaId;

    @BeforeEach
    void setUp() {
        repositories = TestDatabase.create(directory);
        profiles = new ProfileService(repositories.users(), new EventEmitter(repositories.events()),
                repositories.transactions());
        annaId = repositories.users().findByEmail(ANNA).orElseThrow().id();
    }

    @Test
    void emailCanBeChangedAndIsNormalized() {
        User updated = profiles.update(annaId, "Anna", "Kowalska", "  Anna.Nowa@Example.com ", "000000001", null);

        assertEquals("anna.nowa@example.com", updated.email());
        assertEquals("anna.nowa@example.com", profiles.get(annaId).email());
    }

    @Test
    void emailTakenByAnotherAccountIsRejectedCaseInsensitively() {
        assertThrows(EmailAlreadyRegisteredException.class,
                () -> profiles.update(annaId, "Anna", "Kowalska", PIOTR.toUpperCase(), null, null));

        assertEquals(ANNA, profiles.get(annaId).email());
    }

    @Test
    void keepingOwnEmailIsNotAConflict() {
        User updated = profiles.update(annaId, "Anna", "Nowak", ANNA, null, null);

        assertEquals("Nowak", updated.lastName());
        assertEquals(ANNA, updated.email());
    }

    @Test
    void invalidEmailAndMissingNameAreRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> profiles.update(annaId, "Anna", "Kowalska", "bez-malpy", null, null));
        assertThrows(IllegalArgumentException.class,
                () -> profiles.update(annaId, " ", "Kowalska", ANNA, null, null));
    }
}
