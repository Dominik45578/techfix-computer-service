package pk.wieik.ti.service;

import pk.wieik.ti.model.CatalogItem;
import pk.wieik.ti.model.Repair;
import pk.wieik.ti.model.RepairCostItem;
import pk.wieik.ti.model.User;

import java.math.BigDecimal;
import java.util.List;

/**
 * Zgłoszenie razem z powiązanymi danymi, tak jak potrzebują ich widoki.
 * {@code technician} i {@code service} są {@code null}, gdy zgłoszenie ich nie ma.
 * Notatki są od najnowszych.
 */
public record RepairView(Repair repair, User customer, User technician, CatalogItem service,
                         List<RepairNote> notes, List<RepairCostItem> costItems) {
    public RepairView {
        notes = List.copyOf(notes);
        costItems = List.copyOf(costItems);
    }

    public BigDecimal totalCost() {
        return costItems.isEmpty() ? null
                : costItems.stream().map(RepairCostItem::total).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public boolean isSettled() {
        return !costItems.isEmpty();
    }
}
