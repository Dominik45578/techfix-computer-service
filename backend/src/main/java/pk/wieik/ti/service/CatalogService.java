package pk.wieik.ti.service;

import pk.wieik.ti.model.CatalogItem;
import pk.wieik.ti.model.DeviceCategory;
import pk.wieik.ti.repository.CatalogRepository;
import pk.wieik.ti.repository.DeviceCategoryRepository;

import java.util.List;
import java.util.Optional;

public final class CatalogService {
    private final CatalogRepository catalog;
    private final DeviceCategoryRepository deviceCategories;

    public CatalogService(CatalogRepository catalog, DeviceCategoryRepository deviceCategories) {
        this.catalog = catalog;
        this.deviceCategories = deviceCategories;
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

    public List<DeviceCategory> deviceCategories() {
        return deviceCategories.findAllByName();
    }
}
