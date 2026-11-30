package pk.wieik.ti.model;

import java.util.List;

public record CatalogItem(long id, String name, String category, String description, String image,
                          String price, String duration, String warranty, List<String> scope) {

    public CatalogItem {
        Checks.positiveId(id, "id");
        Checks.notBlank(name, "name");
        Checks.notBlank(category, "category");
        scope = List.copyOf(scope);
    }
}
