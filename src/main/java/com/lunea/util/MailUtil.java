package com.lunea.util;

import jakarta.mail.Address;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

import java.util.Properties;

/**
 * Tiện ích gửi email SMTP theo mô hình 4 bước của JavaMail
 * 1. Khởi tạo Mail Session
 * 2. Tạo MimeMessage
 * 3. Gắn địa chỉ người gửi / người nhận (InternetAddress)
 * 4. Gửi thư qua Transport
 */
public final class MailUtil {
    private static final String DEFAULT_HOST = "smtp.gmail.com";
    private static final String DEFAULT_PORT = "587";
    private static final String TIMEOUT_MS = "10000";

    private MailUtil() { }

    public static void sendMail(String to, String subject, String body, boolean bodyIsHTML)
        throws MessagingException {
        SmtpConfig config = SmtpConfig.fromEnv();
        sendMail(to, config.from(), subject, body, bodyIsHTML, config);
    }

    public static void sendMail(
        String to,
        String from,
        String subject,
        String body,
        boolean bodyIsHTML,
        SmtpConfig config
    ) throws MessagingException {
        // 1 - Get a mail session
        Properties props = buildSessionProperties(config);
        Session session = Session.getInstance(props);

        // 2 - Create a message
        MimeMessage message = new MimeMessage(session);
        message.setSubject(subject, "UTF-8");
        if (bodyIsHTML) {
            message.setContent(body, "text/html; charset=UTF-8");
        } else {
            message.setText(body, "UTF-8");
        }

        // 3 - Address the message
        Address fromAddress = new InternetAddress(from);
        Address toAddress = new InternetAddress(to);
        message.setFrom(fromAddress);
        message.setRecipient(Message.RecipientType.TO, toAddress);

        // 4 - Send the message
        try (Transport transport = session.getTransport()) {
            transport.connect(config.username(), config.password());
            transport.sendMessage(message, message.getAllRecipients());
        }
    }

    static Properties buildSessionProperties(SmtpConfig config) {
        Properties props = new Properties();
        boolean useSmtps = "smtps".equalsIgnoreCase(config.protocol()) || "465".equals(config.port());
        String protocol = useSmtps ? "smtps" : "smtp";

        props.put("mail.transport.protocol", protocol);
        props.put("mail." + protocol + ".host", config.host());
        props.put("mail." + protocol + ".port", config.port());
        props.put("mail." + protocol + ".auth", "true");
        props.put("mail." + protocol + ".connectiontimeout", TIMEOUT_MS);
        props.put("mail." + protocol + ".timeout", TIMEOUT_MS);
        props.put("mail." + protocol + ".writetimeout", TIMEOUT_MS);

        if (useSmtps) {
            props.put("mail.smtps.quitwait", "false");
        } else {
            props.put("mail.smtp.starttls.enable", String.valueOf(config.startTls()));
            props.put("mail.smtp.starttls.required", String.valueOf(config.startTls()));
        }
        return props;
    }

    public record SmtpConfig(
        String host,
        String port,
        String username,
        String password,
        String from,
        String protocol,
        boolean startTls
    ) {
        public static SmtpConfig fromEnv() {
            String host = envOrDefault("SMTP_HOST", DEFAULT_HOST);
            String port = envOrDefault("SMTP_PORT", DEFAULT_PORT);
            String username = envTrimmed("SMTP_USER");
            String password = envRaw("SMTP_PASS");
            String from = envOrDefault("SMTP_FROM", username);
            String protocol = envOrDefault("SMTP_PROTOCOL", "465".equals(port) ? "smtps" : "smtp");
            boolean startTls = !"false".equalsIgnoreCase(envOrDefault("SMTP_STARTTLS", "true"));

            if (username.isEmpty() || password.isEmpty()) {
                throw new IllegalStateException(
                    "Thiếu cấu hình SMTP: vui lòng thiết lập biến môi trường SMTP_USER và SMTP_PASS");
            }
            return new SmtpConfig(host, port, username, password, from, protocol, startTls);
        }

        private static String envOrDefault(String key, String fallback) {
            String value = envTrimmed(key);
            return value.isEmpty() ? fallback : value;
        }

        private static String envTrimmed(String key) {
            String value = System.getenv(key);
            return value == null ? "" : value.trim();
        }

        private static String envRaw(String key) {
            String value = System.getenv(key);
            return value == null ? "" : value;
        }
    }
}
