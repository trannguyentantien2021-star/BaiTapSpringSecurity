package vn.iotstar.service;

import org.springframework.data.domain.Page;
import org.springframework.web.multipart.MultipartFile;
import vn.iotstar.dto.UserDTO;

import java.util.List;

public interface UserService {
    Page<UserDTO> searchUsers(String keyword, int page, int size);

    List<UserDTO> findAll();

    UserDTO findById(Long id);

    UserDTO findByLogin(String login);

    UserDTO createUser(UserDTO dto, MultipartFile avatarFile);

    UserDTO updateUser(Long id, UserDTO dto, MultipartFile avatarFile);

    void deleteUser(Long id);

    long countUsers();

    long countEnabledUsers();
}
