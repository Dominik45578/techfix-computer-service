package pk.wieik.ti.notification;

import pk.wieik.ti.notification.Email.RepairCard;

import java.time.Year;

/**
 * Wspólny wygląd maili, taki jak na stronie: biały nagłówek z logo, treść na jasnym tle,
 * niebieski przycisk i ciemna stopka. Kolory pochodzą z frontend/src/index.css.
 * Klienci pocztowi nie obsługują arkuszy stylów ani flexboxa, stąd tabele i style inline.
 */
final class EmailLayout {
    /** Content-ID logo dołączonego do maila jako obrazek osadzony. */
    static final String LOGO_CID = "logo";

    private static final String PRIMARY = "#335CD3";
    private static final String BACKGROUND = "#F8FAFC";
    private static final String TEXT_PRIMARY = "#0F172A";
    private static final String TEXT_SECONDARY = "#64748B";
    private static final String BORDER = "#E5E7EB";
    private static final String FOOTER_BACKGROUND = "#172338";
    private static final String FOOTER_BORDER = "#334155";
    private static final String FOOTER_TEXT = "#CBD5E1";
    private static final String FOOTER_TEXT_MUTED = "#94A3B8";
    private static final String FOOTER_ACCENT = "#7395FF";
    private static final String FONT = "system-ui, 'Segoe UI', Roboto, Helvetica, Arial, sans-serif";

    private static final String CONTACT_EMAIL = "kontakt@techfix.pl";
    private static final String CONTACT_PHONE = "+48 000 000 000";
    private static final String WORKING_HOURS = "Pon.–Pt.: 9:00–17:00";

    private final String appUrl;

    EmailLayout(String appUrl) {
        this.appUrl = appUrl;
    }

    String html(Email email) {
        String actionUrl = url(email.action().path());
        StringBuilder paragraphs = new StringBuilder();
        for (String paragraph : email.paragraphs()) {
            paragraphs.append("<p style=\"margin:0 0 12px;font-size:15px;line-height:1.6;color:")
                    .append(TEXT_PRIMARY).append(";\">").append(escape(paragraph)).append("</p>");
        }
        return """
                <!DOCTYPE html>
                <html lang="pl">
                <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1">
                <meta name="color-scheme" content="light">
                <title>%1$s</title>
                </head>
                <body style="margin:0;padding:0;background-color:%2$s;">
                <div style="display:none;max-height:0;overflow:hidden;">%3$s</div>
                <table role="presentation" width="100%%" cellpadding="0" cellspacing="0" border="0" style="background-color:%2$s;">
                <tr><td align="center" style="padding:32px 16px;">
                <table role="presentation" width="600" cellpadding="0" cellspacing="0" border="0" style="width:100%%;max-width:600px;background-color:#FFFFFF;border:1px solid %4$s;border-radius:12px;font-family:%5$s;">
                  <tr><td style="padding:12px 24px;border-bottom:1px solid %4$s;">
                    <a href="%6$s" style="text-decoration:none;"><img src="cid:%7$s" width="240" alt="TechFix – serwis komputerowy" style="display:block;width:240px;max-width:100%%;height:auto;border:0;"></a>
                  </td></tr>
                  <tr><td style="padding:32px;">
                    <h1 style="margin:0 0 20px;font-size:24px;line-height:1.3;font-weight:700;color:%8$s;">%3$s</h1>
                    <p style="margin:0 0 12px;font-size:15px;line-height:1.6;color:%8$s;">Dzień dobry %9$s,</p>
                    %10$s
                    %11$s
                    <table role="presentation" cellpadding="0" cellspacing="0" border="0" style="margin:24px 0 0;">
                      <tr><td style="border-radius:8px;background-color:%12$s;">
                        <a href="%13$s" style="display:inline-block;padding:12px 20px;font-size:16px;font-weight:600;line-height:1.2;color:#FFFFFF;text-decoration:none;border-radius:8px;">%14$s</a>
                      </td></tr>
                    </table>
                    <p style="margin:24px 0 0;font-size:13px;line-height:1.6;color:%15$s;">Jeśli przycisk nie działa, otwórz stronę:<br><a href="%13$s" style="color:%12$s;text-decoration:none;word-break:break-all;">%13$s</a></p>
                  </td></tr>
                  %16$s
                </table>
                </td></tr>
                </table>
                </body>
                </html>
                """.formatted(
                escape(email.subject()),
                BACKGROUND,
                escape(email.heading()),
                BORDER,
                FONT,
                escape(url("/")),
                LOGO_CID,
                TEXT_PRIMARY,
                escape(email.firstName()),
                paragraphs,
                email.repair() == null ? "" : repairCard(email.repair()),
                PRIMARY,
                escape(actionUrl),
                escape(email.action().label()),
                TEXT_SECONDARY,
                footer());
    }

    String text(Email email) {
        StringBuilder text = new StringBuilder()
                .append(email.heading()).append("\n\n")
                .append("Dzień dobry ").append(email.firstName()).append(",\n\n");
        for (String paragraph : email.paragraphs()) {
            text.append(paragraph).append("\n\n");
        }
        RepairCard repair = email.repair();
        if (repair != null) {
            text.append("Zgłoszenie nr ").append(repair.id()).append('\n')
                    .append("Sprzęt: ").append(repair.deviceName()).append('\n')
                    .append("Status: ").append(repair.status().label()).append("\n\n");
        }
        return text.append(email.action().label()).append(": ").append(url(email.action().path())).append("\n\n")
                .append("Pozdrawiamy,\nZespół TechFix\n")
                .append(CONTACT_EMAIL).append(" · ").append(CONTACT_PHONE).append(" · ").append(WORKING_HOURS).append('\n')
                .append("Ta wiadomość została wysłana automatycznie, prosimy na nią nie odpowiadać.\n")
                .toString();
    }

    private String repairCard(RepairCard repair) {
        return """
                <table role="presentation" width="100%%" cellpadding="0" cellspacing="0" border="0" style="margin:12px 0 0;background-color:%1$s;border:1px solid %2$s;border-radius:12px;">
                  <tr><td style="padding:16px 20px;">
                    <p style="margin:0 0 4px;font-size:13px;line-height:1.5;color:%3$s;">Zgłoszenie nr %4$d</p>
                    <p style="margin:0 0 12px;font-size:16px;line-height:1.4;font-weight:600;color:%5$s;">%6$s</p>
                    <span style="display:inline-block;padding:5px 12px;border-radius:20px;font-size:12px;font-weight:600;white-space:nowrap;background-color:%7$s;color:%8$s;">%9$s</span>
                  </td></tr>
                </table>
                """.formatted(
                BACKGROUND, BORDER, TEXT_SECONDARY, repair.id(), TEXT_PRIMARY, escape(repair.deviceName()),
                repair.status().background(), repair.status().color(), escape(repair.status().label()));
    }

    private String footer() {
        String link = "color:" + FOOTER_TEXT + ";text-decoration:none;";
        return """
                <tr><td style="padding:28px 32px 16px;background-color:%1$s;border-radius:0 0 12px 12px;">
                  <p style="margin:0 0 8px;font-size:22px;font-weight:700;color:%2$s;">TechFix</p>
                  <p style="margin:0 0 16px;font-size:14px;line-height:1.6;color:%3$s;">Profesjonalna naprawa i serwis sprzętu komputerowego.</p>
                  <p style="margin:0 0 4px;font-size:14px;line-height:1.6;color:%3$s;"><a href="mailto:%4$s" style="%5$s">%4$s</a></p>
                  <p style="margin:0 0 4px;font-size:14px;line-height:1.6;color:%3$s;"><a href="tel:%6$s" style="%5$s">%7$s</a></p>
                  <p style="margin:0 0 20px;font-size:14px;line-height:1.6;color:%3$s;">%8$s</p>
                  <p style="margin:0;padding-top:16px;border-top:1px solid %9$s;font-size:12px;line-height:1.6;color:%10$s;">
                    © %11$d TechFix. Wszelkie prawa zastrzeżone.<br>
                    Ta wiadomość została wysłana automatycznie, prosimy na nią nie odpowiadać.<br>
                    <a href="%12$s" style="color:%2$s;text-decoration:none;">%13$s</a>
                  </p>
                </td></tr>
                """.formatted(
                FOOTER_BACKGROUND, FOOTER_ACCENT, FOOTER_TEXT, CONTACT_EMAIL, link,
                CONTACT_PHONE.replace(" ", ""), CONTACT_PHONE, WORKING_HOURS, FOOTER_BORDER, FOOTER_TEXT_MUTED,
                Year.now().getValue(), escape(url("/")), escape(appUrl.replaceFirst("^https?://", "")));
    }

    private String url(String path) {
        return appUrl + path;
    }

    private static String escape(String value) {
        StringBuilder escaped = new StringBuilder(value.length());
        for (char c : value.toCharArray()) {
            switch (c) {
                case '&' -> escaped.append("&amp;");
                case '<' -> escaped.append("&lt;");
                case '>' -> escaped.append("&gt;");
                case '"' -> escaped.append("&quot;");
                case '\'' -> escaped.append("&#39;");
                default -> escaped.append(c);
            }
        }
        return escaped.toString();
    }
}
