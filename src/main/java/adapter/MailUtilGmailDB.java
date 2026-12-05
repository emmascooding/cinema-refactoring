package adapter;

import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

import java.util.Properties;

/** Sends mail through Gmail SMTP. Credentials come from MAIL_USERNAME / MAIL_PASSWORD (never hard-code them). */
public class MailUtilGmailDB {

    private MailUtilGmailDB() {
    }

    public static void sendMail(String to, String subject, String body) throws MessagingException {
        final String senderMail = System.getenv("MAIL_USERNAME");
        final String password = System.getenv("MAIL_PASSWORD");
        if (senderMail == null || senderMail.isBlank() || password == null || password.isBlank()) {
            throw new IllegalStateException("MAIL_USERNAME / MAIL_PASSWORD environment variables are not set");
        }

        Properties prop = new Properties();
        prop.put("mail.smtp.host", "smtp.gmail.com");
        prop.put("mail.smtp.port", "587");
        prop.put("mail.smtp.auth", "true");
        prop.put("mail.smtp.starttls.enable", "true");

        Session session = Session.getInstance(prop, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(senderMail, password);
            }
        });

        Message message = new MimeMessage(session);
        message.setFrom(new InternetAddress(senderMail));
        message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));
        message.setSubject(subject);
        message.setText(body);
        Transport.send(message);
    }
}
