package pk.wieik.ti.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import pk.wieik.ti.controller.dto.ServiceRequest;
import pk.wieik.ti.controller.dto.ServiceResponse;
import pk.wieik.ti.model.CatalogItem;
import pk.wieik.ti.service.ImageUpload;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

@WebServlet({"/api/admin/services", "/api/admin/services/*", "/api/admin/service-categories"})
@MultipartConfig(maxFileSize = AdminCatalogServlet.MAX_IMAGE_BYTES,
        maxRequestSize = AdminCatalogServlet.MAX_IMAGE_BYTES + 64 * 1024)
public class AdminCatalogServlet extends JsonServlet {
    static final long MAX_IMAGE_BYTES = 5L * 1024 * 1024;
    private static final String CATEGORIES_PATH = "/api/admin/service-categories";
    private static final String SERVICE_PART = "service";
    private static final String IMAGE_PART = "image";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (CATEGORIES_PATH.equals(request.getServletPath())) {
            sendJson(response, HttpServletResponse.SC_OK, app().catalog().allCategories());
            return;
        }
        List<String> path = pathSegments(request);
        switch (path.size()) {
            case 0 -> sendJson(response, HttpServletResponse.SC_OK,
                    ServiceResponse.fromAll(app().catalog().findAll()));
            case 1 -> sendJson(response, HttpServletResponse.SC_OK,
                    ServiceResponse.from(app().catalog().get(pathId(path.get(0)))));
            default -> throw ApiException.notFound();
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (CATEGORIES_PATH.equals(request.getServletPath()) || !pathSegments(request).isEmpty()) {
            throw ApiException.notFound();
        }
        ServiceForm form = readForm(request);
        CatalogItem created = app().catalog().create(form.body().toItem(), form.image());
        sendJson(response, HttpServletResponse.SC_CREATED, ServiceResponse.from(created));
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws IOException {
        List<String> path = pathSegments(request);
        if (CATEGORIES_PATH.equals(request.getServletPath()) || path.size() != 1) {
            throw ApiException.notFound();
        }
        long id = pathId(path.get(0));
        ServiceForm form = readForm(request);
        CatalogItem updated = app().catalog().update(id, form.body().toItem(), form.image());
        sendJson(response, HttpServletResponse.SC_OK, ServiceResponse.from(updated));
    }

    private ServiceForm readForm(HttpServletRequest request) throws IOException {
        String contentType = request.getContentType();
        if (contentType == null || !contentType.toLowerCase(Locale.ROOT).startsWith("multipart/form-data")) {
            return new ServiceForm(readJson(request, ServiceRequest.class), null);
        }
        try {
            Part service = request.getPart(SERVICE_PART);
            if (service == null) {
                throw ApiException.badRequest("Brak części „" + SERVICE_PART + "” z danymi usługi");
            }
            ServiceRequest body = readJson(service.getInputStream(), ServiceRequest.class);
            Part image = request.getPart(IMAGE_PART);
            ImageUpload upload = image == null || image.getSize() == 0
                    ? null
                    : new ImageUpload(image.getInputStream(), image.getContentType());
            return new ServiceForm(body, upload);
        } catch (IllegalStateException ex) {
            throw new ApiException(HttpServletResponse.SC_REQUEST_ENTITY_TOO_LARGE,
                    "Zdjęcie może mieć najwyżej " + MAX_IMAGE_BYTES / (1024 * 1024) + " MB");
        } catch (ServletException | IOException ex) {
            throw ApiException.badRequest("Niepoprawne dane formularza multipart");
        }
    }

    private record ServiceForm(ServiceRequest body, ImageUpload image) {
    }
}
