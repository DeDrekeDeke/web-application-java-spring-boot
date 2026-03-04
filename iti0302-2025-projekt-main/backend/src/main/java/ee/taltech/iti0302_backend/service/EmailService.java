package ee.taltech.iti0302_backend.service;
import ee.taltech.iti0302_backend.exception.EmailSendException;

import com.sendgrid.*;
import com.sendgrid.helpers.mail.Mail;
import com.sendgrid.helpers.mail.objects.Content;
import com.sendgrid.helpers.mail.objects.Email;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;

@Service
@Slf4j
public class EmailService {

    @Value("${sendgrid.api.key}")
    private String sendGridApiKey;

    @Value("${sendgrid.from.email}")
    private String fromEmail;

    @Value("${sendgrid.from.name}")
    private String fromName;

    @Value("${app.frontend.url}")
    private String frontendUrl;

    public void sendPasswordResetEmail(String toEmail, String token) {
        String resetLink = frontendUrl + "/reset-password?token=" + token;
        
        String subject = "Password Reset Request - Kartech";
        String htmlContent = buildPasswordResetEmailHtml(resetLink);
        
        sendEmail(toEmail, subject, htmlContent);
    }

    private String buildPasswordResetEmailHtml(String resetLink) {
        return "<html>" +
                "<body style='font-family: Arial, sans-serif; line-height: 1.6;'>" +
                "<div style='max-width: 600px; margin: 0 auto; padding: 20px;'>" +
                "<h2 style='color: #333;'>Password Reset Request</h2>" +
                "<p>You requested to reset your password for your Kartech account.</p>" +
                "<p>Click the button below to reset your password:</p>" +
                "<div style='text-align: center; margin: 30px 0;'>" +
                "<a href='" + resetLink + "' " +
                "style='background-color: #007bff; color: white; padding: 12px 30px; " +
                "text-decoration: none; border-radius: 5px; display: inline-block;'>" +
                "Reset Password</a>" +
                "</div>" +
                "<p style='color: #666; font-size: 14px;'>" +
                "This link will expire in 1 hour.</p>" +
                "<p style='color: #666; font-size: 14px;'>" +
                "If you didn't request this password reset, please ignore this email.</p>" +
                "<hr style='margin: 30px 0; border: none; border-top: 1px solid #eee;'>" +
                "<p style='color: #999; font-size: 12px;'>" +
                "This is an automated message from Kartech. Please do not reply.</p>" +
                "</div>" +
                "</body>" +
                "</html>";
    }

    private void sendEmail(String toEmail, String subject, String htmlContent) {
        Email from = new Email(fromEmail, fromName);
        Email to = new Email(toEmail);
        Content content = new Content("text/html", htmlContent);
        Mail mail = new Mail(from, subject, to, content);

        SendGrid sg = new SendGrid(sendGridApiKey);
        Request request = new Request();

        try {
            request.setMethod(Method.POST);
            request.setEndpoint("mail/send");
            request.setBody(mail.build());
            
            Response response = sg.api(request);
            
            if (response.getStatusCode() >= 200 && response.getStatusCode() < 300) {
                log.info("Email sent successfully to: {}", toEmail);
            } else {
                log.error("Failed to send email. Status: {}, Body: {}", 
                    response.getStatusCode(), response.getBody());
                throw new EmailSendException("Failed to send email");
            }
        } catch (IOException ex) {
            log.error("Error sending email", ex);
            throw new EmailSendException("Error sending email: " + ex.getMessage());
        }
    }
}