package sumdu.edu.ua.travel.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.actuate.health.HealthEndpoint;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.util.ReflectionTestUtils;
import sumdu.edu.ua.travel.config.PlannerInfo;
import sumdu.edu.ua.travel.domain.AppUser;
import sumdu.edu.ua.travel.domain.Role;
import sumdu.edu.ua.travel.security.AppUserPrincipal;
import sumdu.edu.ua.travel.security.AppUserDetailsService;
import sumdu.edu.ua.travel.security.SecurityConfig;
import sumdu.edu.ua.travel.service.LocationService;
import sumdu.edu.ua.travel.service.NotFoundException;
import sumdu.edu.ua.travel.service.PlanService;
import sumdu.edu.ua.travel.service.UserService;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest
@Import(SecurityConfig.class)
class AccessRulesTest {

    @Autowired
    private MockMvc mvc;

    @MockBean
    private PlanService plans;
    @MockBean
    private LocationService locations;
    @MockBean
    private UserService users;
    @MockBean
    private PlannerInfo info;
    @MockBean
    private HealthEndpoint health;
    @MockBean
    private AppUserDetailsService userDetails;

    @Test
    void guestSeesPublicPlans() throws Exception {
        when(plans.searchPublic(any(), anyInt())).thenReturn(Page.empty());
        mvc.perform(get("/plans/public")).andExpect(status().isOk()).andExpect(view().name("plans/list"));
    }

    @Test
    void guestIsSentToLoginForOwnPlans() throws Exception {
        mvc.perform(get("/my/plans").accept("text/html"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    void guestCanNotCreatePlan() throws Exception {
        mvc.perform(get("/plans/new").accept("text/html")).andExpect(status().is3xxRedirection());
    }

    private static AppUserPrincipal principal(Role role) {
        AppUser u = new AppUser(role == Role.ADMIN ? "admin" : "olena", "x", null, role);
        ReflectionTestUtils.setField(u, "id", role == Role.ADMIN ? 1L : 2L);
        return new AppUserPrincipal(u);
    }

    @Test
    void userCanOpenNewPlanForm() throws Exception {
        mvc.perform(get("/plans/new").with(user(principal(Role.USER)))).andExpect(status().isOk()).andExpect(view().name("plans/form"));
    }

    @Test
    @WithMockUser(roles = "USER")
    void userCanNotOpenAdminPages() throws Exception {
        mvc.perform(get("/admin/users")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "USER")
    void userCanNotChangeRoles() throws Exception {
        mvc.perform(post("/admin/users/2/role").param("role", "ADMIN").with(csrf())).andExpect(status().isForbidden());
    }

    @Test
    void adminCanOpenUsers() throws Exception {
        mvc.perform(get("/admin/users").with(user(principal(Role.ADMIN)))).andExpect(status().isOk()).andExpect(view().name("admin/users"));
    }

    @Test
    void unknownPlanGives404Page() throws Exception {
        UUID id = UUID.randomUUID();
        when(plans.getForView(any(), any())).thenThrow(new NotFoundException("План не знайдено"));
        mvc.perform(get("/plans/" + id)).andExpect(status().isNotFound()).andExpect(view().name("error/404"));
    }

    @Test
    @WithMockUser(roles = "USER")
    void postWithoutCsrfIsRejected() throws Exception {
        mvc.perform(post("/plans").param("title", "x")).andExpect(status().isForbidden());
    }
}
