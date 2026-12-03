package pk.wieik.ti.repository;

import pk.wieik.ti.model.CatalogItem;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface CatalogRepository {

    List<CatalogItem> findActive();

    List<CatalogItem> findActiveByCategory(String category);

    List<CatalogItem> findAll();

    Optional<CatalogItem> findById(long id);

    /** Także usługi wycofane, bo wskazują na nie dawne zgłoszenia. */
    List<CatalogItem> findAllByIds(Collection<Long> ids);

    /** Rodzaje usług, w których jest co najmniej jedna aktywna usługa. */
    List<String> findCategories();

    CatalogItem insert(CatalogItem item);

    boolean update(CatalogItem item);
}
