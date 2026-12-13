package vn.iotstar.controller;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import vn.iotstar.config.SecurityConfig;
import vn.iotstar.dto.UserDTO;
import vn.iotstar.security.CustomUserDetails;
import vn.iotstar.service.ProductService;
import vn.iotstar.service.UserService;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final UserService userService;
    private final ProductService productService;

    @GetMapping("/")
    public String home(
            @AuthenticationPrincipal CustomUserDetails principal,
            HttpSession session,
            Model model
    ) {
        model.addAttribute("totalUsers", userService.countUsers());
        model.addAttribute("totalProducts", productService.countProducts());

        if (principal != null) {
            if (session.getAttribute(SecurityConfig.SESSION_USER_KEY) == null) {
                UserDTO current = userService.findById(principal.getId());
                session.setAttribute(SecurityConfig.SESSION_USER_KEY, current);
            }
            model.addAttribute("myProductCount", productService.countProductsByUser(principal.getId()));
        }
        return "home";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("totalUsers", userService.countUsers());
        model.addAttribute("enabledUsers", userService.countEnabledUsers());
        model.addAttribute("totalProducts", productService.countProducts());
        model.addAttribute("usersWithCounts", userService.findAll());
        return "dashboard";
    }

    @GetMapping("/access-denied")
    public String accessDenied() {
        return "access-denied";
    }
}
