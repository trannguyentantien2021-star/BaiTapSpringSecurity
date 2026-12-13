package vn.iotstar.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.iotstar.dto.ForgotPasswordDTO;
import vn.iotstar.dto.OtpVerifyDTO;
import vn.iotstar.dto.RegisterDTO;
import vn.iotstar.dto.ResetPasswordDTO;
import vn.iotstar.service.AuthService;

@Controller
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @GetMapping("/login")
    public String login() {
        return "auth/login";
    }

    @GetMapping("/register")
    public String showRegister(Model model) {
        if (!model.containsAttribute("registerDto")) {
            model.addAttribute("registerDto", new RegisterDTO());
        }
        return "auth/register";
    }

    @PostMapping("/register")
    public String handleRegister(
            @Valid @ModelAttribute("registerDto") RegisterDTO dto,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (result.hasErrors()) {
            return "auth/register";
        }
        try {
            String devOtp = authService.register(dto);
            redirectAttributes.addAttribute("email", dto.getEmail().trim().toLowerCase());
            if (devOtp != null) {
                redirectAttributes.addFlashAttribute("devOtpHint",
                        "SMTP chưa cấu hình Gmail thật. Mã OTP test của bạn là: " + devOtp);
            } else {
                redirectAttributes.addFlashAttribute("infoMessage",
                        "Mã OTP đã được gửi tới email " + dto.getEmail());
            }
            return "redirect:/verify-otp";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            return "auth/register";
        }
    }

    @GetMapping("/verify-otp")
    public String showVerifyOtp(@RequestParam(required = false) String email, Model model) {
        if (!model.containsAttribute("otpDto")) {
            OtpVerifyDTO dto = new OtpVerifyDTO();
            dto.setEmail(email);
            model.addAttribute("otpDto", dto);
        }
        return "auth/verify-otp";
    }

    @PostMapping("/verify-otp")
    public String handleVerifyOtp(
            @Valid @ModelAttribute("otpDto") OtpVerifyDTO dto,
            BindingResult result,
            Model model
    ) {
        if (result.hasErrors()) {
            return "auth/verify-otp";
        }
        try {
            authService.verifyRegisterOtp(dto);
            return "redirect:/login?verified=true";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            return "auth/verify-otp";
        }
    }

    @PostMapping("/register/resend-otp")
    public String resendOtp(@RequestParam String email, RedirectAttributes redirectAttributes) {
        try {
            String devOtp = authService.resendRegisterOtp(email);
            redirectAttributes.addAttribute("email", email.trim().toLowerCase());
            if (devOtp != null) {
                redirectAttributes.addFlashAttribute("devOtpHint",
                        "SMTP chưa cấu hình Gmail thật. Mã OTP mới của bạn là: " + devOtp);
            } else {
                redirectAttributes.addFlashAttribute("infoMessage", "Đã gửi lại mã OTP mới vào email.");
            }
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addAttribute("email", email);
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/verify-otp";
    }

    @GetMapping("/forgot-password")
    public String showForgotPassword(Model model) {
        if (!model.containsAttribute("forgotDto")) {
            model.addAttribute("forgotDto", new ForgotPasswordDTO());
        }
        return "auth/forgot-password";
    }

    @PostMapping("/forgot-password")
    public String handleForgotPassword(
            @Valid @ModelAttribute("forgotDto") ForgotPasswordDTO dto,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (result.hasErrors()) {
            return "auth/forgot-password";
        }
        try {
            String devOtp = authService.sendForgotPasswordOtp(dto);
            redirectAttributes.addAttribute("email", dto.getEmail().trim().toLowerCase());
            if (devOtp != null) {
                redirectAttributes.addFlashAttribute("devOtpHint",
                        "SMTP chưa cấu hình Gmail thật. Mã OTP đặt lại mật khẩu là: " + devOtp);
            } else {
                redirectAttributes.addFlashAttribute("infoMessage",
                        "Mã OTP đặt lại mật khẩu đã được gửi tới email của bạn.");
            }
            return "redirect:/reset-password";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            return "auth/forgot-password";
        }
    }

    @GetMapping("/reset-password")
    public String showResetPassword(@RequestParam(required = false) String email, Model model) {
        if (!model.containsAttribute("resetDto")) {
            ResetPasswordDTO dto = new ResetPasswordDTO();
            dto.setEmail(email);
            model.addAttribute("resetDto", dto);
        }
        return "auth/reset-password";
    }

    @PostMapping("/reset-password")
    public String handleResetPassword(
            @Valid @ModelAttribute("resetDto") ResetPasswordDTO dto,
            BindingResult result,
            Model model
    ) {
        if (result.hasErrors()) {
            return "auth/reset-password";
        }
        try {
            authService.resetPassword(dto);
            return "redirect:/login?reset=true";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            return "auth/reset-password";
        }
    }
}
