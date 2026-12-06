package pk.wieik.ti.config;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import pk.wieik.ti.notification.EventMailScheduler;
import pk.wieik.ti.repository.jdbc.JdbcRepositories;

import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Collections;

@WebListener
public class AppListener implements ServletContextListener {
    private Database database;
    private EventMailScheduler mailScheduler;

    @Override
    public void contextInitialized(ServletContextEvent event) {
        ServletContext servletContext = event.getServletContext();
        try {
            database = Database.open(Database.defaultFile(), isEnabled("DANE_TESTOWE"));
            servletContext.log("SQLite: " + database.file());
            System.out.println("SQLite: " + database.file());

            JdbcRepositories repositories = new JdbcRepositories(database.dataSource());
            AppContext context = AppContext.create(repositories,
                    JwtSecret.fromEnvironment(servletContext),
                    database.file().getParent().resolve("uploads"));
            context.register(servletContext);
            createFirstAdminIfConfigured(context, servletContext);

            SecurityFilters.register(servletContext, context.accessTokens());
            startMailScheduler(repositories, context, servletContext);
        } catch (Exception e) {
            contextDestroyed(event);
            throw new IllegalStateException("Nie można zainicjalizować bazy SQLite", e);
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        // Najpierw scheduler: jego ostatni przebieg korzysta jeszcze z bazy.
        if (mailScheduler != null) {
            mailScheduler.close();
            mailScheduler = null;
        }
        if (database != null) {
            database.close();
            database = null;
        }
        deregisterJdbcDrivers(event.getServletContext());
    }

    private void startMailScheduler(JdbcRepositories repositories, AppContext context, ServletContext servletContext) {
        mailScheduler = EventMailScheduler.startIfConfigured(
                repositories.events(), repositories.users(), repositories.repairs(),
                context.passwordResetTokens()).orElse(null);
        String status = mailScheduler == null ? "wyłączone (brak SMTP_HOST)" : mailScheduler.description();
        servletContext.log("Powiadomienia e-mail: " + status);
        System.out.println("Powiadomienia e-mail: " + status);
    }

    private static void deregisterJdbcDrivers(ServletContext servletContext) {
        ClassLoader appClassLoader = AppListener.class.getClassLoader();
        for (Driver driver : Collections.list(DriverManager.getDrivers())) {
            if (driver.getClass().getClassLoader() != appClassLoader) {
                continue;
            }
            try {
                DriverManager.deregisterDriver(driver);
            } catch (SQLException ex) {
                servletContext.log("Nie można wyrejestrować sterownika " + driver.getClass().getName(), ex);
            }
        }
    }

    private static void createFirstAdminIfConfigured(AppContext context, ServletContext servletContext)
            throws Exception {
        String email = System.getenv("ADMIN_EMAIL");
        String password = System.getenv("ADMIN_PASSWORD");
        if ((email == null) != (password == null)) {
            throw new IllegalStateException("Ustaw oba parametry ADMIN_EMAIL i ADMIN_PASSWORD");
        }
        if (email != null && context.auth().createFirstAdmin(email, password)) {
            servletContext.log("Utworzono pierwsze konto administratora");
        }
    }

    private static boolean isEnabled(String envVariable) {
        return "true".equalsIgnoreCase(System.getenv(envVariable));
    }
}
