package pk.wieik.ti.repository.jdbc;

import pk.wieik.ti.model.Repair;
import pk.wieik.ti.model.RepairStatus;
import pk.wieik.ti.repository.RepairFilter;
import pk.wieik.ti.repository.RepairRepository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static pk.wieik.ti.repository.jdbc.SqlTypes.*;

final class JdbcRepairRepository extends JdbcRepository<Repair> implements RepairRepository {
    private static final String NEWEST_FIRST = " ORDER BY created_at DESC, id DESC";
    private static final String UPDATE = """
            UPDATE repairs
            SET service_id = ?, technician_id = ?, device_name = ?, scope = ?,
                problem_description = ?, status = ?, updated_at = ?, completed_at = ?
            WHERE id = ?""";

    JdbcRepairRepository(Jdbc jdbc) {
        super(jdbc, "repairs", JdbcRepairRepository::map);
    }

    @Override
    public List<Repair> search(RepairFilter filter) {
        if (filter.matchesNothing()) {
            return List.of();
        }
        List<String> conditions = new ArrayList<>();
        List<Object> params = new ArrayList<>();
        if (filter.statuses() != null) {
            conditions.add("status IN (" + Jdbc.placeholders(filter.statuses().size()) + ")");
            filter.statuses().forEach(status -> params.add(toDb(status)));
        }
        if (filter.technicianId() != null) {
            conditions.add("technician_id = ?");
            params.add(filter.technicianId());
        }
        if (filter.unassigned()) {
            conditions.add("technician_id IS NULL");
        }
        if (filter.serviceId() != null) {
            conditions.add("service_id = ?");
            params.add(filter.serviceId());
        }
        if (filter.createdFrom() != null) {
            conditions.add("date(created_at) >= ?");
            params.add(toDb(filter.createdFrom()));
        }
        if (filter.createdTo() != null) {
            conditions.add("date(created_at) <= ?");
            params.add(toDb(filter.createdTo()));
        }
        String where = conditions.isEmpty() ? "1 = 1" : String.join(" AND ", conditions);
        return findWhere(where + NEWEST_FIRST, params.toArray());
    }

    @Override
    public List<Repair> findByUserId(long userId) {
        return findWhere("user_id = ?" + NEWEST_FIRST, userId);
    }

    @Override
    public boolean updateFrom(Repair previous, Repair updated) {
        if (previous.id() != updated.id()) {
            throw new IllegalArgumentException("Porównywane wersje dotyczą różnych zleceń");
        }
        return jdbc.update(UPDATE + " AND status = ? AND technician_id IS ?",
                updateParams(updated, toDb(previous.status()), previous.technicianId())) == 1;
    }

    @Override
    public Repair insert(Repair repair) {
        long id = jdbc.insert("""
                INSERT INTO repairs (user_id, service_id, technician_id, device_name, scope,
                                     problem_description, status, created_at, updated_at, completed_at)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """,
                repair.userId(), repair.serviceId(), repair.technicianId(), repair.deviceName(), repair.scope(),
                repair.problemDescription(), toDb(repair.status()),
                toDb(repair.createdAt()), toDb(repair.updatedAt()), toDb(repair.completedAt()));
        return repair.withId(id);
    }

    @Override
    public boolean update(Repair repair) {
        return jdbc.update(UPDATE, updateParams(repair)) == 1;
    }

    private static Object[] updateParams(Repair repair, Object... extra) {
        List<Object> params = new ArrayList<>(Arrays.asList(
                repair.serviceId(), repair.technicianId(), repair.deviceName(), repair.scope(),
                repair.problemDescription(), toDb(repair.status()),
                toDb(repair.updatedAt()), toDb(repair.completedAt()), repair.id()));
        params.addAll(Arrays.asList(extra));
        return params.toArray();
    }

    private static Repair map(ResultSet rs) throws SQLException {
        return new Repair(
                rs.getLong("id"),
                rs.getLong("user_id"),
                getNullableLong(rs, "service_id"),
                getNullableLong(rs, "technician_id"),
                rs.getString("device_name"),
                rs.getString("scope"),
                rs.getString("problem_description"),
                getEnum(rs, "status", RepairStatus.class),
                getDateTime(rs, "created_at"),
                getDateTime(rs, "updated_at"),
                getDateTime(rs, "completed_at"));
    }
}
