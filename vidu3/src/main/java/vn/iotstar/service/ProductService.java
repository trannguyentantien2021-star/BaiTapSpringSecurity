package vn.iotstar.service;

import org.springframework.data.domain.Page;
import org.springframework.web.multipart.MultipartFile;
import vn.iotstar.dto.ProductDTO;

public interface ProductService {
    Page<ProductDTO> searchProducts(String keyword, Long userId, int page, int size);

    ProductDTO findById(Long id);

    ProductDTO createProduct(ProductDTO dto, Long ownerUserId, MultipartFile imageFile);

    ProductDTO updateProduct(Long id, ProductDTO dto, Long requesterId, boolean isAdmin, MultipartFile imageFile);

    void deleteProduct(Long id, Long requesterId, boolean isAdmin);

    long countProducts();

    long countProductsByUser(Long userId);
}
