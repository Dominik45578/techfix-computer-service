package pk.wieik.ti.controller.dto;

import pk.wieik.ti.model.Repair;
import pk.wieik.ti.service.RepairView;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Zgłoszenie w zakładce „Moje zgłoszenia” klienta. Pola jak w {@code Reports.jsx}, plus usługa, zakres,
 * data zakończenia i koszt. Bez danych kontaktowych i notatek wewnętrznych serwisu.
 */
public record ReportResponse(long id, String title, String service, String scope, String device,
                             String description, LocalDate createdAt, String status, String technician,
                             LocalDate completedAt, BigDecimal totalCost) {

    public static ReportResponse from(RepairView view) {
        Repair repair = view.repair();
        String service = view.service() == null ? null : view.service().name();
        return new ReportResponse(
                repair.id(),
                repair.scope() != null ? repair.scope() : repair.deviceName(),
                service,
                repair.scope(),
                repair.deviceName(),
                repair.problemDescription(),
                repair.createdAt().toLocalDate(),
                ApiNames.status(repair.status()),
                view.technician() == null ? null : view.technician().fullName(),
                repair.completedAt() == null ? null : repair.completedAt().toLocalDate(),
                view.totalCost());
    }

    public static List<ReportResponse> fromAll(List<RepairView> views) {
        return views.stream().map(ReportResponse::from).toList();
    }
}
