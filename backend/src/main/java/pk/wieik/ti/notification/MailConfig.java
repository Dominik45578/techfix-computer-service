package pk.wieik.ti.notification;

import java.util.Optional;

/** Ustawienia serwera SMTP ze zmiennych środowiskowych. */
record MailConfig(String host, int port, boolean startTls, String username, String password, String from) {
    private static final int DEFAULT_PORT = 587;
    private static final String DEFAULT_FROM = "TechFix <no-reply@techfix.local>";

    /** Pusty, gdy nie ustawiono SMTP_HOST: powiadomienia są wtedy wyłączone. */
    static Optional<MailConfig> fromEnvironment() {
        String host = env("SMTP_HOST");
        if (host == null) {
            return Optional.empty();
        }
        String username = env("SMTP_USERNAME");
        String password = env("SMTP_PASSWORD");
        if ((username == null) != (password == null)) {
            throw new IllegalStateException("Ustaw oba parametry SMTP_USERNAME i SMTP_PASSWORD albo żaden");
        }
        String port = env("SMTP_PORT");
        String from = env("MAIL_FROM");
        return Optional.of(new MailConfig(
                host,
                port == null ? DEFAULT_PORT : parsePort(port),
                "true".equalsIgnoreCase(env("SMTP_STARTTLS")),
                username,
                password,
                from == null ? DEFAULT_FROM : from));
    }

    private static int parsePort(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException ex) {
            throw new IllegalStateException("SMTP_PORT musi być liczbą, jest: " + value, ex);
        }
    }

    private static String env(String name) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? null : value.trim();
    }
}
