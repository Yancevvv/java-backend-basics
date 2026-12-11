package org.example.service;

import com.icegreen.greenmail.junit5.GreenMailExtension;
import com.icegreen.greenmail.util.ServerSetupTest;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class EmailServiceIT {

    @RegisterExtension
    static GreenMailExtension greenMail = new GreenMailExtension(ServerSetupTest.SMTP)
            .withConfiguration(com.icegreen.greenmail.configuration.GreenMailConfiguration.aConfig()
                    .withDisabledAuthentication())
            .withPerMethodLifecycle(true);

    @Autowired
    private EmailService emailService;

    @Test
    void sendWelcomeEmail_shouldDeliverMessage() throws Exception {
        emailService.sendWelcomeEmail("test@example.com");

        assertThat(greenMail.waitForIncomingEmail(2000, 1)).isTrue();

        MimeMessage[] messages = greenMail.getReceivedMessages();
        assertThat(messages).hasSize(1);
        assertThat(messages[0].getAllRecipients()[0].toString()).isEqualTo("test@example.com");
        assertThat(messages[0].getSubject()).contains("Добро пожаловать");
        assertThat(messages[0].getContent().toString()).contains("успешно создан");
    }

    @Test
    void sendDeletionEmail_shouldDeliverMessage() throws Exception {
        emailService.sendDeletionEmail("deleted@example.com");

        assertThat(greenMail.waitForIncomingEmail(2000, 1)).isTrue();
        MimeMessage[] messages = greenMail.getReceivedMessages();
        assertThat(messages).hasSize(1);
        assertThat(messages[0].getContent().toString()).contains("был удалён");
    }
}