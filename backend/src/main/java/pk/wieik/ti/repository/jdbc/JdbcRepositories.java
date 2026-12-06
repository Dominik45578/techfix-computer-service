package pk.wieik.ti.repository.jdbc;

import pk.wieik.ti.repository.CatalogRepository;
import pk.wieik.ti.repository.DeviceCategoryRepository;
import pk.wieik.ti.repository.EventRepository;
import pk.wieik.ti.repository.PasswordResetTokenRepository;
import pk.wieik.ti.repository.PurchaseRepository;
import pk.wieik.ti.repository.RefreshTokenRepository;
import pk.wieik.ti.repository.RepairCommentRepository;
import pk.wieik.ti.repository.RepairCostItemRepository;
import pk.wieik.ti.repository.RepairRepository;
import pk.wieik.ti.repository.ReservationRepository;
import pk.wieik.ti.repository.ServiceKindRepository;
import pk.wieik.ti.repository.TransactionRunner;
import pk.wieik.ti.repository.UserRepository;

import javax.sql.DataSource;

public final class JdbcRepositories {
    private final Jdbc jdbc;

    private final UserRepository users;
    private final RefreshTokenRepository refreshTokens;
    private final PasswordResetTokenRepository passwordResetTokens;
    private final DeviceCategoryRepository deviceCategories;
    private final ServiceKindRepository serviceKinds;
    private final PurchaseRepository purchases;
    private final ReservationRepository reservations;
    private final RepairRepository repairs;
    private final RepairCommentRepository repairComments;
    private final RepairCostItemRepository repairCostItems;
    private final EventRepository events;
    private final CatalogRepository catalog;

    public JdbcRepositories(DataSource dataSource) {
        this.jdbc = new Jdbc(dataSource);
        this.users = new JdbcUserRepository(jdbc);
        this.refreshTokens = new JdbcRefreshTokenRepository(jdbc);
        this.passwordResetTokens = new JdbcPasswordResetTokenRepository(jdbc);
        this.deviceCategories = new JdbcDeviceCategoryRepository(jdbc);
        this.serviceKinds = new JdbcServiceKindRepository(jdbc);
        this.purchases = new JdbcPurchaseRepository(jdbc);
        this.reservations = new JdbcReservationRepository(jdbc);
        this.repairs = new JdbcRepairRepository(jdbc);
        this.repairComments = new JdbcRepairCommentRepository(jdbc);
        this.repairCostItems = new JdbcRepairCostItemRepository(jdbc);
        this.events = new JdbcEventRepository(jdbc);
        this.catalog = new JdbcCatalogRepository(jdbc);
    }

    public TransactionRunner transactions() {
        return jdbc;
    }

    public UserRepository users() {
        return users;
    }

    public RefreshTokenRepository refreshTokens() {
        return refreshTokens;
    }

    public PasswordResetTokenRepository passwordResetTokens() {
        return passwordResetTokens;
    }

    public DeviceCategoryRepository deviceCategories() {
        return deviceCategories;
    }

    public ServiceKindRepository serviceKinds() {
        return serviceKinds;
    }

    public PurchaseRepository purchases() {
        return purchases;
    }

    public ReservationRepository reservations() {
        return reservations;
    }

    public RepairRepository repairs() {
        return repairs;
    }

    public RepairCommentRepository repairComments() {
        return repairComments;
    }

    public RepairCostItemRepository repairCostItems() {
        return repairCostItems;
    }

    public EventRepository events() {
        return events;
    }

    public CatalogRepository catalog() {
        return catalog;
    }
}
