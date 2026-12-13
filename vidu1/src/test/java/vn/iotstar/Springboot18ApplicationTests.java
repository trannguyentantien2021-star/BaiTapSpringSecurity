package vn.iotstar;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import vn.iotstar.dto.UserDTO;
import vn.iotstar.entity.User;
import vn.iotstar.mapper.UserMapper;
import vn.iotstar.repository.UserRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("h2")
class Springboot18ApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserMapper userMapper;

    @Test
    void contextLoadsAndMapperWorks() {
        User admin = userRepository.findByEmailWithRole("demo.admin@example.com").orElseThrow();
        UserDTO dto = userMapper.toDto(admin);
        assertThat(dto.getEmail()).isEqualTo("demo.admin@example.com");
        assertThat(dto.getRoleName()).isEqualTo("ADMIN");
    }

    @Test
    void loginWithEmailSucceedsForAdminAndUser() throws Exception {
        var adminResult = mockMvc.perform(formLogin("/login").user("email", "demo.admin@example.com").password("DemoAdmin26!Lab"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dashboard"))
                .andReturn();

        mockMvc.perform(get("/dashboard").session((org.springframework.mock.web.MockHttpSession) adminResult.getRequest().getSession(false)))
                .andExpect(status().isOk());

        var userResult = mockMvc.perform(formLogin("/login").user("email", "demo.user@example.com").password("DemoUser26!Lab"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"))
                .andReturn();

        mockMvc.perform(get("/").session((org.springframework.mock.web.MockHttpSession) userResult.getRequest().getSession(false)))
                .andExpect(status().isOk());
    }

    @Test
    void homePageLoadsWithoutAuth() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("IOTSTAR SHOP")));
    }
}
