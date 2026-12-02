package pk.wieik.ti.controller;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import pk.wieik.ti.service.ImageStorage;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

@WebServlet("/api/images/*")
public class ImageServlet extends JsonServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        List<String> path = pathSegments(request);
        if (path.size() != 1) {
            throw ApiException.notFound();
        }
        Path file = app().images().find(path.get(0)).orElseThrow(ApiException::notFound);
        response.setContentType(ImageStorage.contentType(file));
        response.setContentLengthLong(Files.size(file));
        response.setHeader("Cache-Control", "public, max-age=31536000, immutable");
        response.setHeader("X-Content-Type-Options", "nosniff");
        Files.copy(file, response.getOutputStream());
    }
}
