package pk.wieik.ti.model;

import java.math.BigDecimal;
import java.util.List;

public record CatalogItem(long id, long deviceCategoryId, String name, String category, String description,
                          String image, String price, BigDecimal basePrice, String duration,
                          int durationMinutes, String warranty, List<String> scope) {

    public CatalogItem {
        Checks.positiveId(id, "id");
        Checks.positiveId(deviceCategoryId, "deviceCategoryId");
        Checks.notBlank(name, "name");
        Checks.notBlank(category, "category");
        scope = List.copyOf(scope);
    }

    public boolean hasScope(String candidate) {
        return scope.contains(candidate);
    }
}
