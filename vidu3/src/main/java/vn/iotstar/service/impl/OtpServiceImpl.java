package vn.iotstar.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.iotstar.entity.OtpToken;
import vn.iotstar.entity.OtpType;
import vn.iotstar.entity.User;
import vn.iotstar.repository.OtpTokenRepository;
import vn.iotstar.service.OtpService;

import java.security.SecureRandom;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class OtpServiceImpl implements OtpService {

    private static final SecureRandom RANDOM = new SecureRandom();
    private final OtpTokenRepository otpTokenRepository;

    @Override
    @Transactional
    public String generateAndSaveOtp(String email, OtpType type, User user) {
        otpTokenRepository.deleteByEmailIgnoreCaseAndType(email, type);
        String code = String.format("%06d", RANDOM.nextInt(1_000_000));

        OtpToken token = OtpToken.builder()
                .code(code)
                .email(email.trim().toLowerCase())
                .type(type)
                .expiryTime(LocalDateTime.now().plusMinutes(5))
                .used(false)
                .user(user)
                .build();

        otpTokenRepository.save(token);
        return code;
    }

    @Override
    @Transactional
    public void verifyOtp(String email, String code, OtpType type) {
        OtpToken token = otpTokenRepository
                .findTopByEmailIgnoreCaseAndTypeAndUsedFalseOrderByIdDesc(email.trim(), type)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy mã OTP hợp lệ cho email này."));

        if (token.getExpiryTime().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Mã OTP đã hết hạn. Vui lòng yêu cầu gửi lại mã mới.");
        }

        if (!token.getCode().equals(code.trim())) {
            throw new IllegalArgumentException("Mã OTP không chính xác.");
        }

        token.setUsed(true);
        otpTokenRepository.save(token);
    }
}
