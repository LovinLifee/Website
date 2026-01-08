package net.avuna.email;

import jakarta.annotation.PreDestroy;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import net.avuna.blog.BlogPostDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;

@Component
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class EmailService {

    private final EmailRepository emailRepository;
    private final JavaMailSenderImpl sender;
    private final SpringTemplateEngine templateEngine;
    private final ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();
    private final Semaphore emailGate = new Semaphore(1);
    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Getter
    @Value("${spring.application.domain}")
    private String domain;

    public void sendEmail(String to, String subject, String thymeleafTemplate /*no .html*/, Context context) {
        logger.info("Attempting to send email to {}", to);
        executor.submit(() -> {
            try {
                emailGate.acquire();
                MimeMessage message = sender.createMimeMessage();
                MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
                String html = templateEngine.process(
                        thymeleafTemplate, // no .html
                        context
                );
                helper.setTo(to);
                helper.setFrom("hayden@avuna.net");
                helper.setSubject(subject);
                helper.setText(html, true);

                sender.send(message);
            } catch(Exception e) {
                logger.error(e.getMessage(), e);
            }
            emailGate.release();
        });
    }

    public void massSendEmail(String subject, String thymeleafTemplate /*no .html*/, Context context) {
        emailRepository.findAll().forEach(email -> {
            sendEmail(email.getEmail(),subject, thymeleafTemplate, context);
        });
    }

    @PreDestroy
    private void destroy() {
        executor.shutdown();
    }
}
