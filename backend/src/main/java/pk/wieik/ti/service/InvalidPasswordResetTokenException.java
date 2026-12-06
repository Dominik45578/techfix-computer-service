package pk.wieik.ti.service;

public class InvalidPasswordResetTokenException extends IllegalArgumentException {
    public InvalidPasswordResetTokenException() {
        super("Link do resetowania hasła jest nieprawidłowy lub wygasł");
    }
}
