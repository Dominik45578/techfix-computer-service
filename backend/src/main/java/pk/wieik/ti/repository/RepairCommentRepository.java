package pk.wieik.ti.repository;

import pk.wieik.ti.model.RepairComment;

import java.util.Collection;
import java.util.List;

public interface RepairCommentRepository extends CrudRepository<RepairComment> {

    List<RepairComment> findByRepairId(long repairId);

    /** Od najnowszych w obrębie zlecenia, tak jak historia notatek na froncie. */
    List<RepairComment> findByRepairIds(Collection<Long> repairIds);
}
