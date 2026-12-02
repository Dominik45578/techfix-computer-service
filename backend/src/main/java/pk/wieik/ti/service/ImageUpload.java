package pk.wieik.ti.service;

import java.io.InputStream;

public record ImageUpload(InputStream content, String contentType) {
}
