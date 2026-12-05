package pk.wieik.ti.service;

import pk.wieik.ti.model.EventType;
import pk.wieik.ti.model.Repair;
import pk.wieik.ti.model.RepairComment;
import pk.wieik.ti.model.RepairCommentKind;
import pk.wieik.ti.model.RepairCostItem;
import pk.wieik.ti.model.RepairStatus;
import pk.wieik.ti.repository.RepairCommentRepository;
import pk.wieik.ti.repository.RepairCostItemRepository;
import pk.wieik.ti.repository.RepairFilter;
import pk.wieik.ti.repository.RepairRepository;
import pk.wieik.ti.repository.TransactionRunner;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.stream.Collectors;

import static pk.wieik.ti.service.RepairValidation.*;

/**
 * Zgłoszenia z perspektywy serwisu. Technik przejmuje zgłoszenie z kolejki i od tej chwili tylko on
 * zmienia jego status, dopisuje notatki i rozlicza koszty. Odrzucić zgłoszenie z kolejki może każdy technik.
 */
public final class TechnicianRepairService {
    private final RepairRepository repairs;
    private final RepairCommentRepository comments;
    private final RepairCostItemRepository costItems;
    private final RepairViews views;
    private final EventEmitter events;
    private final TransactionRunner transactions;

    public TechnicianRepairService(RepairRepository repairs, RepairCommentRepository comments,
                                   RepairCostItemRepository costItems, RepairViews views,
                                   EventEmitter events, TransactionRunner transactions) {
        this.repairs = repairs;
        this.comments = comments;
        this.costItems = costItems;
        this.views = views;
        this.events = events;
        this.transactions = transactions;
    }

    public List<RepairView> search(RepairFilter filter) {
        return views.of(repairs.search(filter));
    }

    public RepairView get(long repairId) {
        return views.of(find(repairId));
    }

    public RepairView claim(long technicianId, long repairId) {
        return transactions.inTransaction(() -> {
            Repair repair = find(repairId);
            if (repair.isAssignedTo(technicianId) && repair.status() == RepairStatus.ACCEPTED) {
                return views.of(repair);
            }
            if (!repair.isWaitingForTechnician()) {
                throw claimConflict(repair, technicianId);
            }
            Repair claimed = repair.claimedBy(technicianId);
            if (!repairs.updateFrom(repair, claimed)) {
                throw claimConflict(find(repairId), technicianId);
            }
            events.emit(EventType.REPAIR_STATUS_CHANGED, claimed);
            return views.of(claimed);
        });
    }

    /**
     * Ustawienie tego samego statusu niczego nie zmienia. {@code ACCEPTED} dla zgłoszenia z kolejki
     * oznacza przejęcie. Zakończyć można dopiero rozliczone zgłoszenie.
     */
    public RepairView changeStatus(long technicianId, long repairId, RepairStatus newStatus) {
        return transactions.inTransaction(() -> {
            Repair repair = find(repairId);
            if (repair.status() == newStatus) {
                return views.of(repair);
            }
            if (repair.isWaitingForTechnician() && newStatus == RepairStatus.ACCEPTED) {
                return claim(technicianId, repairId);
            }
            if (!repair.isWaitingForTechnician() && !repair.isAssignedTo(technicianId)) {
                throw new RepairAccessDeniedException();
            }
            if (!repair.status().canTransitionTo(newStatus)) {
                throw new InvalidStatusTransitionException(repair.status(), newStatus);
            }
            if (newStatus == RepairStatus.COMPLETED && !costItems.existsForRepair(repairId)) {
                throw new RepairConflictException("Przed zakończeniem zgłoszenia dodaj rozliczenie kosztów naprawy");
            }
            Repair updated = repair.withStatus(newStatus);
            if (!repairs.updateFrom(repair, updated)) {
                throw concurrentChange();
            }
            events.emit(EventType.REPAIR_STATUS_CHANGED, updated);
            return views.of(updated);
        });
    }

    public RepairNote addNote(long technicianId, long repairId, String content) {
        String text = text(content, "Treść notatki", MAX_TEXT_LENGTH);
        return transactions.inTransaction(() -> {
            Repair repair = findInProgressBy(technicianId, repairId);
            RepairComment note = comments.insert(RepairComment.of(repairId, technicianId, RepairCommentKind.MESSAGE, text));
            touch(repair);
            events.emit(EventType.REPAIR_COMMENT_ADDED, repair);
            return views.note(note);
        });
    }

    /**
     * Końcowe rozliczenie: zapisuje pozycje kosztów i dopisuje do historii notatkę z ich zestawieniem.
     * Rozliczenie dodaje się raz, później nie można go zmienić.
     */
    public RepairView settle(long technicianId, long repairId, List<CostItemRequest> items) {
        List<CostItemRequest> validItems = costItems(items);
        return transactions.inTransaction(() -> {
            Repair repair = findInProgressBy(technicianId, repairId);
            if (costItems.existsForRepair(repairId)) {
                throw new RepairConflictException("Zgłoszenie ma już rozliczenie kosztów");
            }
            List<RepairCostItem> saved = costItems.insertAll(validItems.stream()
                    .map(item -> RepairCostItem.of(repairId, item.name(), item.quantity(), item.unitPrice()))
                    .toList());
            comments.insert(RepairComment.of(repairId, technicianId, RepairCommentKind.QUOTE, summary(saved)));
            events.emit(EventType.REPAIR_QUOTE_ADDED, repair);
            return views.of(touch(repair));
        });
    }

    private Repair find(long repairId) {
        return repairs.findById(repairId).orElseThrow(RepairNotFoundException::new);
    }

    private Repair findInProgressBy(long technicianId, long repairId) {
        Repair repair = find(repairId);
        if (!repair.isAssignedTo(technicianId)) {
            throw new RepairAccessDeniedException();
        }
        if (!repair.status().isInProgress()) {
            throw new RepairConflictException("Notatki i rozliczenie można dodać tylko do zgłoszenia w realizacji");
        }
        return repair;
    }

    private Repair touch(Repair repair) {
        Repair touched = repair.touched();
        if (!repairs.updateFrom(repair, touched)) {
            throw concurrentChange();
        }
        return touched;
    }

    private static String summary(List<RepairCostItem> items) {
        String lines = items.stream()
                .map(item -> "- " + item.name() + ": " + item.quantity() + " szt. × " + money(item.unitPrice())
                        + " = " + money(item.total()))
                .collect(Collectors.joining("\n"));
        BigDecimal total = items.stream().map(RepairCostItem::total).reduce(BigDecimal.ZERO, BigDecimal::add);
        return "Końcowe rozliczenie naprawy:\n\n" + lines + "\n\nCałkowity koszt: " + money(total);
    }

    private static String money(BigDecimal amount) {
        return amount.setScale(2, RoundingMode.HALF_UP).toPlainString() + " zł";
    }

    private static RepairConflictException claimConflict(Repair current, long technicianId) {
        if (current.isAssignedTo(technicianId)) {
            return new RepairConflictException("To zgłoszenie już prowadzisz");
        }
        if (current.technicianId() != null) {
            return new RepairConflictException("Zgłoszenie przejął już inny technik");
        }
        return new RepairConflictException("Zgłoszenie nie czeka już na przejęcie");
    }

    private static RepairConflictException concurrentChange() {
        return new RepairConflictException("Zgłoszenie zmieniło się w międzyczasie. Odśwież widok");
    }
}
