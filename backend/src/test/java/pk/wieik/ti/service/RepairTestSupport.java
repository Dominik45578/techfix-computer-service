package pk.wieik.ti.service;

import pk.wieik.ti.model.User;
import pk.wieik.ti.model.UserRole;
import pk.wieik.ti.repository.jdbc.JdbcRepositories;

final class RepairTestSupport {
    /** Technik z danych testowych: prowadzi 1021–1025 (w naprawie) i zakończył 1045. */
    static final String TECHNICIAN_EMAIL = "jan.kowalski@example.com";
    static final long QUEUED = 1001;
    static final long IN_REPAIR = 1021;
    static final long COMPLETED = 1045;

    final JdbcRepositories repositories;
    final ClientRepairService client;
    final TechnicianRepairService technician;

    RepairTestSupport(JdbcRepositories repositories) {
        this.repositories = repositories;
        RepairViews views = new RepairViews(repositories.repairComments(), repositories.repairCostItems(),
                repositories.users(), repositories.catalog());
        EventEmitter events = new EventEmitter(repositories.events());
        this.client = new ClientRepairService(repositories.repairs(), repositories.catalog(), views, events,
                repositories.transactions());
        this.technician = new TechnicianRepairService(repositories.repairs(), repositories.repairComments(),
                repositories.repairCostItems(), views, events, repositories.transactions());
    }

    long userId(String email) {
        return repositories.users().findByEmail(email).orElseThrow().id();
    }

    long newUser(String email, UserRole role) {
        return repositories.users().insert(User.of(email, "!", "Test", role.name(), null, null, role)).id();
    }
}
