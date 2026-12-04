package pk.wieik.ti.controller.dto;

import pk.wieik.ti.model.UserRole;
import pk.wieik.ti.security.token.IssuedToken;

public record TokenResponse(String accessToken, String tokenType, long expiresIn, String role) {
    private static final String BEARER = "Bearer";

    public static TokenResponse bearer(IssuedToken accessToken, UserRole role) {
        return new TokenResponse(accessToken.value(), BEARER, accessToken.lifetime().toSeconds(),
                ApiNames.role(role));
    }
}
