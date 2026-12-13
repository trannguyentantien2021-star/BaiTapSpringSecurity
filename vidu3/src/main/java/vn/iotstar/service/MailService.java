package vn.iotstar.service;

public interface MailService {
    boolean sendOtpEmail(String toEmail, String subject, String otpCode, String purpose);
}
