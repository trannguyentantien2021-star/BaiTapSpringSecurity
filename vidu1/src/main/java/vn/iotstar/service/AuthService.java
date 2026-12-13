package vn.iotstar.service;

import vn.iotstar.dto.UserDTO;

import java.util.Optional;

public interface AuthService {
    Optional<UserDTO> findUserByEmail(String email);
}
