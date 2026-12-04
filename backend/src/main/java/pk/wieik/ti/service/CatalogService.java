package pk.wieik.ti.service;

import pk.wieik.ti.model.CatalogItem;
import pk.wieik.ti.model.DeviceCategory;
import pk.wieik.ti.model.ServiceKind;
import pk.wieik.ti.repository.CatalogRepository;
import pk.wieik.ti.repository.DeviceCategoryRepository;
import pk.wieik.ti.repository.ServiceKindRepository;
import pk.wieik.ti.repository.TransactionRunner;

import java.util.List;
import java.util.Objects;

public final class CatalogService {
    private final CatalogRepository catalog;
    private final ServiceKindRepository serviceKinds;
    private final DeviceCategoryRepository deviceCategories;
    private final ImageStorage images;
    private final TransactionRunner transactions;

    public CatalogService(CatalogRepository catalog, ServiceKindRepository serviceKinds,
                          DeviceCategoryRepository deviceCategories, ImageStorage images,
                          TransactionRunner transactions) {
        this.catalog = catalog;
        this.serviceKinds = serviceKinds;
        this.deviceCategories = deviceCategories;
        this.images = images;
        this.transactions = transactions;
    }

    public List<CatalogItem> findActive() {
        return catalog.findActive();
    }

    public List<CatalogItem> findActiveByCategory(String category) {
        return catalog.findActiveByCategory(category);
    }

    public List<CatalogItem> findAll() {
        return catalog.findAll();
    }

    public CatalogItem get(long id) {
        return catalog.findById(id).orElseThrow(() -> new ServiceNotFoundException(id));
    }

    public List<String> categories() {
        return catalog.findCategories();
    }

    public List<String> allCategories() {
        return serviceKinds.findAllByName().stream().map(ServiceKind::kindName).toList();
    }

    public List<DeviceCategory> deviceCategories() {
        return deviceCategories.findAllByName();
    }

    public CatalogItem create(CatalogItem item, ImageUpload image) {
        rejectForeignStoredImage(item.image(), null);
        CatalogItem prepared = withStoredImage(item.withCategory(knownCategory(item.category())), image);
        try {
            return transactions.inTransaction(() -> catalog.insert(prepared));
        } catch (RuntimeException ex) {
            discardNewImage(prepared, image);
            throw ex;
        }
    }

    public CatalogItem update(long id, CatalogItem item, ImageUpload image) {
        CatalogItem existing = get(id);
        rejectForeignStoredImage(item.image(), existing.image());
        CatalogItem prepared = withStoredImage(
                item.withId(id).withCategory(knownCategory(item.category())), image);
        try {
            transactions.runInTransaction(() -> {
                if (!catalog.update(prepared)) {
                    throw new ServiceNotFoundException(id);
                }
            });
        } catch (RuntimeException ex) {
            discardNewImage(prepared, image);
            throw ex;
        }
        if (!Objects.equals(existing.image(), prepared.image())) {
            images.deleteIfStored(existing.image());
        }
        return prepared;
    }

    private CatalogItem withStoredImage(CatalogItem item, ImageUpload image) {
        return image == null ? item : item.withImage(images.save(image.content(), image.contentType()));
    }

    private void discardNewImage(CatalogItem item, ImageUpload image) {
        if (image != null) {
            images.deleteIfStored(item.image());
        }
    }

    private static void rejectForeignStoredImage(String requested, String current) {
        if (ImageStorage.isStored(requested) && !requested.equals(current)) {
            throw new IllegalArgumentException("Pole „image” może wskazywać tylko obecne zdjęcie tej usługi");
        }
    }

    private String knownCategory(String category) {
        return allCategories().stream()
                .filter(name -> name.equalsIgnoreCase(category.trim()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Nieznana kategoria usługi: " + category));
    }
}
