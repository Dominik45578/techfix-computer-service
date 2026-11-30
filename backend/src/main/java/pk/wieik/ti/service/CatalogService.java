package pk.wieik.ti.service;

import pk.wieik.ti.model.CatalogItem;
import pk.wieik.ti.repository.CatalogRepository;

import java.util.List;
import java.util.Optional;

public final class CatalogService {
    private final CatalogRepository catalog;

    public CatalogService(CatalogRepository catalog) {
        this.catalog = catalog;
    }

    public List<CatalogItem> findAll() {
        return catalog.findAll();
    }

    public List<CatalogItem> findByCategory(String category) {
        return catalog.findByCategory(category);
    }

    public Optional<CatalogItem> findById(long id) {
        return catalog.findById(id);
    }

    public List<String> categories() {
        return catalog.findCategories();
    }
}
