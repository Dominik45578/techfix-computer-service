package pk.wieik.ti.service;

import pk.wieik.ti.model.CatalogItem;
import pk.wieik.ti.model.EventType;
import pk.wieik.ti.model.Repair;
import pk.wieik.ti.model.RepairStatus;
import pk.wieik.ti.repository.CatalogRepository;
import pk.wieik.ti.repository.RepairRepository;
import pk.wieik.ti.repository.TransactionRunner;

import java.util.List;

import static pk.wieik.ti.service.RepairValidation.*;

public final class ClientRepairService {
    private final RepairRepository repairs;
    private final CatalogRepository catalog;
    private final RepairViews views;
    private final EventEmitter events;
    private final TransactionRunner transactions;

    public ClientRepairService(RepairRepository repairs, CatalogRepository catalog, RepairViews views,
                               EventEmitter events, TransactionRunner transactions) {
        this.repairs = repairs;
        this.catalog = catalog;
        this.views = views;
        this.events = events;
        this.transactions = transactions;
    }

    public List<RepairView> findMine(long userId) {
        return views.of(repairs.findByUserId(userId));
    }

    public RepairView getMine(long userId, long repairId) {
        return views.of(findMine(userId, repairId));
    }

    public RepairView submit(long userId, RepairSubmissionRequest request) {
        CatalogItem service = catalog.findById(request.serviceId())
                .filter(CatalogItem::active)
                .orElseThrow(() -> new IllegalArgumentException("Wybrana usługa nie jest dostępna"));
        String scope = text(request.scope(), "Zakres zgłoszenia", MAX_TEXT_LENGTH);
        if (!service.scope().contains(scope)) {
            throw new IllegalArgumentException("Wybrany zakres nie należy do usługi „" + service.name() + "”");
        }
        Repair repair = Repair.of(userId, service.id(), scope,
                text(request.deviceName(), "Urządzenie", MAX_DEVICE_NAME_LENGTH),
                text(request.problemDescription(), "Opis problemu", MIN_DESCRIPTION_LENGTH, MAX_TEXT_LENGTH));
        return transactions.inTransaction(() -> {
            Repair saved = repairs.insert(repair);
            events.emit(EventType.REPAIR_STATUS_CHANGED, saved);
            return views.of(saved);
        });
    }

    public RepairView cancel(long userId, long repairId) {
        return transactions.inTransaction(() -> {
            Repair repair = findMine(userId, repairId);
            if (repair.status() == RepairStatus.CANCELLED) {
                return views.of(repair);
            }
            if (!repair.isWaitingForTechnician()) {
                throw new RepairConflictException(
                        "Zgłoszenie jest już w realizacji. Aby je anulować, skontaktuj się z serwisem");
            }
            Repair cancelled = repair.withStatus(RepairStatus.CANCELLED);
            if (!repairs.updateFrom(repair, cancelled)) {
                throw new RepairConflictException("Zgłoszenie właśnie przejął technik. Odśwież widok");
            }
            events.emit(EventType.REPAIR_STATUS_CHANGED, cancelled);
            return views.of(cancelled);
        });
    }

    /** Cudze zgłoszenie wygląda dla klienta tak samo jak nieistniejące, żeby nie zdradzać, że jest w bazie. */
    private Repair findMine(long userId, long repairId) {
        return repairs.findById(repairId)
                .filter(found -> found.belongsTo(userId))
                .orElseThrow(RepairNotFoundException::new);
    }
}
