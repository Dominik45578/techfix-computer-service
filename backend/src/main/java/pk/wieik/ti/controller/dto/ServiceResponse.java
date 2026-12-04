package pk.wieik.ti.controller.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import pk.wieik.ti.model.CatalogItem;

import java.util.List;

public record ServiceResponse(long id, String name, String category, String description, String image,
                              String price, String duration, String warranty, List<String> scope,
                              @JsonProperty("isActive") boolean isActive) {

    public static ServiceResponse from(CatalogItem item) {
        return new ServiceResponse(item.id(), item.name(), item.category(), item.description(), item.image(),
                item.price(), item.duration(), item.warranty(), item.scope(), item.active());
    }

    public static List<ServiceResponse> fromAll(List<CatalogItem> items) {
        return items.stream().map(ServiceResponse::from).toList();
    }
}
