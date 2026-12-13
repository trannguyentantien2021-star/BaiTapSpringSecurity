package vn.iotstar.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import vn.iotstar.dto.ProductDTO;
import vn.iotstar.entity.Product;
import vn.iotstar.entity.User;
import vn.iotstar.mapper.ProductMapper;
import vn.iotstar.repository.ProductRepository;
import vn.iotstar.repository.UserRepository;
import vn.iotstar.service.CloudinaryService;
import vn.iotstar.service.ProductService;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final ProductMapper productMapper;
    private final CloudinaryService cloudinaryService;

    @Override
    @Transactional(readOnly = true)
    public Page<ProductDTO> searchProducts(String keyword, Long userId, int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), size, Sort.by(Sort.Direction.DESC, "id"));
        String cleanKeyword = StringUtils.hasText(keyword) ? keyword.trim() : null;
        if (userId != null) {
            return productRepository.searchProductsByUser(userId, cleanKeyword, pageable)
                    .map(productMapper::toDto);
        }
        return productRepository.searchProducts(cleanKeyword, pageable)
                .map(productMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductDTO findById(Long id) {
        Product product = productRepository.findByIdWithUser(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy sản phẩm ID: " + id));
        return productMapper.toDto(product);
    }

    @Override
    @Transactional
    public ProductDTO createProduct(ProductDTO dto, Long ownerUserId, MultipartFile imageFile) {
        User owner = userRepository.findById(ownerUserId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy user sở hữu sản phẩm."));

        Product product = productMapper.toEntity(dto);
        product.setName(dto.getName().trim());
        product.setUser(owner);

        String uploadedUrl = cloudinaryService.uploadImage(imageFile, "products");
        if (StringUtils.hasText(uploadedUrl)) {
            product.setImageUrl(uploadedUrl);
        } else if (!StringUtils.hasText(product.getImageUrl())) {
            product.setImageUrl("/images/product-default.svg");
        }

        return productMapper.toDto(productRepository.save(product));
    }

    @Override
    @Transactional
    public ProductDTO updateProduct(Long id, ProductDTO dto, Long requesterId, boolean isAdmin, MultipartFile imageFile) {
        Product existing = productRepository.findByIdWithUser(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy sản phẩm ID: " + id));

        if (!isAdmin && !existing.getUser().getId().equals(requesterId)) {
            throw new AccessDeniedException("Bạn không có quyền sửa sản phẩm của người khác.");
        }

        String oldImageUrl = existing.getImageUrl();
        productMapper.updateEntityFromDto(dto, existing);
        existing.setName(dto.getName().trim());

        if (isAdmin && dto.getUserId() != null && !dto.getUserId().equals(existing.getUser().getId())) {
            User newOwner = userRepository.findById(dto.getUserId())
                    .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy user chủ sở hữu mới."));
            existing.setUser(newOwner);
        }

        String uploadedUrl = cloudinaryService.uploadImage(imageFile, "products");
        if (StringUtils.hasText(uploadedUrl)) {
            existing.setImageUrl(uploadedUrl);
        } else if (!StringUtils.hasText(existing.getImageUrl())) {
            existing.setImageUrl(oldImageUrl);
        }

        return productMapper.toDto(productRepository.save(existing));
    }

    @Override
    @Transactional
    public void deleteProduct(Long id, Long requesterId, boolean isAdmin) {
        Product existing = productRepository.findByIdWithUser(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy sản phẩm để xóa."));

        if (!isAdmin && !existing.getUser().getId().equals(requesterId)) {
            throw new AccessDeniedException("Bạn không có quyền xóa sản phẩm của người khác.");
        }

        productRepository.delete(existing);
    }

    @Override
    @Transactional(readOnly = true)
    public long countProducts() {
        return productRepository.count();
    }

    @Override
    @Transactional(readOnly = true)
    public long countProductsByUser(Long userId) {
        return productRepository.countByUserId(userId);
    }
}
