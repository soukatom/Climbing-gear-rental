package cz.cvut.fit.soukatom.controller;

import cz.cvut.fit.soukatom.config.MyUserDetails;
import cz.cvut.fit.soukatom.config.SecurityConfig;
import cz.cvut.fit.soukatom.entity.User;
import cz.cvut.fit.soukatom.repository.UserRepository;
import cz.cvut.fit.soukatom.service.UserService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserController.class)
@Import(SecurityConfig.class)
public class UserControllerTest {
    @Autowired
    MockMvc mockMvc;
    @MockitoBean
    UserService userService;
    @MockitoBean
    UserRepository userRepository;

    private MyUserDetails createCustomerDetails(Long id) {
        User u = new User();
        u.setUserId(id);
        u.setEmail("jan.novak@email.com");
        u.setPassword("x");
        u.setRole(User.UserRole.ROLE_CUSTOMER);
        return new MyUserDetails(u);
    }

    @Test
    @DisplayName("DELETE unsigned user -> 401")
    void anonymousCannotDelete() throws Exception {
        mockMvc.perform(delete("/api/users/0"))
                .andExpect(status().isUnauthorized());

        verify(userService, never()).delete(anyLong());
    }

    @Test
    @DisplayName("DELETE other user -> 403")
    void userCannotDeleteOtherUser() throws Exception {
        mockMvc.perform(delete("/api/users/0").with(user(createCustomerDetails(2L))))
                .andExpect(status().isForbidden());

        verify(userService, never()).delete(anyLong());
    }

    @Test
    @DisplayName("DELETE own account -> 204")
    void userCannotDeleteOwnAccount() throws Exception {
        mockMvc.perform(delete("/api/users/0").with(user(createCustomerDetails(0L))))
                .andExpect(status().isNoContent());
    }
}
