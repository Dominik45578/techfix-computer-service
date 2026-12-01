package pk.wieik.ti.repository;

import pk.wieik.ti.model.CatalogItem;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface CatalogRepository {

    List<CatalogItem> findAll();

    List<CatalogItem> findByCategory(String category);

    Optional<CatalogItem> findById(long id);

    /** Także usługi wycofane z oferty: zlecenia historyczne nadal się do nich odwołują. */
    List<CatalogItem> findAllByIds(Collection<Long> ids);

    /** Rodzaje usług, w których jest co najmniej jedna aktywna usługa. */
    List<String> findCategories();
}
