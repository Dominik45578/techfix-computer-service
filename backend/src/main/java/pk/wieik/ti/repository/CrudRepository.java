package pk.wieik.ti.repository;

import java.util.List;
import java.util.Optional;

public interface CrudRepository<T> {

    List<T> findAll();

    Optional<T> findById(long id);

    long count();

    T insert(T entity);

    boolean update(T entity);

    boolean deleteById(long id);
}
