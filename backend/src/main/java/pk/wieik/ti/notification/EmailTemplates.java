package pk.wieik.ti.notification;

import pk.wieik.ti.model.Repair;
import pk.wieik.ti.model.User;

/** Treści powiadomień. Szczegóły (notatki, rozliczenie) klient widzi po zalogowaniu, w mailu ich nie ma. */
final class EmailTemplates {
    private EmailTemplates() {}

    static Email welcome(User user) {
        return email(user, "Witamy w TechFix", """
                Twoje konto w serwisie TechFix zostało założone. Możesz się zalogować \
                i zgłosić sprzęt do naprawy.""");
    }

    static Email passwordChanged(User user) {
        return email(user, "Hasło do konta zostało zmienione", """
                Hasło do Twojego konta w TechFix zostało właśnie zmienione. \
                Jeśli to nie Ty, jak najszybciej skontaktuj się z serwisem.""");
    }

    static Email profileUpdated(User user) {
        return email(user, "Dane konta zostały zmienione", """
                Dane Twojego konta w TechFix zostały zaktualizowane. \
                Jeśli to nie Ty, skontaktuj się z serwisem.""");
    }

    /** Szablon wynika z aktualnego statusu zgłoszenia; NEW oznacza świeżo złożone zgłoszenie. */
    static Email repairStatus(User user, Repair repair) {
        String ticket = ticket(repair);
        return switch (repair.status()) {
            case NEW -> email(user, "Przyjęliśmy zgłoszenie nr " + repair.id(),
                    ticket + " zostało przyjęte. Damy znać, gdy technik zajmie się Twoim sprzętem.");
            case ACCEPTED -> email(user, "Zgłoszenie nr " + repair.id() + " trafiło do technika",
                    ticket + " zostało przyjęte do realizacji przez technika.");
            case IN_REPAIR -> email(user, "Zgłoszenie nr " + repair.id() + ": naprawa w toku",
                    ticket + " jest w trakcie naprawy.");
            case COMPLETED -> email(user, "Zgłoszenie nr " + repair.id() + ": naprawa zakończona",
                    ticket + " zostało zakończone. Szczegóły i rozliczenie znajdziesz po zalogowaniu.");
            case CANCELLED -> email(user, "Zgłoszenie nr " + repair.id() + " zostało anulowane",
                    ticket + " zostało anulowane.");
            case REJECTED -> email(user, "Zgłoszenie nr " + repair.id() + " zostało odrzucone",
                    ticket + " zostało odrzucone przez serwis.");
        };
    }

    static Email repairComment(User user, Repair repair) {
        return email(user, "Nowa wiadomość w zgłoszeniu nr " + repair.id(),
                "Serwis dodał wiadomość do zgłoszenia nr " + repair.id() + " dotyczącego sprzętu „"
                        + repair.deviceName() + "”. Zaloguj się, aby ją przeczytać.");
    }

    static Email repairQuote(User user, Repair repair) {
        return email(user, "Wycena naprawy w zgłoszeniu nr " + repair.id(),
                "Serwis dodał rozliczenie kosztów do zgłoszenia nr " + repair.id() + " dotyczącego sprzętu „"
                        + repair.deviceName() + "”. Zaloguj się, aby zobaczyć szczegóły.");
    }

    private static String ticket(Repair repair) {
        return "Twoje zgłoszenie nr " + repair.id() + " dotyczące sprzętu „" + repair.deviceName() + "”";
    }

    private static Email email(User user, String subject, String content) {
        String body = "Dzień dobry " + user.firstName() + ",\n\n"
                + content + "\n\n"
                + "Pozdrawiamy,\nZespół TechFix";
        return new Email(user.email(), subject, body);
    }
}
