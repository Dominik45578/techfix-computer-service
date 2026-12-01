package pk.wieik.ti.repository.jdbc;

import pk.wieik.ti.model.Repair;
import pk.wieik.ti.model.RepairStatus;
import pk.wieik.ti.repository.RepairRepository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import static pk.wieik.ti.repository.jdbc.SqlTypes.*;

final class JdbcRepairRepository extends JdbcRepository<Repair> implements RepairRepository {

    JdbcRepairRepository(Jdbc jdbc) {
        super(jdbc, "repairs", JdbcRepairRepository::map);
    }

    @Override
    public List<Repair> findAllNewestFirst() {
        return jdbc.query("SELECT * FROM repairs ORDER BY created_at DESC, id DESC", mapper);
    }

    @Override
    public List<Repair> findByUserId(long userId) {
        return findWhere("user_id = ? ORDER BY created_at DESC, id DESC", userId);
    }

    @Override
    public List<Repair> findByStatus(RepairStatus status) {
        return findWhere("status = ? ORDER BY created_at, id", toDb(status));
    }

    @Override
    public Repair insert(Repair repair) {
        long id = jdbc.insert("""
                INSERT INTO repairs (user_id, device_category_id, service_id, technician_id, device_name, scope,
                                     problem_description, status, created_at, updated_at, completed_at)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """,
                repair.userId(), repair.deviceCategoryId(), repair.serviceId(), repair.technicianId(),
                repair.deviceName(), repair.scope(), repair.problemDescription(), toDb(repair.status()),
                toDb(repair.createdAt()), toDb(repair.updatedAt()), toDb(repair.completedAt()));
        return repair.withId(id);
    }

    @Override
    public boolean update(Repair repair) {
        return jdbc.update("""
                UPDATE repairs
                SET device_category_id = ?, service_id = ?, technician_id = ?, device_name = ?, scope = ?,
                    problem_description = ?, status = ?, updated_at = ?, completed_at = ?
                WHERE id = ?
                """,
                repair.deviceCategoryId(), repair.serviceId(), repair.technicianId(), repair.deviceName(),
                repair.scope(), repair.problemDescription(), toDb(repair.status()),
                toDb(repair.updatedAt()), toDb(repair.completedAt()), repair.id()) == 1;
    }

    private static Repair map(ResultSet rs) throws SQLException {
        return new Repair(
                rs.getLong("id"),
                rs.getLong("user_id"),
                rs.getLong("device_category_id"),
                rs.getString("device_name"),
                rs.getString("problem_description"),
                getEnum(rs, "status", RepairStatus.class),
                getDateTime(rs, "created_at"),
                getDateTime(rs, "updated_at"),
                getNullableLong(rs, "technician_id"),
                getNullableLong(rs, "service_id"),
                rs.getString("scope"),
                getDateTime(rs, "completed_at"));
    }
}
