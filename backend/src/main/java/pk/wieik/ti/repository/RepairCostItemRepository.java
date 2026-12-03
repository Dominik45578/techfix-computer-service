package pk.wieik.ti.repository;

import pk.wieik.ti.model.RepairCostItem;

import java.util.Collection;
import java.util.List;

public interface RepairCostItemRepository {

    List<RepairCostItem> findByRepairIds(Collection<Long> repairIds);

    boolean existsForRepair(long repairId);

    List<RepairCostItem> insertAll(List<RepairCostItem> items);
}
