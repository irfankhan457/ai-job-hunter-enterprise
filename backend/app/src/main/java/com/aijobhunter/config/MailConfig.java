package com.aijobhunter.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;

/**
 * When app.mail.enabled=false (default), registers a logging JavaMailSender.
 * When enabled, Spring Boot auto-configures SMTP from spring.mail.* properties.
 */
@Configuration
public class MailConfig {

    private static final Logger log = LoggerFactory.getLogger(MailConfig.class);

    @Bean
    @ConditionalOnProperty(name = "app.mail.enabled", havingValue = "false", matchIfMissing = true)
    JavaMailSender loggingJavaMailSender() {
        JavaMailSenderImpl sender = new JavaMailSenderImpl() {
            @Override
            public void send(SimpleMailMessage simpleMessage) {
                log.info(
                        "mail-adapter to={} subject={} text={}",
                        simpleMessage.getTo() == null ? "" : String.join(",", simpleMessage.getTo()),
                        simpleMessage.getSubject(),
                        simpleMessage.getText());
            }

            @Override
            public void send(SimpleMailMessage... simpleMessages) {
                for (SimpleMailMessage message : simpleMessages) {
                    send(message);
                }
            }
        };
        sender.setHost("localhost");
        sender.setPort(25);
        return sender;
    }
}
