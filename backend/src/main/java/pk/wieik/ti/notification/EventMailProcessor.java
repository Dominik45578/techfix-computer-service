package pk.wieik.ti.notification;

import pk.wieik.ti.model.Event;
import pk.wieik.ti.model.EventType;
import pk.wieik.ti.model.Repair;
import pk.wieik.ti.model.User;
import pk.wieik.ti.repository.EventRepository;
import pk.wieik.ti.repository.RepairRepository;
import pk.wieik.ti.repository.UserRepository;
import pk.wieik.ti.security.token.PasswordResetTokenService;

import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Jeden przebieg schedulera: bierze zdarzenia czekające w bazie, wysyła po nich maile i je usuwa.
 * Wysyłka jest jednorazowa: zdarzenie znika także po nieudanej próbie, więc błąd SMTP kończy się
 * tylko wpisem w logu.
 */
final class EventMailProcessor implements Runnable {
    private static final Logger LOG = Logger.getLogger(EventMailProcessor.class.getName());
    private static final int BATCH_SIZE = 20;

    private final EventRepository events;
    private final UserRepository users;
    private final RepairRepository repairs;
    private final PasswordResetTokenService passwordResetTokens;
    private final Consumer<Email> sender;

    EventMailProcessor(EventRepository events, UserRepository users, RepairRepository repairs,
                       PasswordResetTokenService passwordResetTokens, SmtpMailSender sender) {
        this(events, users, repairs, passwordResetTokens, sender::send);
    }

    EventMailProcessor(EventRepository events, UserRepository users, RepairRepository repairs,
                       PasswordResetTokenService passwordResetTokens, Consumer<Email> sender) {
        this.events = events;
        this.users = users;
        this.repairs = repairs;
        this.passwordResetTokens = passwordResetTokens;
        this.sender = sender;
    }

    @Override
    public void run() {
        // Wyjątek wypuszczony z run() po cichu zatrzymałby scheduler na zawsze.
        try {
            for (Event event : events.findOldest(BATCH_SIZE)) {
                process(event);
            }
        } catch (RuntimeException ex) {
            LOG.log(Level.WARNING, "Przebieg wysyłki powiadomień nie powiódł się", ex);
        }
    }

    private void process(Event event) {
        try {
            email(event).ifPresent(sender);
        } catch (RuntimeException ex) {
            LOG.log(Level.WARNING, "Nie wysłano powiadomienia dla zdarzenia " + event.id(), ex);
        } finally {
            events.deleteById(event.id());
        }
    }

    private Optional<Email> email(Event event) {
        if (isOutdatedStatusChange(event) || isOutdatedPasswordReset(event)) {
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
            case PASSWORD_RESET_REQUESTED -> Optional.of(
                    EmailTemplates.passwordReset(user, passwordResetTokens.issue(user.id())));
            case REPAIR_STATUS_CHANGED -> repair(event, repair -> EmailTemplates.repairStatus(user, repair));
            case REPAIR_COMMENT_ADDED -> repair(event, repair -> EmailTemplates.repairComment(user, repair));
            case REPAIR_QUOTE_ADDED -> repair(event, repair -> EmailTemplates.repairQuote(user, repair));
        };
    }

    /** Kilka szybkich zmian statusu daje jeden mail: wysyłamy tylko najnowszą, z aktualnym statusem. */
    private boolean isOutdatedStatusChange(Event event) {
        return event.type() == EventType.REPAIR_STATUS_CHANGED
                && event.referenceId() != null
                && events.existsNewer(EventType.REPAIR_STATUS_CHANGED, event.referenceId(), event.id());
    }

    private boolean isOutdatedPasswordReset(Event event) {
        return event.type() == EventType.PASSWORD_RESET_REQUESTED
                && events.existsNewerForUser(EventType.PASSWORD_RESET_REQUESTED, event.userId(), event.id());
    }

    private Optional<Email> repair(Event event, Function<Repair, Email> template) {
        if (event.referenceId() == null) {
            return Optional.empty();
        }
        return repairs.findById(event.referenceId()).map(template);
    }
}
