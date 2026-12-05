package pk.wieik.ti.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import pk.wieik.ti.TestDatabase;
import pk.wieik.ti.model.CatalogItem;
import pk.wieik.ti.model.RepairStatus;
import pk.wieik.ti.model.UserRole;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static pk.wieik.ti.service.RepairTestSupport.*;

class ClientRepairServiceTest {
    private static final String DESCRIPTION = "Laptop nie uruchamia się po podłączeniu ładowarki.";

    @TempDir
    Path directory;

    private RepairTestSupport support;
    private ClientRepairService service;
    private long client;
    private CatalogItem offer;

    @BeforeEach
    void setUp() {
        support = new RepairTestSupport(TestDatabase.create(directory));
        service = support.client;
        client = support.newUser("klient@example.com", UserRole.CLIENT);
        offer = support.repositories.catalog().findActive().get(0);
    }

    @Test
    void submittedTicketWaitsInQueue() {
        RepairView submitted = service.submit(client, request(offer.scope().get(0)));

        assertEquals(RepairStatus.NEW, submitted.repair().status());
        assertTrue(submitted.repair().isWaitingForTechnician());
        assertEquals(offer.id(), submitted.service().id());
        assertEquals(offer.scope().get(0), submitted.repair().scope());
        assertEquals("Dell Inspiron 15", submitted.repair().deviceName());
        assertNull(submitted.totalCost());
        assertEquals(List.of(submitted.repair().id()),
                service.findMine(client).stream().map(view -> view.repair().id()).toList());
    }

    @Test
    void scopeMustBelongToService() {
        assertThrows(IllegalArgumentException.class, () -> service.submit(client, request("Zakres, którego nie ma")));
    }

    @Test
    void withdrawnServiceTakesNoTickets() {
        support.repositories.catalog().update(new CatalogItem(offer.id(), offer.name(), offer.category(),
                offer.description(), offer.image(), offer.price(), offer.duration(), offer.warranty(),
                offer.scope(), false));

        assertThrows(IllegalArgumentException.class, () -> service.submit(client, request(offer.scope().get(0))));
    }

    @Test
    void descriptionNeedsTenCharacters() {
        assertThrows(IllegalArgumentException.class, () -> service.submit(client,
                new RepairSubmissionRequest(offer.id(), offer.scope().get(0), "Dell", "Za krótko")));
    }

    @Test
    void foreignTicketLooksLikeMissingOne() {
        assertThrows(RepairNotFoundException.class, () -> service.getMine(client, QUEUED));
    }

    @Test
    void clientCancelsTicketBeforeTechnicianClaimsIt() {
        long id = service.submit(client, request(offer.scope().get(0))).repair().id();

        assertEquals(RepairStatus.CANCELLED, service.cancel(client, id).repair().status());
        assertEquals(RepairStatus.CANCELLED, service.cancel(client, id).repair().status());
    }

    @Test
    void claimedTicketCannotBeCancelledByClient() {
        long id = service.submit(client, request(offer.scope().get(0))).repair().id();
        support.technician.claim(support.userId(TECHNICIAN_EMAIL), id);

        assertThrows(RepairConflictException.class, () -> service.cancel(client, id));
        assertEquals("Jan Kowalski", service.getMine(client, id).technician().fullName());
    }

    private RepairSubmissionRequest request(String scope) {
        return new RepairSubmissionRequest(offer.id(), scope, "  Dell Inspiron 15 ", DESCRIPTION);
    }
}
