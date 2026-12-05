package pk.wieik.ti.repository.jdbc;

import pk.wieik.ti.model.CatalogItem;
import pk.wieik.ti.repository.CatalogRepository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static pk.wieik.ti.repository.jdbc.SqlTypes.getBoolean;
import static pk.wieik.ti.repository.jdbc.SqlTypes.toDb;

final class JdbcCatalogRepository implements CatalogRepository {
    private static final String SELECT = """
            SELECT s.id, s.service_name, k.kind_name, s.description, s.image_url, s.price_label,
                   s.duration_label, s.warranty, s.is_active
            FROM services s JOIN service_kind k ON k.id = s.service_kind_id
            """;
    private static final String KIND_ID = "(SELECT id FROM service_kind WHERE kind_name = ?)";

    private final Jdbc jdbc;

    JdbcCatalogRepository(Jdbc jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<CatalogItem> findActive() {
        return load("WHERE s.is_active = 1 ORDER BY s.id");
    }

    @Override
    public List<CatalogItem> findActiveByCategory(String category) {
        return load("WHERE s.is_active = 1 AND k.kind_name = ? COLLATE NOCASE ORDER BY s.id", category);
    }

    @Override
    public List<CatalogItem> findAll() {
        return load("ORDER BY s.id");
    }

    @Override
    public Optional<CatalogItem> findById(long id) {
        return load("WHERE s.id = ?", id).stream().findFirst();
    }

    @Override
    public List<CatalogItem> findAllByIds(Collection<Long> ids) {
        if (ids.isEmpty()) {
            return List.of();
        }
        return load("WHERE s.id IN (" + Jdbc.placeholders(ids.size()) + ")", ids.toArray());
    }

    @Override
    public List<String> findCategories() {
        return jdbc.query("""
                SELECT DISTINCT k.kind_name FROM service_kind k
                JOIN services s ON s.service_kind_id = k.id AND s.is_active = 1
                ORDER BY k.id
                """, rs -> rs.getString(1));
    }

    @Override
    public CatalogItem insert(CatalogItem item) {
        long id = jdbc.insert("""
                INSERT INTO services (service_name, service_kind_id, description, image_url, price_label,
                                      duration_label, warranty, is_active)
                VALUES (?, %s, ?, ?, ?, ?, ?, ?)
                """.formatted(KIND_ID),
                item.name(), item.category(), item.description(), item.image(), item.price(),
                item.duration(), item.warranty(), toDb(item.active()));
        saveScope(id, item.scope());
        return item.withId(id);
    }

    @Override
    public boolean update(CatalogItem item) {
        int changed = jdbc.update("""
                UPDATE services
                SET service_name = ?, service_kind_id = %s, description = ?, image_url = ?, price_label = ?,
                    duration_label = ?, warranty = ?, is_active = ?
                WHERE id = ?
                """.formatted(KIND_ID),
                item.name(), item.category(), item.description(), item.image(), item.price(),
                item.duration(), item.warranty(), toDb(item.active()), item.id());
        if (changed != 1) {
            return false;
        }
        jdbc.update("DELETE FROM service_scope_items WHERE service_id = ?", item.id());
        saveScope(item.id(), item.scope());
        return true;
    }

    private void saveScope(long serviceId, List<String> scope) {
        for (int i = 0; i < scope.size(); i++) {
            jdbc.update("INSERT INTO service_scope_items (service_id, position, label) VALUES (?, ?, ?)",
                    serviceId, i + 1, scope.get(i));
        }
    }

    private List<CatalogItem> load(String conditionAndOrder, Object... params) {
        Map<Long, List<String>> scopes = loadScopes();
        return jdbc.query(SELECT + conditionAndOrder,
                rs -> map(rs, scopes.getOrDefault(rs.getLong("id"), List.of())), params);
    }

    private Map<Long, List<String>> loadScopes() {
        Map<Long, List<String>> scopes = new LinkedHashMap<>();
        jdbc.query("SELECT service_id, label FROM service_scope_items ORDER BY service_id, position",
                rs -> scopes.computeIfAbsent(rs.getLong(1), id -> new ArrayList<>()).add(rs.getString(2)));
        return scopes;
    }

    private static CatalogItem map(ResultSet rs, List<String> scope) throws SQLException {
        return new CatalogItem(
                rs.getLong("id"),
                rs.getString("service_name"),
                rs.getString("kind_name"),
                rs.getString("description"),
                rs.getString("image_url"),
                rs.getString("price_label"),
                rs.getString("duration_label"),
                rs.getString("warranty"),
                scope,
                getBoolean(rs, "is_active"));
    }
}
