package pk.wieik.ti.notification;

import java.util.List;

/**
 * Treść powiadomienia, z której {@link EmailLayout} składa wersję HTML i tekstową.
 * Teksty są zwykłe (bez HTML): escapowanie robi dopiero układ.
 */
record Email(String to, String firstName, String subject, String heading, List<String> paragraphs,
             RepairCard repair, Action action) {

    Email {
        paragraphs = List.copyOf(paragraphs);
    }

    /** Ramka ze zgłoszeniem, jak karta zgłoszenia na stronie. */
    record RepairCard(long id, String deviceName, Badge status) {}

    /** Plakietka statusu w kolorach z StatusBadge.css. */
    record Badge(String label, String background, String color) {}

    /** Przycisk prowadzący do aplikacji; {@code path} względem adresu strony. */
    record Action(String label, String path) {}
}
