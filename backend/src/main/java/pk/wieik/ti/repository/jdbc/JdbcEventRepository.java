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
    public List<Event> findPending(int limit) {
        return findWhere("processed_at IS NULL ORDER BY id LIMIT ?", limit);
    }

    @Override
    public boolean existsNewerPending(EventType type, long referenceId, long afterId) {
        return countWhere("type = ? AND reference_id = ? AND id > ? AND processed_at IS NULL",
                toDb(type), referenceId, afterId) > 0;
    }

    @Override
    public Event insert(Event event) {
        long id = jdbc.insert("""
                INSERT INTO events (type, user_id, reference_id, created_at, processed_at)
                VALUES (?, ?, ?, ?, ?)
                """,
                toDb(event.type()), event.userId(), event.referenceId(),
                toDb(event.createdAt()), toDb(event.processedAt()));
        return event.withId(id);
    }

    @Override
    public boolean update(Event event) {
        return jdbc.update("UPDATE events SET processed_at = ? WHERE id = ?",
                toDb(event.processedAt()), event.id()) == 1;
    }

    private static Event map(ResultSet rs) throws SQLException {
        return new Event(
                rs.getLong("id"),
                getEnum(rs, "type", EventType.class),
                rs.getLong("user_id"),
                getNullableLong(rs, "reference_id"),
                getDateTime(rs, "created_at"),
                getDateTime(rs, "processed_at"));
    }
}
