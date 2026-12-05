package pk.wieik.ti.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import pk.wieik.ti.TestDatabase;
import pk.wieik.ti.model.RepairCommentKind;
import pk.wieik.ti.model.RepairStatus;
import pk.wieik.ti.model.UserRole;
import pk.wieik.ti.repository.RepairFilter;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static pk.wieik.ti.service.RepairTestSupport.*;

class TechnicianRepairServiceTest {
    @TempDir
    Path directory;

    private RepairTestSupport support;
    private TechnicianRepairService service;
    private long jan;
    private long other;

    @BeforeEach
    void setUp() {
        support = new RepairTestSupport(TestDatabase.create(directory));
        service = support.technician;
        jan = support.userId(TECHNICIAN_EMAIL);
        other = support.newUser("drugi.technik@example.com", UserRole.ADMIN);
    }

    @Test
    void queueHoldsOnlyNewTicketsWithoutTechnician() {
        List<RepairView> queue = service.search(RepairFilter.waitingForTechnician());

        assertEquals(20, queue.size());
        assertTrue(queue.stream().allMatch(view -> view.repair().isWaitingForTechnician()));
        assertTrue(queue.stream().allMatch(view -> view.service() != null && view.customer() != null));
    }

    @Test
    void mineAndHistoryBelongToTheTechnician() {
        assertEquals(5, service.search(RepairFilter.inProgressBy(jan)).size());
        List<RepairView> history = service.search(RepairFilter.completedBy(jan));
        assertEquals(List.of(COMPLETED), history.stream().map(view -> view.repair().id()).toList());
        assertEquals(0, new BigDecimal("450.00").compareTo(history.get(0).totalCost()));

        assertTrue(service.search(RepairFilter.inProgressBy(other)).isEmpty());
        assertTrue(service.search(RepairFilter.completedBy(other)).isEmpty());
    }

    @Test
    void statusOutsideViewMatchesNothing() {
        assertTrue(service.search(RepairFilter.inProgressBy(jan).withStatus(RepairStatus.NEW)).isEmpty());
        assertEquals(5, service.search(RepairFilter.inProgressBy(jan).withStatus(RepairStatus.IN_REPAIR)).size());
    }

    @Test
    void claimAssignsTechnicianAndTakesTicketOffTheQueue() {
        RepairView claimed = service.claim(other, QUEUED);

        assertEquals(RepairStatus.ACCEPTED, claimed.repair().status());
        assertEquals(other, claimed.repair().technicianId());
        assertNotNull(claimed.technician());
        assertEquals(19, service.search(RepairFilter.waitingForTechnician()).size());
        assertEquals(1, service.search(RepairFilter.inProgressBy(other)).size());
    }

    @Test
    void ticketCanBeClaimedOnlyOnce() {
        service.claim(other, QUEUED);

        assertEquals(other, service.claim(other, QUEUED).repair().technicianId());
        RepairConflictException taken = assertThrows(RepairConflictException.class, () -> service.claim(jan, QUEUED));
        assertTrue(taken.getMessage().contains("inny technik"));
    }

    @Test
    void acceptingQueuedTicketClaimsIt() {
        RepairView accepted = service.changeStatus(other, QUEUED, RepairStatus.ACCEPTED);

        assertEquals(other, accepted.repair().technicianId());
    }

    @Test
    void anyTechnicianCanRejectQueuedTicket() {
        RepairView rejected = service.changeStatus(other, QUEUED, RepairStatus.REJECTED);

        assertEquals(RepairStatus.REJECTED, rejected.repair().status());
        assertNull(rejected.repair().technicianId());
    }

    @Test
    void onlyAssignedTechnicianWorksOnTicket() {
        assertThrows(RepairAccessDeniedException.class,
                () -> service.changeStatus(other, IN_REPAIR, RepairStatus.CANCELLED));
        assertThrows(RepairAccessDeniedException.class, () -> service.addNote(other, IN_REPAIR, "Notatka"));
        assertThrows(RepairAccessDeniedException.class, () -> service.addNote(jan, QUEUED, "Notatka"));
        assertThrows(RepairAccessDeniedException.class, () -> service.settle(other, IN_REPAIR, items()));
    }

    @Test
    void statusFollowsWorkflow() {
        service.claim(other, QUEUED);

        assertThrows(InvalidStatusTransitionException.class,
                () -> service.changeStatus(other, QUEUED, RepairStatus.COMPLETED));
        assertEquals(RepairStatus.IN_REPAIR, service.changeStatus(other, QUEUED, RepairStatus.IN_REPAIR).repair().status());
        assertThrows(InvalidStatusTransitionException.class,
                () -> service.changeStatus(jan, COMPLETED, RepairStatus.IN_REPAIR));
    }

    @Test
    void completingRequiresSettlement() {
        RepairConflictException missing = assertThrows(RepairConflictException.class,
                () -> service.changeStatus(jan, IN_REPAIR, RepairStatus.COMPLETED));
        assertTrue(missing.getMessage().contains("rozliczenie"));

        service.settle(jan, IN_REPAIR, items());
        RepairView completed = service.changeStatus(jan, IN_REPAIR, RepairStatus.COMPLETED);

        assertEquals(RepairStatus.COMPLETED, completed.repair().status());
        assertNotNull(completed.repair().completedAt());
        assertEquals(2, service.search(RepairFilter.completedBy(jan)).size());
    }

    @Test
    void settlementStoresItemsAndAddsSummaryNote() {
        RepairView settled = service.settle(jan, IN_REPAIR, items());

        assertEquals(0, new BigDecimal("125.00").compareTo(settled.totalCost()));
        RepairNote latest = settled.notes().get(0);
        assertEquals(RepairCommentKind.QUOTE, latest.comment().kind());
        assertEquals("Jan Kowalski", latest.authorName());
        assertEquals("""
                Końcowe rozliczenie naprawy:

                - Pasta termoprzewodząca: 2 szt. × 12.50 zł = 25.00 zł
                - Robocizna: 1 szt. × 100.00 zł = 100.00 zł

                Całkowity koszt: 125.00 zł""", latest.comment().content());
        assertThrows(RepairConflictException.class, () -> service.settle(jan, IN_REPAIR, items()));
    }

    @Test
    void settlementRejectsInvalidItems() {
        assertThrows(IllegalArgumentException.class, () -> service.settle(jan, IN_REPAIR, List.of()));
        assertThrows(IllegalArgumentException.class, () -> service.settle(jan, IN_REPAIR,
                List.of(new CostItemRequest("Śrubka", 1, new BigDecimal("0.001")))));
        assertThrows(IllegalArgumentException.class, () -> service.settle(jan, IN_REPAIR,
                List.of(new CostItemRequest("Śrubka", 0, BigDecimal.ONE))));
        assertThrows(IllegalArgumentException.class, () -> service.settle(jan, IN_REPAIR,
                List.of(new CostItemRequest(" ", 1, BigDecimal.ONE))));
        assertNull(service.get(IN_REPAIR).totalCost());
    }

    @Test
    void noteIsNewestInHistory() {
        RepairNote note = service.addNote(jan, IN_REPAIR, "  Wymieniono zasilacz.  ");

        assertEquals("Wymieniono zasilacz.", note.comment().content());
        assertEquals("Jan Kowalski", note.authorName());
        assertEquals(note.comment().id(), service.get(IN_REPAIR).notes().get(0).comment().id());
    }

    @Test
    void finishedTicketTakesNoMoreNotes() {
        assertThrows(RepairConflictException.class, () -> service.addNote(jan, COMPLETED, "Za późno"));
    }

    @Test
    void unknownTicketIsNotFound() {
        assertThrows(RepairNotFoundException.class, () -> service.get(999_999));
        assertThrows(RepairNotFoundException.class, () -> service.claim(jan, 999_999));
    }

    private static List<CostItemRequest> items() {
        return List.of(
                new CostItemRequest("Pasta termoprzewodząca", 2, new BigDecimal("12.5")),
                new CostItemRequest("Robocizna", 1, new BigDecimal("100")));
    }
}
