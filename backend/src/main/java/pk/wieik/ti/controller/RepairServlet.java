package pk.wieik.ti.controller;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import pk.wieik.ti.controller.dto.CreateRepairRequest;
import pk.wieik.ti.controller.dto.RepairDetailsResponse;
import pk.wieik.ti.controller.dto.RepairResponse;
import pk.wieik.ti.model.Repair;

import java.io.IOException;
import java.util.List;

/**
 * Zlecenia naprawy zalogowanego klienta. Widzi tylko swoje.
 * <pre>
 * GET  /api/me/repair-requests        lista moich zleceń
 * GET  /api/me/repair-requests/{id}   szczegóły z komentarzami serwisu
 * POST /api/me/repair-requests        nowe zgłoszenie
 * </pre>
 */
@WebServlet({"/api/me/repair-requests", "/api/me/repair-requests/*"})
public class RepairServlet extends JsonServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        List<String> path = pathSegments(request);
        switch (path.size()) {
            case 0 -> listMine(request, response);
            case 1 -> getMine(request, response, pathId(path.get(0)));
            default -> throw ApiException.notFound();
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (!pathSegments(request).isEmpty()) {
            throw ApiException.notFound();
        }
        submit(request, response);
    }

    private void listMine(HttpServletRequest request, HttpServletResponse response) throws IOException {
        List<Repair> repairs = app().repairs().findForClient(currentUser(request).id());
        sendJson(response, HttpServletResponse.SC_OK, RepairResponse.fromAll(repairs));
    }

    private void getMine(HttpServletRequest request, HttpServletResponse response, long repairId)
            throws IOException {
        long userId = currentUser(request).id();
        sendJson(response, HttpServletResponse.SC_OK,
                RepairDetailsResponse.from(app().repairs().getForClient(userId, repairId)));
    }

    private void submit(HttpServletRequest request, HttpServletResponse response) throws IOException {
        long userId = currentUser(request).id();
        CreateRepairRequest body = readJson(request, CreateRepairRequest.class);
        Repair repair = app().repairs().submit(userId,
                body.deviceCategoryId(), body.deviceName(), body.problemDescription());
        sendJson(response, HttpServletResponse.SC_CREATED, RepairResponse.from(repair));
    }
}
