package pk.wieik.ti.service;

import pk.wieik.ti.model.Repair;
import pk.wieik.ti.model.RepairComment;
import pk.wieik.ti.model.RepairCommentKind;
import pk.wieik.ti.model.RepairStatus;
import pk.wieik.ti.repository.DeviceCategoryRepository;
import pk.wieik.ti.repository.RepairCommentRepository;
import pk.wieik.ti.repository.RepairRepository;
import pk.wieik.ti.repository.TransactionRunner;

import java.util.List;

/**
 * Zlecenia naprawy: klient zgłasza i przegląda swoje, serwis (ADMIN) widzi wszystkie,
 * zmienia ich status i dopisuje wiadomości albo wyceny.
 */
public class RepairService {
    static final int MAX_DEVICE_NAME_LENGTH = 100;
    static final int MAX_TEXT_LENGTH = 2000;

    private final RepairRepository repairs;
    private final RepairCommentRepository comments;
    private final DeviceCategoryRepository deviceCategories;
    private final TransactionRunner transactions;

    public RepairService(RepairRepository repairs, RepairCommentRepository comments,
                         DeviceCategoryRepository deviceCategories, TransactionRunner transactions) {
        this.repairs = repairs;
        this.comments = comments;
        this.deviceCategories = deviceCategories;
        this.transactions = transactions;
    }

    public List<Repair> findForClient(long userId) {
        return repairs.findByUserId(userId);
    }

    public List<Repair> findAll() {
        return repairs.findAllNewestFirst();
    }

    public List<Repair> findByStatus(RepairStatus status) {
        return repairs.findByStatus(status);
    }

    /** Cudze zlecenie wygląda dla klienta tak samo jak nieistniejące, żeby nie zdradzać, że jest w bazie. */
    public RepairDetails getForClient(long userId, long repairId) {
        Repair repair = repairs.findById(repairId)
                .filter(found -> found.belongsTo(userId))
                .orElseThrow(RepairNotFoundException::new);
        return withComments(repair);
    }

    public RepairDetails get(long repairId) {
        return withComments(find(repairId));
    }

    public Repair submit(long userId, long deviceCategoryId, String deviceName, String problemDescription) {
        if (deviceCategories.findById(deviceCategoryId).isEmpty()) {
            throw new IllegalArgumentException("Nie ma takiej kategorii urządzenia");
        }
        Repair repair = Repair.of(userId, deviceCategoryId,
                normalizeText(deviceName, "Nazwa urządzenia", MAX_DEVICE_NAME_LENGTH),
                normalizeText(problemDescription, "Opis usterki", MAX_TEXT_LENGTH));
        return repairs.insert(repair);
    }

    /** Ustawienie tego samego statusu niczego nie zmienia. Zlecenia zakończonego albo anulowanego nie da się wznowić. */
    public Repair changeStatus(long repairId, RepairStatus newStatus) {
        return transactions.inTransaction(() -> {
            Repair repair = find(repairId);
            if (repair.status() == newStatus) {
                return repair;
            }
            if (repair.status().isFinal()) {
                throw new IllegalArgumentException("Zlecenie ma status " + repair.status()
                        + " i nie można go już zmienić");
            }
            Repair updated = repair.withStatus(newStatus);
            if (!repairs.update(updated)) {
                throw new RepairNotFoundException();
            }
            return updated;
        });
    }

    public RepairComment addComment(long repairId, long authorId, RepairCommentKind kind, String content) {
        String text = normalizeText(content, "Treść komentarza", MAX_TEXT_LENGTH);
        return transactions.inTransaction(() -> {
            find(repairId);
            return comments.insert(RepairComment.of(repairId, authorId, kind, text));
        });
    }

    private Repair find(long repairId) {
        return repairs.findById(repairId).orElseThrow(RepairNotFoundException::new);
    }

    private RepairDetails withComments(Repair repair) {
        return new RepairDetails(repair, comments.findByRepairId(repair.id()));
    }

    private static String normalizeText(String text, String label, int maxLength) {
        String value = text == null ? "" : text.trim();
        if (value.isEmpty()) {
            throw new IllegalArgumentException("Pole „" + label + "” nie może być puste");
        }
        if (value.length() > maxLength) {
            throw new IllegalArgumentException("Pole „" + label + "” może mieć najwyżej " + maxLength + " znaków");
        }
        return value;
    }
}
