package pk.wieik.ti.model;

import java.math.BigDecimal;

public record RepairCostItem(long id, long repairId, String name, int quantity, BigDecimal unitPrice) {

    public RepairCostItem {
        Checks.positiveId(repairId, "repairId");
        Checks.notBlank(name, "name");
        Checks.positive(quantity, "quantity");
        Checks.nonNegative(unitPrice, "unitPrice");
    }

    public static RepairCostItem of(long repairId, String name, int quantity, BigDecimal unitPrice) {
        return new RepairCostItem(0, repairId, name, quantity, unitPrice);
    }

    public RepairCostItem withId(long newId) {
        return new RepairCostItem(newId, repairId, name, quantity, unitPrice);
    }

    public BigDecimal total() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }
}
