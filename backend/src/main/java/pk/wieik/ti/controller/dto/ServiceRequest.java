package pk.wieik.ti.controller.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import pk.wieik.ti.model.CatalogItem;

import java.util.List;
import java.util.Objects;

public record ServiceRequest(String name, String category, String description, String image, String price,
                             String duration, String warranty, List<String> scope,
                             @JsonProperty("isActive") Boolean isActive) {

    public ServiceRequest {
        RequestValidator.notBlank(name, "name");
        RequestValidator.notBlank(category, "category");
        RequestValidator.notBlank(description, "description");
        RequestValidator.notBlank(price, "price");
        RequestValidator.notBlank(duration, "duration");
        scope = scope == null ? List.of() : scope.stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(item -> !item.isEmpty())
                .toList();
    }

    public CatalogItem toItem() {
        return new CatalogItem(0, name.trim(), category.trim(), description.trim(), blankToNull(image),
                price.trim(), duration.trim(), blankToNull(warranty), scope, isActive == null || isActive);
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
