package pk.wieik.ti.repository.jdbc;

import pk.wieik.ti.model.Event;
import pk.wieik.ti.model.EventType;
import pk.wieik.ti.repository.EventRepository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import static pk.wieik.ti.repository.jdbc.SqlTypes.*;

final class JdbcEventRepository extends JdbcRepository<Event> implements EventRepository {

    JdbcEventRepository(Jdbc jdbc) {
        super(jdbc, "events", JdbcEventRepository::map);
    }

    @Override
    public List<Event> findOldest(int limit) {
        return findWhere("1 = 1 ORDER BY id LIMIT ?", limit);
    }

    @Override
    public boolean existsNewer(EventType type, long referenceId, long afterId) {
        return countWhere("type = ? AND reference_id = ? AND id > ?", toDb(type), referenceId, afterId) > 0;
    }

    @Override
    public boolean existsNewerForUser(EventType type, long userId, long afterId) {
        return countWhere("type = ? AND user_id = ? AND id > ?", toDb(type), userId, afterId) > 0;
    }

    @Override
    public Event insert(Event event) {
        long id = jdbc.insert("""
                INSERT INTO events (type, user_id, reference_id, created_at)
                VALUES (?, ?, ?, ?)
                """,
                toDb(event.type()), event.userId(), event.referenceId(), toDb(event.createdAt()));
        return event.withId(id);
    }

    @Override
    public boolean update(Event event) {
        throw new UnsupportedOperationException("Zdarzeń się nie zmienia: po wysyłce są usuwane");
    }

    private static Event map(ResultSet rs) throws SQLException {
        return new Event(
                rs.getLong("id"),
                getEnum(rs, "type", EventType.class),
                rs.getLong("user_id"),
                getNullableLong(rs, "reference_id"),
                getDateTime(rs, "created_at"));
    }
}
