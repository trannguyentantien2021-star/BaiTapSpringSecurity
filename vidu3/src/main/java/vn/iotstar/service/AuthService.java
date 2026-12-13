package vn.iotstar.service;

import vn.iotstar.dto.ForgotPasswordDTO;
import vn.iotstar.dto.OtpVerifyDTO;
import vn.iotstar.dto.RegisterDTO;
import vn.iotstar.dto.ResetPasswordDTO;

public interface AuthService {
    String register(RegisterDTO dto);

    void verifyRegisterOtp(OtpVerifyDTO dto);

    String resendRegisterOtp(String email);

    String sendForgotPasswordOtp(ForgotPasswordDTO dto);

    void resetPassword(ResetPasswordDTO dto);
}
