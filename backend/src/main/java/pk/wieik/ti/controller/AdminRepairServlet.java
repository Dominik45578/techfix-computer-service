package pk.wieik.ti.controller;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import pk.wieik.ti.controller.dto.AddRepairNoteRequest;
import pk.wieik.ti.controller.dto.ApiNames;
import pk.wieik.ti.controller.dto.ChangeRepairStatusRequest;
import pk.wieik.ti.controller.dto.SettleRepairRequest;
import pk.wieik.ti.controller.dto.TicketNoteResponse;
import pk.wieik.ti.controller.dto.TicketResponse;
import pk.wieik.ti.repository.RepairFilter;
import pk.wieik.ti.service.TechnicianRepairService;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

/**
 * Panel serwisu. Zalogowany admin występuje jako technik.
 * <pre>
 *   GET  /api/admin/repair-requests                  ?view=all|available|mine|history, status, serviceId, dateFrom, dateTo
 *   GET  /api/admin/repair-requests/{id}             szczegóły z notatkami
 *   POST /api/admin/repair-requests/{id}/claim       przejęcie zgłoszenia z kolejki
 *   PUT  /api/admin/repair-requests/{id}/status      zmiana statusu
 *   POST /api/admin/repair-requests/{id}/notes       notatka serwisanta
 *   POST /api/admin/repair-requests/{id}/settlement  końcowe rozliczenie kosztów
 * </pre>
 */
@WebServlet({"/api/admin/repair-requests", "/api/admin/repair-requests/*"})
public class AdminRepairServlet extends JsonServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        List<String> path = pathSegments(request);
        switch (path.size()) {
            case 0 -> list(request, response);
            case 1 -> get(response, pathId(path.get(0)));
            default -> throw ApiException.notFound();
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        List<String> path = pathSegments(request);
        if (path.size() != 2) {
            throw ApiException.notFound();
        }
        long repairId = pathId(path.get(0));
        switch (path.get(1)) {
            case "claim" -> claim(request, response, repairId);
            case "notes" -> addNote(request, response, repairId);
            case "settlement" -> settle(request, response, repairId);
            default -> throw ApiException.notFound();
        }
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws IOException {
        List<String> path = pathSegments(request);
        if (path.size() != 2 || !path.get(1).equals("status")) {
            throw ApiException.notFound();
        }
        changeStatus(request, response, pathId(path.get(0)));
    }

    private void list(HttpServletRequest request, HttpServletResponse response) throws IOException {
        sendJson(response, HttpServletResponse.SC_OK, TicketResponse.fromAll(repairs().search(filter(request))));
    }

    private void get(HttpServletResponse response, long repairId) throws IOException {
        sendJson(response, HttpServletResponse.SC_OK, TicketResponse.from(repairs().get(repairId)));
    }

    private void claim(HttpServletRequest request, HttpServletResponse response, long repairId) throws IOException {
        long technicianId = currentUser(request).id();
        sendJson(response, HttpServletResponse.SC_OK, TicketResponse.from(repairs().claim(technicianId, repairId)));
    }

    private void changeStatus(HttpServletRequest request, HttpServletResponse response, long repairId)
            throws IOException {
        long technicianId = currentUser(request).id();
        ChangeRepairStatusRequest body = readJson(request, ChangeRepairStatusRequest.class);
        sendJson(response, HttpServletResponse.SC_OK,
                TicketResponse.from(repairs().changeStatus(technicianId, repairId, body.toStatus())));
    }

    private void addNote(HttpServletRequest request, HttpServletResponse response, long repairId)
            throws IOException {
        long technicianId = currentUser(request).id();
        AddRepairNoteRequest body = readJson(request, AddRepairNoteRequest.class);
        sendJson(response, HttpServletResponse.SC_CREATED,
                TicketNoteResponse.from(repairs().addNote(technicianId, repairId, body.content())));
    }

    private void settle(HttpServletRequest request, HttpServletResponse response, long repairId)
            throws IOException {
        long technicianId = currentUser(request).id();
        SettleRepairRequest body = readJson(request, SettleRepairRequest.class);
        sendJson(response, HttpServletResponse.SC_CREATED,
                TicketResponse.from(repairs().settle(technicianId, repairId, body.toCostItemRequests())));
    }

    private RepairFilter filter(HttpServletRequest request) {
        long technicianId = currentUser(request).id();
        String view = request.getParameter("view");
        RepairFilter filter = switch (view == null || view.isBlank() ? "all" : view.trim()) {
            case "all" -> RepairFilter.any();
            case "available" -> RepairFilter.waitingForTechnician();
            case "mine" -> RepairFilter.inProgressBy(technicianId);
            case "history" -> RepairFilter.completedBy(technicianId);
            default -> throw ApiException.badRequest(
                    "Nieznany widok zgłoszeń. Dozwolone: [all, available, mine, history]");
        };
        String status = request.getParameter("status");
        if (status != null && !status.isBlank()) {
            filter = filter.withStatus(ApiNames.parseStatus(status));
        }
        Long serviceId = optionalLong(request, "serviceId");
        if (serviceId != null) {
            filter = filter.withService(serviceId);
        }
        LocalDate from = optionalDate(request, "dateFrom");
        LocalDate to = optionalDate(request, "dateTo");
        return filter.createdBetween(from, to);
    }

    private TechnicianRepairService repairs() {
        return app().technicianRepairs();
    }
}
