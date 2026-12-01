package pk.wieik.ti.service;

public class UserNotFoundException extends ResourceNotFoundException {
    UserNotFoundException() {
        super("Nie znaleziono użytkownika");
    }
}
