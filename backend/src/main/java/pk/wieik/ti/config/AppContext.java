package pk.wieik.ti.config;

import jakarta.servlet.ServletContext;
import pk.wieik.ti.repository.DeviceCategoryRepository;
import pk.wieik.ti.repository.PurchaseRepository;
import pk.wieik.ti.repository.ReservationRepository;
import pk.wieik.ti.repository.ServiceKindRepository;
import pk.wieik.ti.repository.TransactionRunner;
import pk.wieik.ti.repository.UserRepository;
import pk.wieik.ti.repository.jdbc.JdbcRepositories;
import pk.wieik.ti.security.token.AccessTokenService;
import pk.wieik.ti.security.token.JwtCodec;
import pk.wieik.ti.security.token.RefreshTokenService;
import pk.wieik.ti.service.AuthService;
import pk.wieik.ti.service.CatalogService;
import pk.wieik.ti.service.ImageStorage;
import pk.wieik.ti.service.ProfileService;
import pk.wieik.ti.service.RepairService;
import tools.jackson.databind.json.JsonMapper;

import java.nio.file.Path;

public record AppContext(JsonMapper json,
                         AuthService auth,
                         ProfileService profiles,
                         RepairService repairs,
                         CatalogService catalog,
                         ImageStorage images,
                         AccessTokenService accessTokens,
                         RefreshTokenService refreshTokens,
                         TransactionRunner transactions,
                         UserRepository users,
                         DeviceCategoryRepository deviceCategories,
                         ServiceKindRepository serviceKinds,
                         PurchaseRepository purchases,
                         ReservationRepository reservations) {
    private static final String ATTRIBUTE = AppContext.class.getName();

    static AppContext create(JdbcRepositories repositories, byte[] jwtSecret, Path uploadsDirectory) {
        JwtCodec jwt = new JwtCodec(jwtSecret);
        ImageStorage images = new ImageStorage(uploadsDirectory);
        return new AppContext(
                JacksonConfig.jsonMapper(),
                new AuthService(repositories.users()),
                new ProfileService(repositories.users()),
                new RepairService(repositories.repairs(), repositories.repairComments(),
                        repositories.deviceCategories(), repositories.transactions()),
                new CatalogService(repositories.catalog(), repositories.serviceKinds(),
                        repositories.deviceCategories(), images, repositories.transactions()),
                images,
                new AccessTokenService(jwt),
                new RefreshTokenService(repositories.refreshTokens(), repositories.transactions()),
                repositories.transactions(),
                repositories.users(),
                repositories.deviceCategories(),
                repositories.serviceKinds(),
                repositories.purchases(),
                repositories.reservations());
    }

    public static AppContext from(ServletContext servletContext) {
        Object context = servletContext.getAttribute(ATTRIBUTE);
        if (context == null) {
            throw new IllegalStateException("AppContext nie został zainicjalizowany przez AppListener");
        }
        return (AppContext) context;
    }

    void register(ServletContext servletContext) {
        servletContext.setAttribute(ATTRIBUTE, this);
    }
}
