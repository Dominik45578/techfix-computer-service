package pk.wieik.ti.service;

import pk.wieik.ti.model.CatalogItem;
import pk.wieik.ti.model.Repair;
import pk.wieik.ti.model.RepairComment;
import pk.wieik.ti.model.RepairCostItem;
import pk.wieik.ti.model.User;
import pk.wieik.ti.repository.CatalogRepository;
import pk.wieik.ti.repository.RepairCommentRepository;
import pk.wieik.ti.repository.RepairCostItemRepository;
import pk.wieik.ti.repository.UserRepository;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Składa {@link RepairView} z danych kilku tabel. Ładuje je wsadowo: stała liczba zapytań
 * niezależnie od liczby zgłoszeń, więc lista nie generuje zapytania na każdy wiersz.
 */
public final class RepairViews {
    private final RepairCommentRepository comments;
    private final RepairCostItemRepository costItems;
    private final UserRepository users;
    private final CatalogRepository catalog;

    public RepairViews(RepairCommentRepository comments, RepairCostItemRepository costItems,
                       UserRepository users, CatalogRepository catalog) {
        this.comments = comments;
        this.costItems = costItems;
        this.users = users;
        this.catalog = catalog;
    }

    RepairView of(Repair repair) {
        return of(List.of(repair)).get(0);
    }

    List<RepairView> of(List<Repair> repairs) {
        if (repairs.isEmpty()) {
            return List.of();
        }
        List<Long> repairIds = repairs.stream().map(Repair::id).toList();
        List<RepairComment> allComments = comments.findByRepairIds(repairIds);

        Set<Long> userIds = new HashSet<>();
        Set<Long> serviceIds = new HashSet<>();
        for (Repair repair : repairs) {
            userIds.add(repair.userId());
            if (repair.technicianId() != null) {
                userIds.add(repair.technicianId());
            }
            if (repair.serviceId() != null) {
                serviceIds.add(repair.serviceId());
            }
        }
        allComments.stream().map(RepairComment::authorId).filter(Objects::nonNull).forEach(userIds::add);

        Map<Long, User> usersById = index(users.findByIds(userIds), User::id);
        Map<Long, CatalogItem> servicesById = index(catalog.findAllByIds(serviceIds), CatalogItem::id);
        Map<Long, List<RepairComment>> commentsByRepair = allComments.stream()
                .collect(Collectors.groupingBy(RepairComment::repairId));
        Map<Long, List<RepairCostItem>> costsByRepair = costItems.findByRepairIds(repairIds).stream()
                .collect(Collectors.groupingBy(RepairCostItem::repairId));

        return repairs.stream().map(repair -> new RepairView(
                repair,
                usersById.get(repair.userId()),
                repair.technicianId() == null ? null : usersById.get(repair.technicianId()),
                repair.serviceId() == null ? null : servicesById.get(repair.serviceId()),
                commentsByRepair.getOrDefault(repair.id(), List.of()).stream()
                        .map(comment -> note(comment, usersById))
                        .toList(),
                costsByRepair.getOrDefault(repair.id(), List.of()))).toList();
    }

    RepairNote note(RepairComment comment) {
        String author = comment.authorId() == null ? null
                : users.findById(comment.authorId()).map(User::fullName).orElse(null);
        return new RepairNote(comment, author);
    }

    private static RepairNote note(RepairComment comment, Map<Long, User> usersById) {
        User author = comment.authorId() == null ? null : usersById.get(comment.authorId());
        return new RepairNote(comment, author == null ? null : author.fullName());
    }

    private static <T> Map<Long, T> index(List<T> items, Function<T, Long> id) {
        return items.stream().collect(Collectors.toMap(id, Function.identity()));
    }
}
