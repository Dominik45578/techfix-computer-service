package pk.wieik.ti.repository;

import pk.wieik.ti.model.RepairComment;

import java.util.List;

public interface RepairCommentRepository extends CrudRepository<RepairComment> {

    List<RepairComment> findByRepairId(long repairId);
}
