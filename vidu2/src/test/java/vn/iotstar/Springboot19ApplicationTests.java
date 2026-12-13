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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("h2")
class Springboot19ApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserMapper userMapper;

    @Test
    void mapperMapsUserToDto() {
        User user = userRepository.findByUsername("demo_user").orElseThrow();
        UserDTO dto = userMapper.toDTO(user);
        assertThat(dto.getUsername()).isEqualTo("demo_user");
        assertThat(dto.getFullName()).isEqualTo("Demo User");
        assertThat(dto.getRoleName()).isEqualTo("ROLE_USER");
    }

    @Test
    void loginWithUsernameSucceeds() throws Exception {
        mockMvc.perform(formLogin("/login").user("username", "demo_user").password("DemoUser26!Lab"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));

        mockMvc.perform(formLogin("/login").user("username", "demo_admin").password("DemoAdmin26!Lab"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));
    }

    @Test
    void loginWithEmailSucceeds() throws Exception {
        mockMvc.perform(formLogin("/login").user("username", "demo.user@example.com").password("DemoUser26!Lab"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));

        mockMvc.perform(formLogin("/login").user("username", "demo.admin@example.com").password("DemoAdmin26!Lab"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));
    }
}
