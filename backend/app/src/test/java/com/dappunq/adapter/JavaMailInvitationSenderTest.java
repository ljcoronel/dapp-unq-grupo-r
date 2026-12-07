package com.dappunq.adapter;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.context.annotation.Configuration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

@SpringJUnitConfig(JavaMailInvitationSenderTest.TestConfiguration.class)
@TestPropertySource(locations = "classpath:application.properties")
class JavaMailInvitationSenderTest {
    @Configuration(proxyBeanMethods = false)
    static class TestConfiguration {
    }

    @Value("${spring.mail.username}")
    private String mailUsername;

    @Value("${spring.mail.password}")
    private String mailPassword;

    @Test
    @Disabled("Para no enviar mails en tests")
    void shouldSendInvitationToRealEmailAddress() {
        JavaMailSenderImpl realMailSender = new JavaMailSenderImpl();
        realMailSender.setHost("smtp.gmail.com");
        realMailSender.setPort(587);
        realMailSender.setUsername(mailUsername);
        realMailSender.setPassword(mailPassword);
        realMailSender.setProtocol("smtp");

        realMailSender.getJavaMailProperties().put("mail.smtp.auth", "true");
        realMailSender.getJavaMailProperties().put("mail.smtp.starttls.enable", "true");

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(mailUsername);
        message.setTo("nadie@gmail.com"); // Cambiar por un mail real para probar
        message.setText("Hello");
        message.setSubject("Bienvenido a DApp FC");

        realMailSender.send(message);
    }
}
