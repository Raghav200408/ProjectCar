package com.Project.ProjectC.service;

import com.Project.ProjectC.entity.*;
import com.Project.ProjectC.repository.*;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.time.OffsetDateTime;
import java.util.*;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PasswordService {
 private final UserRepository users;
 private final PasswordResetTokenRepository tokens;
 private final PasswordEncoder encoder;
 private final ObjectProvider<JavaMailSender> sender;
 private final SecureRandom random=new SecureRandom();
 @Value("${app.frontend-url:http://localhost:5173}") private String frontendUrl;
 @Value("${app.mail-from:}") private String from;
 public PasswordService(UserRepository users,PasswordResetTokenRepository tokens,PasswordEncoder encoder,ObjectProvider<JavaMailSender> sender){
  this.users=users;this.tokens=tokens;this.encoder=encoder;this.sender=sender;
 }
 @Transactional
 public void requestReset(String email){
  JavaMailSender mail=sender.getIfAvailable();
  if(mail==null||from.isBlank()) throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"Password reset email is not configured.");
  User user=users.findByEmailIgnoreCaseAndDeletedAtIsNull(email.trim().toLowerCase(Locale.ROOT)).orElse(null);
  if(user==null||!"active".equals(user.getStatus())) return;
  if(tokens.existsByUser_IdAndCreatedAtAfter(user.getId(),OffsetDateTime.now().minusMinutes(1))) return;
  byte[] bytes=new byte[32];random.nextBytes(bytes);
  String secret=Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
  tokens.deleteByUser_Id(user.getId());tokens.flush();
  PasswordResetToken token=new PasswordResetToken();token.setUser(user);token.setTokenHash(hash(secret));
  token.setCreatedAt(OffsetDateTime.now());token.setExpiresAt(OffsetDateTime.now().plusMinutes(30));tokens.save(token);
  SimpleMailMessage message=new SimpleMailMessage();message.setFrom(from);message.setTo(user.getEmail());
  message.setSubject("Reset your AutoCare password");
  message.setText("Use this link to reset your password. It expires in 30 minutes and works once:\n\n"+
    frontendUrl.replaceAll("/+$","")+"/reset-password?token="+secret+"\n\nIf you did not request this, ignore this email.");
  mail.send(message);
 }
 @Transactional
 public void reset(String secret,String password){
  PasswordResetToken token=tokens.findByTokenHash(hash(secret)).orElseThrow(this::invalid);
  if(token.getUsedAt()!=null||!token.getExpiresAt().isAfter(OffsetDateTime.now())||token.getUser().getDeletedAt()!=null||!"active".equals(token.getUser().getStatus())) throw invalid();
  token.getUser().setPassword(encoder.encode(password));token.setUsedAt(OffsetDateTime.now());
 }
 @Transactional
 public void change(Long id,String current,String password){
  User user=users.findForUpdate(id).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED));
  if(!"active".equals(user.getStatus())||!encoder.matches(current,user.getPassword())) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Current password is incorrect.");
  if(encoder.matches(password,user.getPassword())) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Choose a different password.");
  user.setPassword(encoder.encode(password));tokens.deleteByUser_Id(id);
 }
 private ResponseStatusException invalid(){return new ResponseStatusException(HttpStatus.BAD_REQUEST,"Reset link is invalid or expired. Request a new one.");}
 private String hash(String value){try{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8)));}catch(NoSuchAlgorithmException ex){throw new IllegalStateException(ex);}}
}
