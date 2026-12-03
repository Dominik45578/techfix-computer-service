package pk.wieik.ti.controller;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import pk.wieik.ti.controller.dto.CreateRepairRequest;
import pk.wieik.ti.controller.dto.ReportResponse;

import java.io.IOException;
import java.util.List;

/**
 * Zgłoszenia zalogowanego klienta.
 * <pre>
 *   GET  /api/me/repair-requests              moje zgłoszenia, od najnowszych
 *   GET  /api/me/repair-requests/{id}         jedno zgłoszenie
 *   POST /api/me/repair-requests              nowe zgłoszenie z formularza usługi
 *   POST /api/me/repair-requests/{id}/cancel  rezygnacja, dopóki technik nie przejął zgłoszenia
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
        List<String> path = pathSegments(request);
        if (path.isEmpty()) {
            submit(request, response);
        } else if (path.size() == 2 && path.get(1).equals("cancel")) {
            cancel(request, response, pathId(path.get(0)));
        } else {
            throw ApiException.notFound();
        }
    }

    private void listMine(HttpServletRequest request, HttpServletResponse response) throws IOException {
        long userId = currentUser(request).id();
        sendJson(response, HttpServletResponse.SC_OK,
                ReportResponse.fromAll(app().clientRepairs().findMine(userId)));
    }

    private void getMine(HttpServletRequest request, HttpServletResponse response, long repairId)
            throws IOException {
        long userId = currentUser(request).id();
        sendJson(response, HttpServletResponse.SC_OK,
                ReportResponse.from(app().clientRepairs().getMine(userId, repairId)));
    }

    private void submit(HttpServletRequest request, HttpServletResponse response) throws IOException {
        long userId = currentUser(request).id();
        CreateRepairRequest body = readJson(request, CreateRepairRequest.class);
        sendJson(response, HttpServletResponse.SC_CREATED,
                ReportResponse.from(app().clientRepairs().submit(userId, body.toSubmissionRequest())));
    }

    private void cancel(HttpServletRequest request, HttpServletResponse response, long repairId)
            throws IOException {
        long userId = currentUser(request).id();
        sendJson(response, HttpServletResponse.SC_OK,
                ReportResponse.from(app().clientRepairs().cancel(userId, repairId)));
    }
}
