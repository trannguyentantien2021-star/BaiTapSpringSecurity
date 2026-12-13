package vn.iotstar.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import vn.iotstar.dto.UserDTO;
import vn.iotstar.entity.Role;
import vn.iotstar.entity.User;
import vn.iotstar.mapper.UserMapper;
import vn.iotstar.repository.ProductRepository;
import vn.iotstar.repository.RoleRepository;
import vn.iotstar.repository.UserRepository;
import vn.iotstar.service.CloudinaryService;
import vn.iotstar.service.UserService;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final ProductRepository productRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final CloudinaryService cloudinaryService;

    @Override
    @Transactional(readOnly = true)
    public Page<UserDTO> searchUsers(String keyword, int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), size, Sort.by(Sort.Direction.DESC, "id"));
        String cleanKeyword = StringUtils.hasText(keyword) ? keyword.trim() : null;
        return userRepository.searchUsers(cleanKeyword, pageable).map(user -> {
            UserDTO dto = userMapper.toDto(user);
            dto.setProductCount(productRepository.countByUserId(user.getId()));
            return dto;
        });
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserDTO> findAll() {
        return userRepository.findAll(Sort.by("fullName")).stream().map(user -> {
            UserDTO dto = userMapper.toDto(user);
            dto.setProductCount(productRepository.countByUserId(user.getId()));
            return dto;
        }).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public UserDTO findById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy user ID: " + id));
        UserDTO dto = userMapper.toDto(user);
        dto.setProductCount(productRepository.countByUserId(user.getId()));
        return dto;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDTO findByLogin(String login) {
        User user = userRepository.findByUsernameOrEmailWithRole(login)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy user: " + login));
        UserDTO dto = userMapper.toDto(user);
        dto.setProductCount(productRepository.countByUserId(user.getId()));
        return dto;
    }

    @Override
    @Transactional
    public UserDTO createUser(UserDTO dto, MultipartFile avatarFile) {
        String username = dto.getUsername().trim();
        String email = dto.getEmail().trim().toLowerCase();

        if (userRepository.existsByUsernameIgnoreCase(username)) {
            throw new IllegalArgumentException("Username đã tồn tại.");
        }
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException("Email đã tồn tại.");
        }
        if (!StringUtils.hasText(dto.getPassword())) {
            throw new IllegalArgumentException("Vui lòng nhập mật khẩu khi tạo mới user.");
        }

        Role role = roleRepository.findById(dto.getRoleId())
                .orElseThrow(() -> new IllegalArgumentException("Role không hợp lệ."));

        User user = userMapper.toEntity(dto);
        user.setUsername(username);
        user.setEmail(email);
        user.setFullName(dto.getFullName().trim());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setRole(role);

        String uploadedUrl = cloudinaryService.uploadImage(avatarFile, "users");
        if (StringUtils.hasText(uploadedUrl)) {
            user.setImages(uploadedUrl);
        } else if (!StringUtils.hasText(user.getImages())) {
            user.setImages("/images/avatar-default.svg");
        }

        User saved = userRepository.save(user);
        return userMapper.toDto(saved);
    }

    @Override
    @Transactional
    public UserDTO updateUser(Long id, UserDTO dto, MultipartFile avatarFile) {
        User existing = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy user ID: " + id));

        String username = dto.getUsername().trim();
        String email = dto.getEmail().trim().toLowerCase();

        userRepository.findByUsernameIgnoreCase(username)
                .filter(other -> !other.getId().equals(id))
                .ifPresent(other -> {
                    throw new IllegalArgumentException("Username đã được sử dụng bởi tài khoản khác.");
                });

        userRepository.findByEmailIgnoreCase(email)
                .filter(other -> !other.getId().equals(id))
                .ifPresent(other -> {
                    throw new IllegalArgumentException("Email đã được sử dụng bởi tài khoản khác.");
                });

        Role role = roleRepository.findById(dto.getRoleId())
                .orElseThrow(() -> new IllegalArgumentException("Role không hợp lệ."));

        String oldImage = existing.getImages();
        userMapper.updateEntityFromDto(dto, existing);
        existing.setUsername(username);
        existing.setEmail(email);
        existing.setFullName(dto.getFullName().trim());
        existing.setRole(role);

        if (StringUtils.hasText(dto.getPassword())) {
            existing.setPassword(passwordEncoder.encode(dto.getPassword()));
        }

        String uploadedUrl = cloudinaryService.uploadImage(avatarFile, "users");
        if (StringUtils.hasText(uploadedUrl)) {
            existing.setImages(uploadedUrl);
        } else if (!StringUtils.hasText(existing.getImages())) {
            existing.setImages(oldImage);
        }

        User saved = userRepository.save(existing);
        UserDTO result = userMapper.toDto(saved);
        result.setProductCount(productRepository.countByUserId(saved.getId()));
        return result;
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new IllegalArgumentException("Không tìm thấy user để xóa.");
        }
        userRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public long countUsers() {
        return userRepository.count();
    }

    @Override
    @Transactional(readOnly = true)
    public long countEnabledUsers() {
        return userRepository.countByEnabledTrue();
    }
}
