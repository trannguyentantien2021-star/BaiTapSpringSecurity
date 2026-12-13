package vn.iotstar.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.iotstar.dto.ProductDTO;
import vn.iotstar.security.CustomUserDetails;
import vn.iotstar.service.ProductService;
import vn.iotstar.service.UserService;

@Controller
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;
    private final UserService userService;

    private boolean isAdmin(CustomUserDetails principal) {
        return principal.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equalsIgnoreCase(a.getAuthority()));
    }

    @GetMapping
    public String listProducts(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(required = false) Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @AuthenticationPrincipal CustomUserDetails principal,
            Model model
    ) {
        boolean admin = isAdmin(principal);
        Long filterUserId = admin ? userId : principal.getId();

        Page<ProductDTO> productPage = productService.searchProducts(keyword, filterUserId, page, size);
        long myProductCount = productService.countProductsByUser(principal.getId());

        model.addAttribute("productPage", productPage);
        model.addAttribute("keyword", keyword);
        model.addAttribute("selectedUserId", filterUserId);
        model.addAttribute("isAdmin", admin);
        model.addAttribute("totalProducts", productService.countProducts());
        model.addAttribute("myProductCount", myProductCount);
        if (admin) {
            model.addAttribute("allUsers", userService.findAll());
        }
        return "products/list";
    }

    @GetMapping("/new")
    public String showCreateForm(
            @AuthenticationPrincipal CustomUserDetails principal,
            Model model
    ) {
        boolean admin = isAdmin(principal);
        ProductDTO dto = new ProductDTO();
        dto.setUserId(principal.getId());
        dto.setQuantity(1);
        model.addAttribute("productDto", dto);
        model.addAttribute("isEdit", false);
        model.addAttribute("isAdmin", admin);
        if (admin) {
            model.addAttribute("allUsers", userService.findAll());
        }
        return "products/form";
    }

    @PostMapping
    public String createProduct(
            @Valid @ModelAttribute("productDto") ProductDTO dto,
            BindingResult result,
            @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
            @AuthenticationPrincipal CustomUserDetails principal,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        boolean admin = isAdmin(principal);
        if (result.hasErrors()) {
            model.addAttribute("isEdit", false);
            model.addAttribute("isAdmin", admin);
            if (admin) {
                model.addAttribute("allUsers", userService.findAll());
            }
            return "products/form";
        }
        try {
            Long ownerId = (admin && dto.getUserId() != null) ? dto.getUserId() : principal.getId();
            productService.createProduct(dto, ownerId, imageFile);
            redirectAttributes.addFlashAttribute("successMessage", "Thêm sản phẩm thành công!");
            return "redirect:/products";
        } catch (IllegalArgumentException | IllegalStateException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("isEdit", false);
            model.addAttribute("isAdmin", admin);
            if (admin) {
                model.addAttribute("allUsers", userService.findAll());
            }
            return "products/form";
        }
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails principal,
            Model model
    ) {
        boolean admin = isAdmin(principal);
        ProductDTO dto = productService.findById(id);
        if (!admin && !dto.getUserId().equals(principal.getId())) {
            return "redirect:/access-denied";
        }
        model.addAttribute("productDto", dto);
        model.addAttribute("isEdit", true);
        model.addAttribute("isAdmin", admin);
        if (admin) {
            model.addAttribute("allUsers", userService.findAll());
        }
        return "products/form";
    }

    @PostMapping("/{id}")
    public String updateProduct(
            @PathVariable Long id,
            @Valid @ModelAttribute("productDto") ProductDTO dto,
            BindingResult result,
            @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
            @AuthenticationPrincipal CustomUserDetails principal,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        boolean admin = isAdmin(principal);
        if (result.hasErrors()) {
            dto.setId(id);
            model.addAttribute("isEdit", true);
            model.addAttribute("isAdmin", admin);
            if (admin) {
                model.addAttribute("allUsers", userService.findAll());
            }
            return "products/form";
        }
        try {
            productService.updateProduct(id, dto, principal.getId(), admin, imageFile);
            redirectAttributes.addFlashAttribute("successMessage", "Cập nhật sản phẩm thành công!");
            return "redirect:/products";
        } catch (IllegalArgumentException | IllegalStateException ex) {
            dto.setId(id);
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("isEdit", true);
            model.addAttribute("isAdmin", admin);
            if (admin) {
                model.addAttribute("allUsers", userService.findAll());
            }
            return "products/form";
        }
    }

    @PostMapping("/{id}/delete")
    public String deleteProduct(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails principal,
            RedirectAttributes redirectAttributes
    ) {
        try {
            productService.deleteProduct(id, principal.getId(), isAdmin(principal));
            redirectAttributes.addFlashAttribute("successMessage", "Đã xóa sản phẩm!");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/products";
    }
}
