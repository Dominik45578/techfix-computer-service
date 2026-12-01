package pk.wieik.ti;

import org.flywaydb.core.Flyway;
import org.sqlite.SQLiteDataSource;
import pk.wieik.ti.repository.jdbc.JdbcRepositories;

import java.nio.file.Path;

/** Świeża baza SQLite z pełnym schematem i danymi testowymi, tak jak przy DANE_TESTOWE=true. */
public final class TestDatabase {
    private TestDatabase() {}

    public static JdbcRepositories create(Path directory) {
        SQLiteDataSource dataSource = new SQLiteDataSource();
        dataSource.setUrl("jdbc:sqlite:" + directory.resolve("test.db"));
        dataSource.setEnforceForeignKeys(true);
        Flyway.configure()
                .dataSource(dataSource)
                .locations("classpath:db/migration", "classpath:db/dane-testowe")
                .load()
                .migrate();
        return new JdbcRepositories(dataSource);
    }
}
