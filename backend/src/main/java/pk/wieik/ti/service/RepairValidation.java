package pk.wieik.ti.service;

import java.math.BigDecimal;
import java.util.List;

final class RepairValidation {
    static final int MAX_DEVICE_NAME_LENGTH = 100;
    static final int MIN_DESCRIPTION_LENGTH = 10;
    static final int MAX_TEXT_LENGTH = 2000;
    static final int MAX_COST_ITEMS = 50;
    static final int MAX_COST_ITEM_NAME_LENGTH = 100;
    static final int MAX_QUANTITY = 1000;
    static final BigDecimal MAX_UNIT_PRICE = new BigDecimal("1000000");

    private RepairValidation() {}

    static String text(String text, String label, int maxLength) {
        return text(text, label, 1, maxLength);
    }

    static String text(String text, String label, int minLength, int maxLength) {
        String value = text == null ? "" : text.trim();
        if (value.isEmpty()) {
            throw new IllegalArgumentException("Pole „" + label + "” nie może być puste");
        }
        if (value.length() < minLength) {
            throw new IllegalArgumentException("Pole „" + label + "” musi mieć co najmniej " + minLength + " znaków");
        }
        if (value.length() > maxLength) {
            throw new IllegalArgumentException("Pole „" + label + "” może mieć najwyżej " + maxLength + " znaków");
        }
        return value;
    }

    static List<CostItemRequest> costItems(List<CostItemRequest> items) {
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Rozliczenie musi mieć co najmniej jedną pozycję");
        }
        if (items.size() > MAX_COST_ITEMS) {
            throw new IllegalArgumentException("Rozliczenie może mieć najwyżej " + MAX_COST_ITEMS + " pozycji");
        }
        return items.stream().map(RepairValidation::costItem).toList();
    }

    private static CostItemRequest costItem(CostItemRequest item) {
        if (item == null) {
            throw new IllegalArgumentException("Pozycja rozliczenia nie może być pusta");
        }
        String name = text(item.name(), "Nazwa pozycji", MAX_COST_ITEM_NAME_LENGTH);
        if (item.quantity() < 1 || item.quantity() > MAX_QUANTITY) {
            throw new IllegalArgumentException("Ilość w pozycji „" + name + "” musi być od 1 do " + MAX_QUANTITY);
        }
        BigDecimal price = item.unitPrice();
        if (price == null || price.signum() < 0 || price.compareTo(MAX_UNIT_PRICE) > 0) {
            throw new IllegalArgumentException("Cena w pozycji „" + name + "” musi być od 0 do "
                    + MAX_UNIT_PRICE.toPlainString() + " zł");
        }
        if (price.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException("Cena w pozycji „" + name + "” może mieć najwyżej dwa miejsca po przecinku");
        }
        return new CostItemRequest(name, item.quantity(), price.setScale(2));
    }
}
