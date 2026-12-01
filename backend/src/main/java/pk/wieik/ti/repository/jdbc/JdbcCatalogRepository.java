package pk.wieik.ti.repository.jdbc;

import pk.wieik.ti.model.CatalogItem;
import pk.wieik.ti.repository.CatalogRepository;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static pk.wieik.ti.repository.jdbc.SqlTypes.getMoney;

final class JdbcCatalogRepository implements CatalogRepository {
    private static final String SELECT = """
            SELECT s.id, s.device_categorie_id, s.service_name, k.kind_name, s.description, s.image_url,
                   s.base_cost, s.estimated_duration_minutes, s.duration_label, s.warranty
            FROM services s JOIN service_kind k ON k.id = s.service_kind_id
            """;
    private static final String ACTIVE = "WHERE s.is_active = 1 ";

    private final Jdbc jdbc;

    JdbcCatalogRepository(Jdbc jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<CatalogItem> findAll() {
        return load(ACTIVE + "ORDER BY s.id");
    }

    @Override
    public List<CatalogItem> findByCategory(String category) {
        return load(ACTIVE + "AND k.kind_name = ? COLLATE NOCASE ORDER BY s.id", category);
    }

    @Override
    public Optional<CatalogItem> findById(long id) {
        return load(ACTIVE + "AND s.id = ?", id).stream().findFirst();
    }

    @Override
    public List<CatalogItem> findAllByIds(Collection<Long> ids) {
        if (ids.isEmpty()) {
            return List.of();
        }
        return load("WHERE s.id IN (" + Jdbc.placeholders(ids.size()) + ") ORDER BY s.id", ids.toArray());
    }

    @Override
    public List<String> findCategories() {
        return jdbc.query("""
                SELECT DISTINCT k.kind_name FROM service_kind k
                JOIN services s ON s.service_kind_id = k.id AND s.is_active = 1
                ORDER BY k.id
                """, rs -> rs.getString(1));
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
        BigDecimal cost = getMoney(rs, "base_cost");
        int minutes = rs.getInt("estimated_duration_minutes");
        String duration = rs.getString("duration_label");
        return new CatalogItem(
                rs.getLong("id"),
                rs.getLong("device_categorie_id"),
                rs.getString("service_name"),
                rs.getString("kind_name"),
                rs.getString("description"),
                rs.getString("image_url"),
                "od " + cost.stripTrailingZeros().toPlainString() + " zł",
                cost,
                duration != null ? duration : minutesToText(minutes),
                minutes,
                rs.getString("warranty"),
                scope);
    }

    private static String minutesToText(int minutes) {
        return minutes % 60 == 0 ? (minutes / 60) + " godz." : minutes + " min";
    }
}
