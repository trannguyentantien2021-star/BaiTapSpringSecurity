package vn.iotstar.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.iotstar.dto.ForgotPasswordDTO;
import vn.iotstar.dto.OtpVerifyDTO;
import vn.iotstar.dto.RegisterDTO;
import vn.iotstar.dto.ResetPasswordDTO;
import vn.iotstar.entity.OtpType;
import vn.iotstar.entity.Role;
import vn.iotstar.entity.User;
import vn.iotstar.repository.RoleRepository;
import vn.iotstar.repository.UserRepository;
import vn.iotstar.service.AuthService;
import vn.iotstar.service.MailService;
import vn.iotstar.service.OtpService;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final OtpService otpService;
    private final MailService mailService;

    @Override
    @Transactional
    public String register(RegisterDTO dto) {
        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            throw new IllegalArgumentException("Mật khẩu xác nhận không khớp.");
        }
        String username = dto.getUsername().trim();
        String email = dto.getEmail().trim().toLowerCase();

        if (userRepository.existsByUsernameIgnoreCase(username)) {
            throw new IllegalArgumentException("Username đã tồn tại.");
        }
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException("Email đã được sử dụng.");
        }

        Role userRole = roleRepository.findByNameIgnoreCase("USER")
                .orElseGet(() -> roleRepository.save(new Role("USER")));

        User user = User.builder()
                .username(username)
                .email(email)
                .fullName(dto.getFullName().trim())
                .password(passwordEncoder.encode(dto.getPassword()))
                .images("/images/avatar-default.svg")
                .role(userRole)
                .enabled(false)
                .build();

        userRepository.save(user);

        String otp = otpService.generateAndSaveOtp(email, OtpType.REGISTER, user);
        boolean sent = mailService.sendOtpEmail(email, "Xác nhận đăng ký tài khoản UTEShop", otp, "xác thực đăng ký");
        return sent ? null : otp;
    }

    @Override
    @Transactional
    public void verifyRegisterOtp(OtpVerifyDTO dto) {
        String email = dto.getEmail().trim().toLowerCase();
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài khoản với email này."));

        if (user.isEnabled()) {
            throw new IllegalArgumentException("Tài khoản đã được kích hoạt trước đó.");
        }

        otpService.verifyOtp(email, dto.getCode(), OtpType.REGISTER);
        user.setEnabled(true);
        userRepository.save(user);
    }

    @Override
    @Transactional
    public String resendRegisterOtp(String email) {
        String normalizedEmail = email.trim().toLowerCase();
        User user = userRepository.findByEmailIgnoreCase(normalizedEmail)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài khoản với email này."));

        if (user.isEnabled()) {
            throw new IllegalArgumentException("Tài khoản đã kích hoạt rồi.");
        }

        String otp = otpService.generateAndSaveOtp(normalizedEmail, OtpType.REGISTER, user);
        boolean sent = mailService.sendOtpEmail(normalizedEmail, "Gửi lại mã OTP đăng ký UTEShop", otp, "xác thực đăng ký");
        return sent ? null : otp;
    }

    @Override
    @Transactional
    public String sendForgotPasswordOtp(ForgotPasswordDTO dto) {
        String email = dto.getEmail().trim().toLowerCase();
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài khoản với email này."));

        String otp = otpService.generateAndSaveOtp(email, OtpType.FORGOT_PASSWORD, user);
        boolean sent = mailService.sendOtpEmail(email, "Mã OTP đặt lại mật khẩu UTEShop", otp, "đặt lại mật khẩu");
        return sent ? null : otp;
    }

    @Override
    @Transactional
    public void resetPassword(ResetPasswordDTO dto) {
        if (!dto.getNewPassword().equals(dto.getConfirmPassword())) {
            throw new IllegalArgumentException("Mật khẩu mới xác nhận không khớp.");
        }
        String email = dto.getEmail().trim().toLowerCase();
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài khoản với email này."));

        otpService.verifyOtp(email, dto.getCode(), OtpType.FORGOT_PASSWORD);
        user.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        user.setEnabled(true);
        userRepository.save(user);
    }
}
