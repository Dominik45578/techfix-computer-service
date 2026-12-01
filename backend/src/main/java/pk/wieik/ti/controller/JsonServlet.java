package pk.wieik.ti.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import pk.wieik.ti.config.AppContext;
import pk.wieik.ti.controller.dto.TokenResponse;
import pk.wieik.ti.security.token.IssuedToken;
import pk.wieik.ti.service.AuthenticatedUser;
import pk.wieik.ti.service.EmailAlreadyRegisteredException;
import pk.wieik.ti.service.InvalidStatusTransitionException;
import pk.wieik.ti.service.ResourceNotFoundException;
import tools.jackson.core.JacksonException;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * Baza wszystkich kontrolerów REST.
 */
abstract class JsonServlet extends HttpServlet {
    private AppContext app;

    @Override
    public void init() throws ServletException {
        app = AppContext.from(getServletContext());
    }

    protected AppContext app() {
        return app;
    }

    @Override
    protected void service(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            super.service(request, response);
        } catch (ApiException ex) {
            sendErrorOrRethrow(request, response, ex.status(), ex);
        } catch (EmailAlreadyRegisteredException ex) {
            sendErrorOrRethrow(request, response, HttpServletResponse.SC_CONFLICT, ex);
        } catch (InvalidStatusTransitionException ex) {
            sendErrorOrRethrow(request, response, HttpServletResponse.SC_CONFLICT, ex);
        } catch (ResourceNotFoundException ex) {
            sendErrorOrRethrow(request, response, HttpServletResponse.SC_NOT_FOUND, ex);
        } catch (IllegalArgumentException ex) {
            sendErrorOrRethrow(request, response, HttpServletResponse.SC_BAD_REQUEST, ex);
        }
    }

    protected void sendJson(HttpServletResponse response, int status, Object body) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        app.json().writeValue(response.getOutputStream(), body);
    }

    protected void sendError(HttpServletResponse response, int status, String message, String path)
            throws IOException {
        sendJson(response, status, ApiError.of(status, message, path));
    }

    /**
     * Czyta treść żądania jako {@code type}. Niepoprawny JSON albo zła struktura daje 400.
     * Jeśli konstruktor rekordu odrzuci dane (np. {@code Checks.notBlank}), klient dostaje jego komunikat.
     */
    protected <T> T readJson(HttpServletRequest request, Class<T> type) throws IOException {
        try {
            return app.json().readValue(request.getInputStream(), type);
        } catch (JacksonException ex) {
            if (ex.getCause() instanceof IllegalArgumentException invalid) {
                throw ApiException.badRequest(invalid.getMessage());
            }
            throw ApiException.badRequest("Treść żądania nie jest poprawnym JSON-em albo ma złą strukturę");
        }
    }

    protected AuthenticatedUser currentUser(HttpServletRequest request) {
        if (request.getUserPrincipal() instanceof AuthenticatedUser user) {
            return user;
        }
        throw new ApiException(HttpServletResponse.SC_UNAUTHORIZED, "Wymagane uwierzytelnienie");
    }

    /** Access token w treści odpowiedzi, refresh token w ciasteczku HttpOnly. */
    protected void sendTokens(HttpServletRequest request, HttpServletResponse response,
                              AuthenticatedUser user, IssuedToken refreshToken) throws IOException {
        IssuedToken accessToken = app.accessTokens().issue(user);
        RefreshTokenCookie.write(request, response, refreshToken);
        response.setHeader("Cache-Control", "no-store");
        sendJson(response, HttpServletResponse.SC_OK, TokenResponse.bearer(accessToken));
    }

    protected static String endpoint(HttpServletRequest request) {
        String pathInfo = request.getPathInfo();
        return pathInfo == null || pathInfo.equals("/") ? "" : pathInfo;
    }

    protected static List<String> pathSegments(HttpServletRequest request) {
        String endpoint = endpoint(request);
        return endpoint.isEmpty() ? List.of() : List.of(endpoint.substring(1).split("/"));
    }

    protected static Long optionalLong(HttpServletRequest request, String name) {
        String value = request.getParameter(name);
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Long.valueOf(value.trim());
        } catch (NumberFormatException ex) {
            throw ApiException.badRequest("Parametr „" + name + "” musi być liczbą");
        }
    }

    protected static LocalDate optionalDate(HttpServletRequest request, String name) {
        String value = request.getParameter(name);
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(value.trim());
        } catch (DateTimeParseException ex) {
            throw ApiException.badRequest("Parametr „" + name + "” musi być datą w formacie RRRR-MM-DD");
        }
    }

    protected static long pathId(String segment) {
        try {
            long id = Long.parseLong(segment);
            if (id > 0) {
                return id;
            }
        } catch (NumberFormatException ignored) {
        }
        throw ApiException.notFound();
    }

    /** Gdy część odpowiedzi już poszła do klienta, nie da się podmienić jej na błąd. */
    private void sendErrorOrRethrow(HttpServletRequest request, HttpServletResponse response,
                                    int status, RuntimeException ex) throws IOException {
        if (response.isCommitted()) {
            throw ex;
        }
        response.resetBuffer();
        sendError(response, status, ex.getMessage(), request.getRequestURI());
    }
}
