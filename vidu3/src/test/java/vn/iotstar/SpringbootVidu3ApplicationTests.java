package vn.iotstar;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import vn.iotstar.config.SecurityConfig;
import vn.iotstar.dto.ForgotPasswordDTO;
import vn.iotstar.dto.OtpVerifyDTO;
import vn.iotstar.dto.ProductDTO;
import vn.iotstar.dto.RegisterDTO;
import vn.iotstar.dto.ResetPasswordDTO;
import vn.iotstar.dto.UserDTO;
import vn.iotstar.entity.OtpToken;
import vn.iotstar.entity.OtpType;
import vn.iotstar.entity.User;
import vn.iotstar.mapper.ProductMapper;
import vn.iotstar.mapper.UserMapper;
import vn.iotstar.repository.OtpTokenRepository;
import vn.iotstar.repository.ProductRepository;
import vn.iotstar.repository.UserRepository;
import vn.iotstar.service.AuthService;
import vn.iotstar.service.ProductService;
import vn.iotstar.service.UserService;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("h2")
class SpringbootVidu3ApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AuthService authService;

    @Autowired
    private UserService userService;

    @Autowired
    private ProductService productService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private OtpTokenRepository otpTokenRepository;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private ProductMapper productMapper;

    @Test
    void loginSavesUserInHttpSessionAndSupportsUsernameOrEmail() throws Exception {
        MvcResult adminLogin = mockMvc.perform(
                        formLogin("/login").user("login", "demo.admin@example.com").password("DemoAdmin26!Lab"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dashboard"))
                .andReturn();

        mockMvc.perform(
                        formLogin("/login").user("login", "demo_admin").password("DemoAdmin26!Lab"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dashboard"));

        MvcResult userLogin = mockMvc.perform(
                        formLogin("/login").user("login", "demo_user").password("DemoUser26!Lab"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/products"))
                .andReturn();
        MockHttpSession userSession = (MockHttpSession) userLogin.getRequest().getSession(false);
        assertThat(userSession).isNotNull();
        UserDTO sessionRegularUser = (UserDTO) userSession.getAttribute(SecurityConfig.SESSION_USER_KEY);
        assertThat(sessionRegularUser).isNotNull();
        assertThat(sessionRegularUser.getRoleName()).isEqualTo("USER");

        mockMvc.perform(
                        formLogin("/login").user("login", "demo.user@example.com").password("DemoUser26!Lab"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/products"));

        MockHttpSession session = (MockHttpSession) adminLogin.getRequest().getSession(false);
        assertThat(session).isNotNull();
        UserDTO sessionUser = (UserDTO) session.getAttribute(SecurityConfig.SESSION_USER_KEY);
        assertThat(sessionUser).isNotNull();
        assertThat(sessionUser.getRoleName()).isEqualTo("ADMIN");

        mockMvc.perform(get("/users").session(session))
                .andExpect(status().isOk());
        mockMvc.perform(get("/users/new").session(session))
                .andExpect(status().isOk());
        mockMvc.perform(get("/dashboard").session(session))
                .andExpect(status().isOk());
        mockMvc.perform(get("/products").session(session))
                .andExpect(status().isOk());
        mockMvc.perform(get("/products/new").session(session))
                .andExpect(status().isOk());
        mockMvc.perform(get("/").session(session))
                .andExpect(status().isOk());
        mockMvc.perform(get("/register"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/forgot-password"))
                .andExpect(status().isOk());
    }

    @Test
    void registerVerifyOtpAndForgotPasswordFlowWorks() {
        RegisterDTO reg = new RegisterDTO("newuser99", "newuser99@gmail.com", "Người Dùng Mới", "123456", "123456");
        authService.register(reg);

        User saved = userRepository.findByUsernameIgnoreCase("newuser99").orElseThrow();
        assertThat(saved.isEnabled()).isFalse();

        OtpToken regOtp = otpTokenRepository
                .findTopByEmailIgnoreCaseAndTypeAndUsedFalseOrderByIdDesc("newuser99@gmail.com", OtpType.REGISTER)
                .orElseThrow();
        authService.verifyRegisterOtp(new OtpVerifyDTO("newuser99@gmail.com", regOtp.getCode()));

        User enabledUser = userRepository.findByUsernameIgnoreCase("newuser99").orElseThrow();
        assertThat(enabledUser.isEnabled()).isTrue();

        authService.sendForgotPasswordOtp(new ForgotPasswordDTO("newuser99@gmail.com"));
        OtpToken resetOtp = otpTokenRepository
                .findTopByEmailIgnoreCaseAndTypeAndUsedFalseOrderByIdDesc("newuser99@gmail.com", OtpType.FORGOT_PASSWORD)
                .orElseThrow();

        authService.resetPassword(new ResetPasswordDTO("newuser99@gmail.com", resetOtp.getCode(), "654321", "654321"));
    }

    @Test
    void productCrudPaginationAndCountByUserWork() {
        User user01 = userRepository.findByUsernameIgnoreCase("demo_user").orElseThrow();
        long beforeCount = productService.countProductsByUser(user01.getId());

        ProductDTO created = productService.createProduct(
                ProductDTO.builder()
                        .name("Tai nghe Sony WH-1000XM5")
                        .description("Chống ồn chủ động")
                        .price(new BigDecimal("6990000"))
                        .quantity(5)
                        .build(),
                user01.getId(),
                null
        );

        assertThat(created.getId()).isNotNull();
        assertThat(productService.countProductsByUser(user01.getId())).isEqualTo(beforeCount + 1);
        assertThat(productService.searchProducts("Sony", user01.getId(), 0, 5).getTotalElements()).isEqualTo(1);
        assertThat(userService.searchUsers("demo_user", 0, 5).getTotalElements()).isGreaterThanOrEqualTo(1);
    }

    @Test
    void mapStructMappersConvertBothWays() {
        User user = userRepository.findByUsernameOrEmailWithRole("demo_user").orElseThrow();
        UserDTO userDto = userMapper.toDto(user);
        User mappedUser = userMapper.toEntity(userDto);
        assertThat(mappedUser.getUsername()).isEqualTo(user.getUsername());
        assertThat(userDto.getRoleName()).isEqualTo("USER");

        Long firstProductId = productRepository.findAll().getFirst().getId();
        var product = productRepository.findByIdWithUser(firstProductId).orElseThrow();
        ProductDTO pDto = productMapper.toDto(product);
        var mappedProduct = productMapper.toEntity(pDto);
        assertThat(mappedProduct.getName()).isEqualTo(product.getName());
        assertThat(pDto.getUserId()).isEqualTo(product.getUser().getId());
    }
}
