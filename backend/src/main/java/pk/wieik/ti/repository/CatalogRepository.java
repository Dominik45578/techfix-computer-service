package pk.wieik.ti.repository;

import pk.wieik.ti.model.CatalogItem;

import java.util.List;
import java.util.Optional;

public interface CatalogRepository {

    List<CatalogItem> findAll();

    List<CatalogItem> findByCategory(String category);

    Optional<CatalogItem> findById(long id);

    List<String> findCategories();
}
