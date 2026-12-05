package pk.wieik.ti.service;

import java.math.BigDecimal;

public record CostItemRequest(String name, int quantity, BigDecimal unitPrice) {}
