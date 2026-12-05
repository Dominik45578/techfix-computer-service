package pk.wieik.ti.service;

import pk.wieik.ti.model.EventType;
import pk.wieik.ti.model.User;
import pk.wieik.ti.repository.DataAccessException;
import pk.wieik.ti.repository.TransactionRunner;
import pk.wieik.ti.repository.UserRepository;

import java.time.LocalDate;

import static pk.wieik.ti.service.UserValidation.*;

public class ProfileService {
    private final UserRepository users;
    private final EventEmitter events;
    private final TransactionRunner transactions;

    public ProfileService(UserRepository users, EventEmitter events, TransactionRunner transactions) {
        this.users = users;
        this.events = events;
        this.transactions = transactions;
    }

    public User get(long userId) {
        return users.findById(userId).orElseThrow(UserNotFoundException::new);
    }

    public User update(long userId, String firstName, String lastName, String email,
                       String phoneNumber, LocalDate dateOfBirth) {
        User current = get(userId);
        String normalizedEmail = normalizeEmail(email);
        boolean emailChanged = !normalizedEmail.equalsIgnoreCase(current.email());
        if (emailChanged && users.existsByEmail(normalizedEmail)) {
            throw new EmailAlreadyRegisteredException();
        }
        User updated = current.withProfile(
                normalizedEmail,
                normalizeName(firstName, "Imię"),
                normalizeName(lastName, "Nazwisko"),
                normalizePhone(phoneNumber),
                dateOfBirth == null ? current.dateOfBirth() : validateDateOfBirth(dateOfBirth));
        try {
            transactions.runInTransaction(() -> {
                if (!users.update(updated)) {
                    throw new UserNotFoundException();
                }
                events.emit(EventType.PROFILE_UPDATED, userId);
            });
        } catch (DataAccessException ex) {
            if (emailChanged && users.existsByEmail(normalizedEmail)) {
                throw new EmailAlreadyRegisteredException(ex);
            }
            throw ex;
        }
        return updated;
    }
}
