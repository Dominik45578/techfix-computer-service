package pk.wieik.ti.model;

import java.util.List;

public record CatalogItem(long id, String name, String category, String description, String image,
                          String price, String duration, String warranty, List<String> scope,
                          boolean active) {

    public CatalogItem {
        Checks.notBlank(name, "name");
        Checks.notBlank(category, "category");
        Checks.notBlank(description, "description");
        Checks.notBlank(price, "price");
        Checks.notBlank(duration, "duration");
        scope = List.copyOf(scope);
    }

    public CatalogItem withId(long newId) {
        return new CatalogItem(newId, name, category, description, image, price, duration, warranty, scope, active);
    }

    public CatalogItem withCategory(String newCategory) {
        return new CatalogItem(id, name, newCategory, description, image, price, duration, warranty, scope, active);
    }

    public CatalogItem withImage(String newImage) {
        return new CatalogItem(id, name, category, description, newImage, price, duration, warranty, scope, active);
    }
}
