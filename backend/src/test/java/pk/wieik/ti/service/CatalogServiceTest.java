package pk.wieik.ti.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import pk.wieik.ti.TestDatabase;
import pk.wieik.ti.model.CatalogItem;
import pk.wieik.ti.repository.jdbc.JdbcRepositories;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CatalogServiceTest {
    @TempDir
    Path directory;

    private JdbcRepositories repositories;
    private CatalogService catalog;

    @BeforeEach
    void setUp() {
        repositories = TestDatabase.create(directory);
        catalog = new CatalogService(repositories.catalog(), repositories.serviceKinds(),
                repositories.deviceCategories(), new ImageStorage(directory.resolve("uploads")),
                repositories.transactions());
    }

    @Test
    void offerMatchesWhatFrontendShows() {
        List<CatalogItem> all = catalog.findAll();

        assertEquals(8, all.size());
        CatalogItem first = all.get(0);
        assertEquals("Naprawa komputerów stacjonarnych", first.name());
        assertEquals("Naprawa", first.category());
        assertEquals("od 100 zł", first.price());
        assertEquals("1–3 dni", first.duration());
        assertEquals("1 rok", first.warranty());
        assertEquals("/images/services/img1.png", first.image());
        assertEquals(4, first.scope().size());
    }

    @Test
    void categoriesCoverOnlyKindsWithActiveServices() {
        assertEquals(List.of("Naprawa", "Oprogramowanie", "Modernizacja"), catalog.categories());
    }

    @Test
    void filteringByCategoryIgnoresCase() {
        assertEquals(4, catalog.findActiveByCategory("naprawa").size());
        assertTrue(catalog.findActiveByCategory("Nie ma takiej").isEmpty());
    }

    @Test
    void withdrawnServiceDisappearsFromOfferButStaysResolvableForOldRepairs() {
        CatalogItem first = catalog.findAll().get(0);
        repositories.catalog().update(new CatalogItem(first.id(), first.name(), first.category(),
                first.description(), first.image(), first.price(), first.duration(), first.warranty(),
                first.scope(), false));

        assertFalse(catalog.findActive().stream().anyMatch(item -> item.id() == first.id()));
        assertEquals(1, repositories.catalog().findAllByIds(List.of(first.id())).size());
    }

    @Test
    void deviceCategoriesAreListed() {
        assertFalse(catalog.deviceCategories().isEmpty());
    }
}
