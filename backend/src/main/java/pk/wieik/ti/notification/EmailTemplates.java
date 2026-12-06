package pk.wieik.ti.notification;

import pk.wieik.ti.model.Repair;
import pk.wieik.ti.model.RepairStatus;
import pk.wieik.ti.model.User;
import pk.wieik.ti.notification.Email.Action;
import pk.wieik.ti.notification.Email.Badge;
import pk.wieik.ti.notification.Email.RepairCard;
import pk.wieik.ti.security.token.IssuedToken;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

/** Treści powiadomień. Szczegóły (notatki, rozliczenie) klient widzi po zalogowaniu, w mailu ich nie ma. */
final class EmailTemplates {
    /** Klient widzi swoje konto i zgłoszenia w profilu. */
    private static final Action ACCOUNT = new Action("Przejdź do konta", "/account");
    private static final Action REPAIRS = new Action("Zobacz zgłoszenie", "/account");

    private EmailTemplates() {}

    static Email welcome(User user) {
        return account(user, "Witamy w TechFix", "Witamy w TechFix!", List.of(
                "Twoje konto w serwisie TechFix zostało założone.",
                "Po zalogowaniu możesz zgłosić sprzęt do naprawy i śledzić postęp prac."));
    }

    static Email passwordChanged(User user) {
        return account(user, "Hasło do konta zostało zmienione", "Hasło zostało zmienione", List.of(
                "Hasło do Twojego konta w TechFix zostało właśnie zmienione.",
                "Jeśli to nie Ty, jak najszybciej skontaktuj się z serwisem."));
    }

    static Email passwordReset(User user, IssuedToken token) {
        long minutes = token.lifetime().toMinutes();
        String path = "/reset-password?token=" + urlEncode(token.value())
                + "&email=" + urlEncode(user.email());
        return new Email(user.email(), user.firstName(),
                "Resetowanie hasła w TechFix",
                "Resetowanie hasła",
                List.of(
                        "Otrzymaliśmy prośbę o zresetowanie hasła do Twojego konta w serwisie TechFix.",
                        "Kliknij poniższy przycisk, aby ustawić nowe hasło. Link jest ważny przez " + minutes
                                + " minut i może zostać użyty tylko raz.",
                        "Jeśli ta prośba nie pochodzi od Ciebie, zignoruj tę wiadomość – Twoje obecne hasło pozostanie bez zmian."),
                null,
                new Action("Zresetuj hasło", path));
    }

    static Email profileUpdated(User user) {
        return account(user, "Dane konta zostały zmienione", "Dane konta zostały zmienione", List.of(
                "Dane Twojego konta w TechFix zostały zaktualizowane.",
                "Jeśli to nie Ty, skontaktuj się z serwisem."));
    }

    /** Szablon wynika z aktualnego statusu zgłoszenia; NEW oznacza świeżo złożone zgłoszenie. */
    static Email repairStatus(User user, Repair repair) {
        long id = repair.id();
        return switch (repair.status()) {
            case NEW -> repair(user, repair, "Przyjęliśmy zgłoszenie nr " + id, "Przyjęliśmy Twoje zgłoszenie",
                    "Dziękujemy za zgłoszenie. Damy znać, gdy technik zajmie się Twoim sprzętem.");
            case ACCEPTED -> repair(user, repair, "Zgłoszenie nr " + id + " trafiło do technika",
                    "Zgłoszenie trafiło do technika",
                    "Technik przyjął Twoje zgłoszenie do realizacji.");
            case IN_REPAIR -> repair(user, repair, "Zgłoszenie nr " + id + ": naprawa w toku", "Naprawa w toku",
                    "Twój sprzęt jest w trakcie naprawy.");
            case COMPLETED -> repair(user, repair, "Zgłoszenie nr " + id + ": naprawa zakończona",
                    "Naprawa zakończona",
                    "Naprawa została zakończona. Szczegóły i rozliczenie znajdziesz po zalogowaniu.");
            case CANCELLED -> repair(user, repair, "Zgłoszenie nr " + id + " zostało anulowane",
                    "Zgłoszenie zostało anulowane",
                    "Twoje zgłoszenie zostało anulowane.");
            case REJECTED -> repair(user, repair, "Zgłoszenie nr " + id + " zostało odrzucone",
                    "Zgłoszenie zostało odrzucone",
                    "Serwis odrzucił Twoje zgłoszenie. Szczegóły znajdziesz po zalogowaniu.");
        };
    }

    static Email repairComment(User user, Repair repair) {
        return repair(user, repair, "Nowa wiadomość w zgłoszeniu nr " + repair.id(), "Nowa wiadomość od serwisu",
                "Serwis dodał wiadomość do Twojego zgłoszenia. Zaloguj się, aby ją przeczytać.");
    }

    static Email repairQuote(User user, Repair repair) {
        return repair(user, repair, "Wycena naprawy w zgłoszeniu nr " + repair.id(), "Wycena naprawy",
                "Serwis dodał rozliczenie kosztów do Twojego zgłoszenia. Zaloguj się, aby zobaczyć szczegóły.");
    }

    private static Email account(User user, String subject, String heading, List<String> paragraphs) {
        return new Email(user.email(), user.firstName(), subject, heading, paragraphs, null, ACCOUNT);
    }

    private static Email repair(User user, Repair repair, String subject, String heading, String paragraph) {
        RepairCard card = new RepairCard(repair.id(), repair.deviceName(), badge(repair.status()));
        return new Email(user.email(), user.firstName(), subject, heading, List.of(paragraph), card, REPAIRS);
    }

    private static String urlEncode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    /** Te same etykiety i kolory co StatusBadge na stronie. */
    private static Badge badge(RepairStatus status) {
        return switch (status) {
            case NEW -> new Badge("Oczekujące", "#FFF7ED", "#C2410C");
            case ACCEPTED -> new Badge("Przyjęte", "#F0FDFA", "#0F766E");
            case IN_REPAIR -> new Badge("W trakcie realizacji", "#EFF6FF", "#1D4ED8");
            case COMPLETED -> new Badge("Zakończone", "#F0FDF4", "#15803D");
            case CANCELLED -> new Badge("Anulowane", "#FEF2F2", "#DC2626");
            case REJECTED -> new Badge("Odrzucone", "#FEF2F2", "#DC2626");
        };
    }
}
