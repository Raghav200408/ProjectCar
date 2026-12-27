package com.Project.ProjectC.service;

import com.Project.ProjectC.model.CustomerRegisterRequestDTO;
import com.Project.ProjectC.repository.UserRepository;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class RegistrationVerificationService {
    private record Pending(
            CustomerRegisterRequestDTO request, String hash, Instant sent, int attempts) {}

    private final ConcurrentHashMap<String, Pending> pending = new ConcurrentHashMap<>();

    private record EmailChange(String email, String hash, Instant sent, int attempts) {}

    private final ConcurrentHashMap<Long, EmailChange> changes = new ConcurrentHashMap<>();
    private final SecureRandom random = new SecureRandom();
    private final UserService users;
    private final UserRepository repository;
    private final PasswordEncoder encoder;
    private final ObjectProvider<JavaMailSender> sender;

    @Value("${app.mail-from:}")
    private String from;

    public RegistrationVerificationService(
            UserService users,
            UserRepository repository,
            PasswordEncoder encoder,
            ObjectProvider<JavaMailSender> sender) {
        this.users = users;
        this.repository = repository;
        this.encoder = encoder;
        this.sender = sender;
    }

    public synchronized void send(CustomerRegisterRequestDTO request) {
        if (request.getPassword() == null || request.getPassword().isBlank())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password is required.");
        String email = request.getEmail().trim().toLowerCase(Locale.ROOT);
        if (repository.existsByEmailIgnoreCaseAndDeletedAtIsNull(email))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered.");
        if (request.getPhone() != null
                && !request.getPhone().isBlank()
                && repository.existsByPhoneAndDeletedAtIsNull(request.getPhone().trim()))
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Phone already registered. Use another number or sign in.");
        Pending previous = pending.get(email);
        Instant now = Instant.now();
        pending.entrySet()
                .removeIf(entry -> entry.getValue().sent().plusSeconds(300).isBefore(now));
        if (previous != null && previous.sent().plusSeconds(60).isAfter(now))
            throw new ResponseStatusException(
                    HttpStatus.TOO_MANY_REQUESTS,
                    "Wait 60 seconds before requesting another code.");
        JavaMailSender mail = sender.getIfAvailable();
        if (mail == null || from.isBlank())
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE, "Email verification is unavailable.");
        String code = String.format(Locale.ROOT, "%06d", random.nextInt(1000000));
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(email);
        message.setSubject("Verify your AutoCare email");
        message.setText("Your verification code is " + code + ". It expires in 5 minutes.");
        String hash = encoder.encode(code);
        mail.send(message);
        pending.put(email, new Pending(request, hash, now, 0));
    }

    public synchronized com.Project.ProjectC.model.UserResponseDTO verify(
            String email, String code) {
        email = email.trim().toLowerCase(Locale.ROOT);
        Pending item = pending.get(email);
        if (item == null
                || item.sent().plusSeconds(300).isBefore(Instant.now())
                || item.attempts() >= 5) {
            pending.remove(email);
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Code expired or unavailable. Register again.");
        }
        if (!encoder.matches(code, item.hash())) {
            pending.put(
                    email,
                    new Pending(item.request(), item.hash(), item.sent(), item.attempts() + 1));
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Incorrect verification code.");
        }
        var result = users.registerCustomer(item.request());
        pending.remove(email);
        return result;
    }

    public synchronized void sendEmailChange(Long userId, String address) {
        String email = address.trim().toLowerCase(Locale.ROOT);
        if (repository.existsByEmailIgnoreCaseAndDeletedAtIsNullAndIdNot(email, userId))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered.");
        Instant now = Instant.now();
        EmailChange previous = changes.get(userId);
        if (previous != null && previous.sent().plusSeconds(60).isAfter(now))
            throw new ResponseStatusException(
                    HttpStatus.TOO_MANY_REQUESTS,
                    "Wait 60 seconds before requesting another code.");
        changes.entrySet()
                .removeIf(entry -> entry.getValue().sent().plusSeconds(300).isBefore(now));
        JavaMailSender mail = sender.getIfAvailable();
        if (mail == null || from.isBlank())
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE, "Email verification is unavailable.");
        String code = String.format(Locale.ROOT, "%06d", random.nextInt(1000000));
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(email);
        message.setSubject("Verify your new AutoCare email");
        message.setText("Your email change code is " + code + ". It expires in 5 minutes.");
        String hash = encoder.encode(code);
        mail.send(message);
        changes.put(userId, new EmailChange(email, hash, now, 0));
    }

    public synchronized com.Project.ProjectC.model.UserResponseDTO verifyEmailChange(
            Long userId, String code) {
        EmailChange change = changes.get(userId);
        if (change == null
                || change.sent().plusSeconds(300).isBefore(Instant.now())
                || change.attempts() >= 5) {
            changes.remove(userId);
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Code expired. Request a new code.");
        }
        if (!encoder.matches(code, change.hash())) {
            changes.put(
                    userId,
                    new EmailChange(
                            change.email(), change.hash(), change.sent(), change.attempts() + 1));
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Incorrect verification code.");
        }
        var result = users.changeVerifiedEmail(userId, change.email());
        changes.remove(userId);
        return result;
    }
}
