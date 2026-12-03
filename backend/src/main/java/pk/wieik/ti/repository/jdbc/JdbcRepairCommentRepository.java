package pk.wieik.ti.repository.jdbc;

import pk.wieik.ti.model.RepairComment;
import pk.wieik.ti.model.RepairCommentKind;
import pk.wieik.ti.repository.RepairCommentRepository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collection;
import java.util.List;

import static pk.wieik.ti.repository.jdbc.SqlTypes.*;

final class JdbcRepairCommentRepository extends JdbcRepository<RepairComment>
        implements RepairCommentRepository {

    JdbcRepairCommentRepository(Jdbc jdbc) {
        super(jdbc, "repair_comments", JdbcRepairCommentRepository::map);
    }

    @Override
    public List<RepairComment> findByRepairId(long repairId) {
        return findWhere("repair_id = ? ORDER BY created_at DESC, id DESC", repairId);
    }

    @Override
    public List<RepairComment> findByRepairIds(Collection<Long> repairIds) {
        if (repairIds.isEmpty()) {
            return List.of();
        }
        return findWhere("repair_id IN (" + Jdbc.placeholders(repairIds.size()) + ") ORDER BY created_at DESC, id DESC",
                repairIds.toArray());
    }

    @Override
    public RepairComment insert(RepairComment comment) {
        long id = jdbc.insert("""
                INSERT INTO repair_comments (repair_id, author_id, kind, content, created_at)
                VALUES (?, ?, ?, ?, ?)
                """,
                comment.repairId(), comment.authorId(), toDb(comment.kind()), comment.content(),
                toDb(comment.createdAt()));
        return comment.withId(id);
    }

    @Override
    public boolean update(RepairComment comment) {
        return jdbc.update("UPDATE repair_comments SET kind = ?, content = ? WHERE id = ?",
                toDb(comment.kind()), comment.content(), comment.id()) == 1;
    }

    private static RepairComment map(ResultSet rs) throws SQLException {
        return new RepairComment(
                rs.getLong("id"),
                rs.getLong("repair_id"),
                getNullableLong(rs, "author_id"),
                getEnum(rs, "kind", RepairCommentKind.class),
                rs.getString("content"),
                getDateTime(rs, "created_at"));
    }
}
