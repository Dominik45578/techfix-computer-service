package pk.wieik.ti.notification;

import pk.wieik.ti.repository.EventRepository;
import pk.wieik.ti.repository.RepairRepository;
import pk.wieik.ti.repository.UserRepository;
import pk.wieik.ti.security.token.PasswordResetTokenService;

import java.util.Optional;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Co kilka sekund wysyła maile po zdarzeniach z bazy. Startuje razem z aplikacją, więc zdarzenia
 * zapisane przed awarią lub restartem idą zaraz po ponownym uruchomieniu.
 */
public final class EventMailScheduler implements AutoCloseable {
    private static final long FIRST_RUN_SECONDS = 5;
    private static final long INTERVAL_SECONDS = 10;

    private final ScheduledExecutorService executor;
    private final String description;

    private EventMailScheduler(Runnable task, String description) {
        this.description = description;
        this.executor = Executors.newSingleThreadScheduledExecutor(runnable -> {
            Thread thread = new Thread(runnable, "event-mails");
            thread.setDaemon(true);
            return thread;
        });
        executor.scheduleWithFixedDelay(task, FIRST_RUN_SECONDS, INTERVAL_SECONDS, TimeUnit.SECONDS);
    }

    /** Pusty, gdy nie ustawiono SMTP_HOST: zdarzenia czekają wtedy w bazie. */
    public static Optional<EventMailScheduler> startIfConfigured(EventRepository events, UserRepository users,
                                                                 RepairRepository repairs,
                                                                 PasswordResetTokenService passwordResetTokens) {
        return MailConfig.fromEnvironment().map(config -> new EventMailScheduler(
                new EventMailProcessor(events, users, repairs, passwordResetTokens, new SmtpMailSender(config)),
                "SMTP " + config.host() + ":" + config.port()));
    }

    public String description() {
        return description;
    }

    @Override
    public void close() {
        executor.shutdown();
        try {
            if (!executor.awaitTermination(15, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException ex) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
