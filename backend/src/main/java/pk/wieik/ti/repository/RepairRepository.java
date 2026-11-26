package pk.wieik.ti.repository;

import pk.wieik.ti.model.Repair;
import pk.wieik.ti.model.RepairStatus;

import java.util.List;

public interface RepairRepository extends CrudRepository<Repair> {

    List<Repair> findAllNewestFirst();

    List<Repair> findByUserId(long userId);

    List<Repair> findByStatus(RepairStatus status);
}
