package pk.wieik.ti.controller;

import java.time.Instant;

public record ApiError(Instant timestamp, int status, String message, String path) {

    static ApiError of(int status, String message, String path) {
        return new ApiError(Instant.now(), status, message, path);
    }
}
