package pk.wieik.ti.notification;

import jakarta.activation.DataHandler;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.Part;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.AddressException;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;
import jakarta.mail.util.ByteArrayDataSource;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Properties;

/**
 * Wysyła maile przez SMTP: wersję HTML z logo osadzonym w wiadomości oraz zwykły tekst
 * dla programów, które HTML-a nie pokazują. Każda wysyłka otwiera i zamyka własne połączenie.
 */
final class SmtpMailSender {
    private static final String LOGO_RESOURCE = "/mail/logo.png";

    private final Session session;
    private final InternetAddress from;
    private final String username;
    private final String password;
    private final EmailLayout layout;
    private final byte[] logo;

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
        this.layout = new EmailLayout(config.appUrl());
        this.logo = readLogo();
    }

    void send(Email email) {
        try {
            MimeMessage message = new MimeMessage(session);
            message.setFrom(from);
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(email.to()));
            message.setSubject(email.subject(), "UTF-8");
            message.setContent(content(email));
            if (username == null) {
                Transport.send(message);
            } else {
                Transport.send(message, username, password);
            }
        } catch (MessagingException ex) {
            throw new IllegalStateException("Nie udało się wysłać e-maila do " + email.to(), ex);
        }
    }

    /** related( alternative( tekst, HTML ), logo ): HTML odwołuje się do logo przez cid:. */
    private MimeMultipart content(Email email) throws MessagingException {
        MimeBodyPart text = new MimeBodyPart();
        text.setText(layout.text(email), "UTF-8");

        MimeBodyPart html = new MimeBodyPart();
        html.setText(layout.html(email), "UTF-8", "html");

        MimeMultipart alternative = new MimeMultipart("alternative");
        alternative.addBodyPart(text);
        alternative.addBodyPart(html);
        MimeBodyPart body = new MimeBodyPart();
        body.setContent(alternative);

        MimeBodyPart image = new MimeBodyPart();
        image.setDataHandler(new DataHandler(new ByteArrayDataSource(logo, "image/png")));
        image.setContentID("<" + EmailLayout.LOGO_CID + ">");
        image.setDisposition(Part.INLINE);
        image.setFileName("techfix-logo.png");

        MimeMultipart related = new MimeMultipart("related");
        related.addBodyPart(body);
        related.addBodyPart(image);
        return related;
    }

    private static byte[] readLogo() {
        try (InputStream in = SmtpMailSender.class.getResourceAsStream(LOGO_RESOURCE)) {
            if (in == null) {
                throw new IllegalStateException("Brak logo maili w zasobach: " + LOGO_RESOURCE);
            }
            return in.readAllBytes();
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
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
