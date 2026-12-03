package pk.wieik.ti.controller.dto;

import pk.wieik.ti.model.Repair;
import pk.wieik.ti.service.RepairView;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record TicketResponse(long id, String device, String image, String service, String scope,
                             LocalDate createdAt, String status, Long technicianId, String technician,
                             LocalDate completedAt, TicketCustomerResponse customer, LocalDate updatedAt,
                             String userNote, List<TicketNoteResponse> technicianNotes, BigDecimal totalCost) {

    public static TicketResponse from(RepairView view) {
        Repair repair = view.repair();
        return new TicketResponse(
                repair.id(),
                repair.deviceName(),
                view.service() == null ? null : view.service().image(),
                view.service() == null ? null : view.service().name(),
                repair.scope(),
                repair.createdAt().toLocalDate(),
                ApiNames.status(repair.status()),
                repair.technicianId(),
                view.technician() == null ? null : view.technician().fullName(),
                repair.completedAt() == null ? null : repair.completedAt().toLocalDate(),
                TicketCustomerResponse.from(view.customer()),
                repair.updatedAt().toLocalDate(),
                repair.problemDescription(),
                view.notes().stream().map(TicketNoteResponse::from).toList(),
                view.totalCost());
    }

    public static List<TicketResponse> fromAll(List<RepairView> views) {
        return views.stream().map(TicketResponse::from).toList();
    }
}
