package pk.wieik.ti.controller;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import pk.wieik.ti.controller.dto.DeviceCategoryResponse;
import pk.wieik.ti.model.CatalogItem;

import java.io.IOException;
import java.util.List;

@WebServlet({"/api/services", "/api/services/*", "/api/service-categories", "/api/device-categories"})
public class CatalogServlet extends JsonServlet {
    private static final String SERVICE_CATEGORIES_PATH = "/api/service-categories";
    private static final String DEVICE_CATEGORIES_PATH = "/api/device-categories";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        switch (request.getServletPath()) {
            case SERVICE_CATEGORIES_PATH -> {
                sendJson(response, HttpServletResponse.SC_OK, app().catalog().categories());
                return;
            }
            case DEVICE_CATEGORIES_PATH -> {
                sendJson(response, HttpServletResponse.SC_OK,
                        DeviceCategoryResponse.fromAll(app().catalog().deviceCategories()));
                return;
            }
            default -> { }
        }
        List<String> path = pathSegments(request);
        switch (path.size()) {
            case 0 -> list(request, response);
            case 1 -> get(response, pathId(path.get(0)));
            default -> throw ApiException.notFound();
        }
    }

    private void list(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String category = request.getParameter("category");
        List<CatalogItem> items = category == null || category.isBlank()
                ? app().catalog().findAll()
                : app().catalog().findByCategory(category);
        sendJson(response, HttpServletResponse.SC_OK, items);
    }

    private void get(HttpServletResponse response, long id) throws IOException {
        CatalogItem item = app().catalog().findById(id).orElseThrow(ApiException::notFound);
        sendJson(response, HttpServletResponse.SC_OK, item);
    }
}
