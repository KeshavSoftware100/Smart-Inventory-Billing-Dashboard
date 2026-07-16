package application;

import java.util.Properties;
import jakarta.mail.*;
import jakarta.mail.internet.*;

public class EmailAlertService {

    // =========================================================================
    // CONFIGURATION CONFIG: Update these parameters with your real mail nodes
    // =========================================================================
    // Your personal Gmail address used to log into Google SMTP servers
    private static final String SENDER_EMAIL = "rathorekeshav1102@gmail.com";
    
    // Paste your 16-character Google App Password here (Do not use spaces)
    private static final String SENDER_PASSWORD = "dfwrwtxomptnqhnn"; 
    
    // The target inbox where you want to receive your low stock alerts
    private static final String MANAGER_EMAIL = "rathorekeshav1102@gmail.com";

    /**
     * Dispatches an HTML-formatted low stock notification email to management.
     * Runs completely asynchronously on a background thread to protect JavaFX performance.
     */
    public static void sendLowStockAlertAsync(String productName, int currentStock, int threshold) {
        // Spin up a background thread so the user interface never freezes
        Thread emailThread = new Thread(() -> {
            System.out.println("[Email Service] Initializing alert payload for: " + productName);
            
            // Set up SMTP Server Properties
            Properties props = new Properties();
            props.put("mail.smtp.auth", "true");
            props.put("mail.smtp.starttls.enable", "true"); // Ensures a secure connection
            props.put("mail.smtp.host", "smtp.gmail.com");  // Change if using another email provider
            props.put("mail.smtp.port", "587");             // Standard secure TLS port
            
            // Fixes potential TLS handshake compliance errors with modern mail agents
            props.put("mail.smtp.ssl.protocols", "TLSv1.2");

            // Authenticate session securely using sender credentials
            Session session = Session.getInstance(props, new Authenticator() {
                @Override
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(SENDER_EMAIL, SENDER_PASSWORD);
                }
            });

            try {
                // Compose the Email Markup
                Message message = new MimeMessage(session);
                message.setFrom(new InternetAddress(SENDER_EMAIL));
                message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(MANAGER_EMAIL));
                message.setSubject("⚠️ CRITICAL STOCK ALERT: " + productName + " is running low!");

                // Professional rich-HTML layout template matching enterprise standards
                String htmlContent = "<div style='font-family: Arial, sans-serif; border: 2px solid #e74c3c; padding: 20px; border-radius: 8px; max-width: 600px;'>"
                        + "<h2 style='color: #c0392b; margin-top: 0;'>🚨 Inventory Depletion Warning</h2>"
                        + "<p style='color: #2c3e50; font-size: 14px;'>The core automated inventory engine has logged a critical product drop below safe minimum limits.</p>"
                        + "<hr style='border: 0; border-top: 1px solid #eee; margin: 15px 0;'>"
                        + "<table style='width: 100%; border-collapse: collapse; font-size: 14px;'>"
                        + "  <tr>"
                        + "    <td style='padding: 8px 0; font-weight: bold; color: #7f8c8d; width: 40%;'>Product Profile:</td>"
                        + "    <td style='padding: 8px 0; font-weight: bold; color: #2c3e50;'>" + productName + "</td>"
                        + "  </tr>"
                        + "  <tr>"
                        + "    <td style='padding: 8px 0; font-weight: bold; color: #7f8c8d;'>Available Stock:</td>"
                        + "    <td style='padding: 8px 0; color: #c0392b; font-weight: bold; font-size: 16px;'>" + currentStock + " Units remaining</td>"
                        + "  </tr>"
                        + "  <tr>"
                        + "    <td style='padding: 8px 0; font-weight: bold; color: #7f8c8d;'>Safety Threshold Limit:</td>"
                        + "    <td style='padding: 8px 0; color: #2c3e50;'>" + threshold + " Units</td>"
                        + "  </tr>"
                        + "</table>"
                        + "<br><hr style='border: 0; border-top: 1px solid #eee; margin: 15px 0;'>"
                        + "<p style='font-size: 11px; color: #95a5a6; text-align: center; margin-bottom: 0;'>"
                        + "  This is an automated system notification dispatched securely from your Enterprise Retail Engine."
                        + "</p>"
                        + "</div>";

                message.setContent(htmlContent, "text/html");

                // Dispatch Email payload out across network sockets
                Transport.send(message);
                System.out.println("[Email Service] Alert successfully dispatched to: " + MANAGER_EMAIL);

            } catch (MessagingException e) {
                System.err.println("[Email Service] Critical Failure dispatching alert email. Check SMTP credentials.");
                e.printStackTrace();
            }
        });

        // Daemon configuration ensures the email thread won't hang or block the app from closing cleanly
        emailThread.setDaemon(true); 
        emailThread.start();
    }
}