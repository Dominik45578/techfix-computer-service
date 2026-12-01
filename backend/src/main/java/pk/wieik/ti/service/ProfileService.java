package pk.wieik.ti.service;

import pk.wieik.ti.model.User;
import pk.wieik.ti.repository.DataAccessException;
import pk.wieik.ti.repository.UserRepository;

import java.time.LocalDate;

import static pk.wieik.ti.service.UserValidation.*;

/** Dane profilu zalogowanego użytkownika. Rola i hasło zmieniają się gdzie indziej. */
public class ProfileService {
    private final UserRepository users;

    public ProfileService(UserRepository users) {
        this.users = users;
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
                validateDateOfBirth(dateOfBirth));
        try {
            if (!users.update(updated)) {
                throw new UserNotFoundException();
            }
        } catch (DataAccessException ex) {
            if (emailChanged && users.existsByEmail(normalizedEmail)) {
                throw new EmailAlreadyRegisteredException(ex);
            }
            throw ex;
        }
        return updated;
    }
}
