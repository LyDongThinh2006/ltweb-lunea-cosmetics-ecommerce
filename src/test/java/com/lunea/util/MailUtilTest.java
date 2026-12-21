package com.lunea.util;

import org.junit.jupiter.api.Test;

import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MailUtilTest {
    @Test
    void buildsStartTlsPropertiesForPort587() {
        MailUtil.SmtpConfig config = new MailUtil.SmtpConfig(
            "smtp.gmail.com", "587", "user@gmail.com", "app-pass", "user@gmail.com", "smtp", true);

        Properties props = MailUtil.buildSessionProperties(config);

        assertEquals("smtp", props.getProperty("mail.transport.protocol"));
        assertEquals("smtp.gmail.com", props.getProperty("mail.smtp.host"));
        assertEquals("587", props.getProperty("mail.smtp.port"));
        assertEquals("true", props.getProperty("mail.smtp.auth"));
        assertEquals("true", props.getProperty("mail.smtp.starttls.enable"));
    }

    @Test
    void buildsSmtpsPropertiesForPort465() {
        MailUtil.SmtpConfig config = new MailUtil.SmtpConfig(
            "smtp.gmail.com", "465", "user@gmail.com", "app-pass", "user@gmail.com", "smtps", true);

        Properties props = MailUtil.buildSessionProperties(config);

        assertEquals("smtps", props.getProperty("mail.transport.protocol"));
        assertEquals("smtp.gmail.com", props.getProperty("mail.smtps.host"));
        assertEquals("465", props.getProperty("mail.smtps.port"));
        assertEquals("true", props.getProperty("mail.smtps.auth"));
        assertEquals("false", props.getProperty("mail.smtps.quitwait"));
    }
}
