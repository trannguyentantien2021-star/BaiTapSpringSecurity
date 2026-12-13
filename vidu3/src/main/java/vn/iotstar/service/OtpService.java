package vn.iotstar.service;

import vn.iotstar.entity.OtpType;
import vn.iotstar.entity.User;

public interface OtpService {
    String generateAndSaveOtp(String email, OtpType type, User user);

    void verifyOtp(String email, String code, OtpType type);
}
