package pk.wieik.ti.notification;

import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.AddressException;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

import java.util.Properties;

/** Wysyła maile przez SMTP. Każda wysyłka otwiera i zamyka własne połączenie. */
final class SmtpMailSender {
    private final Session session;
    private final InternetAddress from;
    private final String username;
    private final String password;

    SmtpMailSender(MailConfig config) {
        Properties properties = new Properties();
        properties.setProperty("mail.smtp.host", config.host());
        properties.setProperty("mail.smtp.port", String.valueOf(config.port()));
        properties.setProperty("mail.smtp.starttls.enable", String.valueOf(config.startTls()));
        // Domyślnie limity czasu są nieskończone: zawieszony serwer zatrzymałby całą kolejkę.
        properties.setProperty("mail.smtp.connectiontimeout", "5000");
        properties.setProperty("mail.smtp.timeout", "10000");
        properties.setProperty("mail.smtp.writetimeout", "10000");
        this.session = Session.getInstance(properties);
        this.from = parseFrom(config.from());
        this.username = config.username();
        this.password = config.password();
    }

    void send(Email email) {
        try {
            MimeMessage message = new MimeMessage(session);
            message.setFrom(from);
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(email.to()));
            message.setSubject(email.subject(), "UTF-8");
            message.setText(email.body(), "UTF-8");
            if (username == null) {
                Transport.send(message);
            } else {
                Transport.send(message, username, password);
            }
        } catch (MessagingException ex) {
            throw new IllegalStateException("Nie udało się wysłać e-maila do " + email.to(), ex);
        }
    }

    private static InternetAddress parseFrom(String from) {
        try {
            return new InternetAddress(from, true);
        } catch (AddressException ex) {
            throw new IllegalStateException("Nieprawidłowy adres MAIL_FROM: " + from, ex);
        }
    }
}
