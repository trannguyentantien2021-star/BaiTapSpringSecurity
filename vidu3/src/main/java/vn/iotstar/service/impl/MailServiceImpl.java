package vn.iotstar.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import vn.iotstar.service.MailService;

@Service
@RequiredArgsConstructor
@Slf4j
public class MailServiceImpl implements MailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username:}")
    private String mailUsername;

    @Value("${spring.mail.password:}")
    private String mailPassword;

    @Override
    public boolean sendOtpEmail(String toEmail, String subject, String otpCode, String purpose) {
        log.info("[OTP-MAIL] To: {} | Purpose: {} | OTP: {}", toEmail, purpose, otpCode);

        if (!isSmtpConfigured()) {
            log.warn("SMTP chưa cấu hình tài khoản Gmail thật trong .env — bỏ qua gửi mail thật, dùng OTP log để test.");
            return false;
        }

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(mailUsername);
        message.setTo(toEmail);
        message.setSubject(subject);
        message.setText("""
                Xin chào,

                Mã OTP %s của bạn tại UTEShop là: %s
                Mã này có hiệu lực trong 5 phút. Vui lòng không chia sẻ mã với bất kỳ ai.

                Trân trọng,
                UTEShop
                """.formatted(purpose, otpCode));

        mailSender.send(message);
        return true;
    }

    private boolean isSmtpConfigured() {
        return StringUtils.hasText(mailUsername)
                && StringUtils.hasText(mailPassword)
                && !"your-email@gmail.com".equalsIgnoreCase(mailUsername)
                && !"dfdfdf".equalsIgnoreCase(mailUsername);
    }
}
