package pk.wieik.ti.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import pk.wieik.ti.TestDatabase;
import pk.wieik.ti.model.User;
import pk.wieik.ti.repository.jdbc.JdbcRepositories;

import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserRepositoryTest {
    @TempDir
    Path directory;

    private UserRepository users;

    @BeforeEach
    void setUp() {
        JdbcRepositories repositories = TestDatabase.create(directory);
        users = repositories.users();
    }

    @Test
    void findsOnlyRequestedUsers() {
        long anna = users.findByEmail("anna.kowalska@example.com").orElseThrow().id();
        long piotr = users.findByEmail("piotr.nowak@example.com").orElseThrow().id();

        List<User> found = users.findByIds(List.of(anna, piotr, 999_999L));

        assertEquals(Set.of(anna, piotr), found.stream().map(User::id).collect(Collectors.toSet()));
    }

    @Test
    void emptyIdListGivesEmptyResult() {
        assertTrue(users.findByIds(List.of()).isEmpty());
    }
}
