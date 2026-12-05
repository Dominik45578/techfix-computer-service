package pk.wieik.ti.controller.dto;

import pk.wieik.ti.service.CostItemRequest;

import java.math.BigDecimal;
import java.util.List;

/** Pozycje jak w {@code RepairCost.jsx}. Sumę i notatkę z zestawieniem wylicza backend. */
public record SettleRepairRequest(List<Item> items) {
    public SettleRepairRequest {
        RequestValidator.notNull(items, "items");
    }

    public record Item(String name, Integer quantity, BigDecimal unitPrice) {
        public Item {
            RequestValidator.notBlank(name, "name");
            RequestValidator.notNull(quantity, "quantity");
            RequestValidator.notNull(unitPrice, "unitPrice");
        }
    }

    public List<CostItemRequest> toCostItemRequests() {
        return items.stream()
                .map(item -> item == null ? null : new CostItemRequest(item.name(), item.quantity(), item.unitPrice()))
                .toList();
    }
}
