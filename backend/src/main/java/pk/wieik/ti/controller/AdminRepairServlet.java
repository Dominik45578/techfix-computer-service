package pk.wieik.ti.controller;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import pk.wieik.ti.controller.dto.AddRepairCommentRequest;
import pk.wieik.ti.controller.dto.ChangeRepairStatusRequest;
import pk.wieik.ti.controller.dto.RepairCommentResponse;
import pk.wieik.ti.controller.dto.RepairDetailsResponse;
import pk.wieik.ti.controller.dto.RepairResponse;
import pk.wieik.ti.model.Repair;
import pk.wieik.ti.model.RepairComment;
import pk.wieik.ti.model.RepairStatus;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

@WebServlet({"/api/admin/repair-requests", "/api/admin/repair-requests/*"})
public class AdminRepairServlet extends JsonServlet {
    private static final String STATUS_PARAM = "status";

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
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws IOException {
        List<String> path = pathSegments(request);
        if (path.size() != 2 || !path.get(1).equals("status")) {
            throw ApiException.notFound();
        }
        changeStatus(request, response, pathId(path.get(0)));
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        List<String> path = pathSegments(request);
        if (path.size() != 2 || !path.get(1).equals("comments")) {
            throw ApiException.notFound();
        }
        addComment(request, response, pathId(path.get(0)));
    }

    private void list(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String status = request.getParameter(STATUS_PARAM);
        List<Repair> repairs = status == null || status.isBlank()
                ? app().repairs().findAll()
                : app().repairs().findByStatus(parseStatus(status));
        sendJson(response, HttpServletResponse.SC_OK, RepairResponse.fromAll(repairs));
    }

    private void get(HttpServletResponse response, long repairId) throws IOException {
        sendJson(response, HttpServletResponse.SC_OK, RepairDetailsResponse.from(app().repairs().get(repairId)));
    }

    private void changeStatus(HttpServletRequest request, HttpServletResponse response, long repairId)
            throws IOException {
        ChangeRepairStatusRequest body = readJson(request, ChangeRepairStatusRequest.class);
        Repair repair = app().repairs().changeStatus(repairId, body.status());
        sendJson(response, HttpServletResponse.SC_OK, RepairResponse.from(repair));
    }

    private void addComment(HttpServletRequest request, HttpServletResponse response, long repairId)
            throws IOException {
        long authorId = currentUser(request).id();
        AddRepairCommentRequest body = readJson(request, AddRepairCommentRequest.class);
        RepairComment comment = app().repairs().addComment(repairId, authorId, body.kind(), body.content());
        sendJson(response, HttpServletResponse.SC_CREATED, RepairCommentResponse.from(comment));
    }

    private static RepairStatus parseStatus(String value) {
        try {
            return RepairStatus.valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw ApiException.badRequest("Nieznany status naprawy. Dozwolone: "
                    + Arrays.toString(RepairStatus.values()));
        }
    }
}
