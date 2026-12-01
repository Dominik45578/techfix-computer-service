package pk.wieik.ti.controller.dto;

import org.junit.jupiter.api.Test;
import pk.wieik.ti.model.UserRole;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ApiNamesTest {

    @Test
    void rolesMatchFrontend() {
        assertEquals("user", ApiNames.role(UserRole.CLIENT));
        assertEquals("admin", ApiNames.role(UserRole.ADMIN));
    }
}
