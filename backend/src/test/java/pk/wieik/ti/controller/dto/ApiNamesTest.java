package pk.wieik.ti.controller.dto;

import org.junit.jupiter.api.Test;
import pk.wieik.ti.model.RepairCommentKind;
import pk.wieik.ti.model.RepairStatus;
import pk.wieik.ti.model.UserRole;

import static org.junit.jupiter.api.Assertions.*;

class ApiNamesTest {

    @Test
    void rolesMatchFrontend() {
        assertEquals("user", ApiNames.role(UserRole.CLIENT));
        assertEquals("admin", ApiNames.role(UserRole.ADMIN));
    }

    @Test
    void statusesMatchFrontendAndParseBack() {
        assertEquals("pending", ApiNames.status(RepairStatus.NEW));
        assertEquals("in_progress", ApiNames.status(RepairStatus.IN_REPAIR));
        for (RepairStatus status : RepairStatus.values()) {
            assertEquals(status, ApiNames.parseStatus(ApiNames.status(status)));
        }
    }

    @Test
    void backendStatusNamesAreNotAccepted() {
        assertThrows(IllegalArgumentException.class, () -> ApiNames.parseStatus("IN_REPAIR"));
        assertThrows(IllegalArgumentException.class, () -> ApiNames.parseStatus(null));
    }

    @Test
    void noteTypesMatchFrontend() {
        assertEquals("note", ApiNames.noteType(RepairCommentKind.MESSAGE));
        assertEquals("settlement", ApiNames.noteType(RepairCommentKind.QUOTE));
    }

    @Test
    void transitionErrorUsesFrontendNames() {
        assertEquals("Nie można zmienić statusu z accepted na completed. Dozwolone: [cancelled, in_progress]",
                ApiNames.transitionError(RepairStatus.ACCEPTED, RepairStatus.COMPLETED));
        assertTrue(ApiNames.transitionError(RepairStatus.COMPLETED, RepairStatus.IN_REPAIR).contains("completed"));
    }
}
