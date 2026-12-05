package pk.wieik.ti.notification;

import pk.wieik.ti.model.Event;
import pk.wieik.ti.model.EventType;
import pk.wieik.ti.model.Repair;
import pk.wieik.ti.model.User;
import pk.wieik.ti.repository.EventRepository;
import pk.wieik.ti.repository.RepairRepository;
import pk.wieik.ti.repository.UserRepository;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.function.Function;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Jeden przebieg schedulera: bierze zdarzenia czekające w bazie i wysyła po nich maile.
 * Wysyłka jest jednorazowa: zdarzenie jest oznaczane jako przetworzone przed wysłaniem,
 * więc błąd SMTP kończy się tylko wpisem w logu, a mail nie idzie drugi raz.
 */
final class EventMailProcessor implements Runnable {
    private static final Logger LOG = Logger.getLogger(EventMailProcessor.class.getName());
    private static final int BATCH_SIZE = 20;

    private final EventRepository events;
    private final UserRepository users;
    private final RepairRepository repairs;
    private final SmtpMailSender sender;

    EventMailProcessor(EventRepository events, UserRepository users, RepairRepository repairs,
                       SmtpMailSender sender) {
        this.events = events;
        this.users = users;
        this.repairs = repairs;
        this.sender = sender;
    }

    @Override
    public void run() {
        // Wyjątek wypuszczony z run() po cichu zatrzymałby scheduler na zawsze.
        try {
            for (Event event : events.findPending(BATCH_SIZE)) {
                process(event);
            }
        } catch (RuntimeException ex) {
            LOG.log(Level.WARNING, "Przebieg wysyłki powiadomień nie powiódł się", ex);
        }
    }

    private void process(Event event) {
        if (!events.update(event.processed(LocalDateTime.now(ZoneOffset.UTC)))) {
            return;
        }
        try {
            email(event).ifPresent(sender::send);
        } catch (RuntimeException ex) {
            LOG.log(Level.WARNING, "Nie wysłano powiadomienia dla zdarzenia " + event.id(), ex);
        }
    }

    private Optional<Email> email(Event event) {
        if (isOutdatedStatusChange(event)) {
            return Optional.empty();
        }
        Optional<User> found = users.findById(event.userId());
        if (found.isEmpty()) {
            return Optional.empty();
        }
        User user = found.get();
        return switch (event.type()) {
            case USER_REGISTERED -> Optional.of(EmailTemplates.welcome(user));
            case PASSWORD_CHANGED -> Optional.of(EmailTemplates.passwordChanged(user));
            case PROFILE_UPDATED -> Optional.of(EmailTemplates.profileUpdated(user));
            // Reset hasła jeszcze nie istnieje: mail musi nieść token, który wygeneruje dopiero ta wysyłka.
            case PASSWORD_RESET_REQUESTED -> Optional.empty();
            case REPAIR_STATUS_CHANGED -> repair(event, repair -> EmailTemplates.repairStatus(user, repair));
            case REPAIR_COMMENT_ADDED -> repair(event, repair -> EmailTemplates.repairComment(user, repair));
            case REPAIR_QUOTE_ADDED -> repair(event, repair -> EmailTemplates.repairQuote(user, repair));
        };
    }

    /** Kilka szybkich zmian statusu daje jeden mail: wysyłamy tylko najnowszą, z aktualnym statusem. */
    private boolean isOutdatedStatusChange(Event event) {
        return event.type() == EventType.REPAIR_STATUS_CHANGED
                && event.referenceId() != null
                && events.existsNewerPending(EventType.REPAIR_STATUS_CHANGED, event.referenceId(), event.id());
    }

    private Optional<Email> repair(Event event, Function<Repair, Email> template) {
        if (event.referenceId() == null) {
            return Optional.empty();
        }
        return repairs.findById(event.referenceId()).map(template);
    }
}
