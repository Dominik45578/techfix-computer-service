package pk.wieik.ti.service;

import pk.wieik.ti.model.EventType;
import pk.wieik.ti.model.User;
import pk.wieik.ti.model.UserRole;
import pk.wieik.ti.repository.DataAccessException;
import pk.wieik.ti.repository.TransactionRunner;
import pk.wieik.ti.repository.UserRepository;

import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

import static pk.wieik.ti.service.UserValidation.*;

public class AuthService {
    private static final String UNKNOWN_USER_HASH = PasswordUtil.hashPassword(UUID.randomUUID().toString());

    private final UserRepository users;
    private final EventEmitter events;
    private final TransactionRunner transactions;

    public AuthService(UserRepository users, EventEmitter events, TransactionRunner transactions) {
        this.users = users;
        this.events = events;
        this.transactions = transactions;
    }

    public Optional<AuthenticatedUser> authenticate(String email, String password) {
        if (email == null || email.isBlank() || email.trim().length() > MAX_EMAIL_LENGTH
                || password == null || password.length() > MAX_PASSWORD_LENGTH) {
            return Optional.empty();
        }
        Optional<User> user = users.findByEmail(email.trim().toLowerCase(Locale.ROOT));
        if (user.isEmpty()) {
            // Ten sam koszt PBKDF2 co dla istniejącego konta: czas odpowiedzi nie zdradza, czy e-mail jest w bazie.
            PasswordUtil.verifyPassword(password, UNKNOWN_USER_HASH);
            return Optional.empty();
        }
        return user
                .filter(found -> PasswordUtil.verifyPassword(password, found.passwordHash()))
                .map(AuthenticatedUser::from);
    }

    public Optional<AuthenticatedUser> findUser(long userId) {
        return users.findById(userId).map(AuthenticatedUser::from);
    }

    public AuthenticatedUser registerClient(RegistrationRequest request) {
        return transactions.inTransaction(() -> {
            User user = register(request, UserRole.CLIENT);
            events.emit(EventType.USER_REGISTERED, user.id());
            return AuthenticatedUser.from(user);
        });
    }

    public boolean createFirstAdmin(String email, String password) {
        if (users.existsByEmail(normalizeEmail(email))) {
            return false;
        }
        register(new RegistrationRequest(email, password, "Administrator", "Systemu", null, null),
                UserRole.ADMIN);
        return true;
    }

    public AuthenticatedUser changePassword(long userId, String currentPassword, String newPassword) {
        User user = users.findById(userId).orElseThrow(UserNotFoundException::new);
        if (!PasswordUtil.verifyPassword(currentPassword, user.passwordHash())) {
            throw new IllegalArgumentException("Obecne hasło jest nieprawidłowe");
        }
        validatePassword(newPassword);
        if (newPassword.equals(currentPassword)) {
            throw new IllegalArgumentException("Nowe hasło musi różnić się od obecnego");
        }
        String newHash = PasswordUtil.hashPassword(newPassword);
        transactions.runInTransaction(() -> {
            if (!users.updatePassword(userId, newHash)) {
                throw new UserNotFoundException();
            }
            events.emit(EventType.PASSWORD_CHANGED, userId);
        });
        return AuthenticatedUser.from(user);
    }

    private User register(RegistrationRequest request, UserRole role) {
        String email = normalizeEmail(request.email());
        validatePassword(request.password());
        String firstName = normalizeName(request.firstName(), "Imię");
        String lastName = normalizeName(request.lastName(), "Nazwisko");
        String phoneNumber = normalizePhone(request.phoneNumber());
        validateDateOfBirth(request.dateOfBirth());

        if (users.existsByEmail(email)) {
            throw new EmailAlreadyRegisteredException();
        }
        User user = User.of(email, PasswordUtil.hashPassword(request.password()),
                firstName, lastName, phoneNumber, request.dateOfBirth(), role);
        try {
            return users.insert(user);
        } catch (DataAccessException ex) {
            if (users.existsByEmail(email)) {
                throw new EmailAlreadyRegisteredException(ex);
            }
            throw ex;
        }
    }
}
