package pk.wieik.ti.repository.jdbc;

import pk.wieik.ti.model.RepairCostItem;
import pk.wieik.ti.repository.RepairCostItemRepository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collection;
import java.util.List;

import static pk.wieik.ti.repository.jdbc.SqlTypes.getMoney;
import static pk.wieik.ti.repository.jdbc.SqlTypes.toDb;

final class JdbcRepairCostItemRepository implements RepairCostItemRepository {
    private final Jdbc jdbc;

    JdbcRepairCostItemRepository(Jdbc jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<RepairCostItem> findByRepairIds(Collection<Long> repairIds) {
        if (repairIds.isEmpty()) {
            return List.of();
        }
        return jdbc.query("SELECT * FROM repair_cost_items WHERE repair_id IN ("
                        + Jdbc.placeholders(repairIds.size()) + ") ORDER BY repair_id, id",
                JdbcRepairCostItemRepository::map, repairIds.toArray());
    }

    @Override
    public boolean existsForRepair(long repairId) {
        return jdbc.queryLong("SELECT COUNT(*) FROM repair_cost_items WHERE repair_id = ?", repairId) > 0;
    }

    @Override
    public List<RepairCostItem> insertAll(List<RepairCostItem> items) {
        return items.stream().map(item -> item.withId(jdbc.insert("""
                INSERT INTO repair_cost_items (repair_id, name, quantity, unit_price) VALUES (?, ?, ?, ?)
                """, item.repairId(), item.name(), item.quantity(), toDb(item.unitPrice())))).toList();
    }

    private static RepairCostItem map(ResultSet rs) throws SQLException {
        return new RepairCostItem(
                rs.getLong("id"),
                rs.getLong("repair_id"),
                rs.getString("name"),
                rs.getInt("quantity"),
                getMoney(rs, "unit_price"));
    }
}
