package ehacks._6.server.lib;

import java.io.UnsupportedEncodingException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    /**
     * Sends an HTML email to the configured recipient address
     * 
     * @param senderEmail The email address of the sender
     * @param message     The message body (plain text or HTML)
     * @param name        The name of the sender
     * @param subject     The email subject
     */
    public void sendEmail(String recipientEmail, String senderEmail, String message, String name, String subject) {
        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");

            helper.setFrom(senderEmail, name);
            helper.setTo(recipientEmail);
            helper.setSubject(subject);
            helper.setReplyTo(senderEmail);

            // Format message as HTML
            String htmlBody = "<html><body>" +
                    "<p><strong>From:</strong> " + name + " &lt;" + senderEmail + "&gt;</p>" +
                    "<hr />" +
                    "<div>" + message.replace("\n", "<br />") + "</div>" +
                    "</body></html>";

            helper.setText(htmlBody, true);

            mailSender.send(mimeMessage);
        } catch (MessagingException | UnsupportedEncodingException e) {
            throw new RuntimeException("Failed to send email", e);
        }
    }

    public void sendEmailWithBcc(List<String> bccRecipients, String senderEmail, String message, String name,
            String subject) {
        if (bccRecipients == null || bccRecipients.isEmpty()) {
            throw new IllegalArgumentException("At least one BCC recipient is required");
        }

        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");

            helper.setFrom(senderEmail, name);
            helper.setTo(senderEmail);
            helper.setBcc(bccRecipients.toArray(String[]::new));
            helper.setSubject(subject);
            helper.setReplyTo(senderEmail);

            String htmlBody = "<html><body>" +
                    "<div>" + message.replace("\n", "<br />") + "</div>" +
                    "</body></html>";

            helper.setText(htmlBody, true);

            mailSender.send(mimeMessage);
        } catch (MessagingException | UnsupportedEncodingException e) {
            throw new RuntimeException("Failed to send email", e);
        }
    }
}
