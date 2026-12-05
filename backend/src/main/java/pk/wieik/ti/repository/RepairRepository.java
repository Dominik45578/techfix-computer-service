package pk.wieik.ti.repository;

import pk.wieik.ti.model.Repair;

import java.util.List;

public interface RepairRepository extends CrudRepository<Repair> {

    List<Repair> search(RepairFilter filter);

    List<Repair> findByUserId(long userId);

    /**
     * Zapisuje zmianę tylko wtedy, gdy w bazie nadal są status i technik z {@code previous}.
     * Zwraca {@code false}, gdy ktoś zmienił zlecenie w międzyczasie (np. przejął je inny technik).
     */
    boolean updateFrom(Repair previous, Repair updated);
}
