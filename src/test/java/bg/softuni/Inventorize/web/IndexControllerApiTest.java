package bg.softuni.Inventorize.web;

import bg.softuni.Inventorize.business.model.Business;
import bg.softuni.Inventorize.business.service.BusinessService;
import bg.softuni.Inventorize.security.UserData;
import bg.softuni.Inventorize.user.model.User;
import bg.softuni.Inventorize.user.model.UserRole;
import bg.softuni.Inventorize.user.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.MethodParameter;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.hamcrest.Matchers.instanceOf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class IndexControllerApiTest {

    @Mock
    private UserService userService;

    @Mock
    private BusinessService businessService;

    @InjectMocks
    private IndexController indexController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(indexController)
                .setCustomArgumentResolvers(new TestUserDataArgumentResolver())
                .setViewResolvers((viewName, locale) -> (model, request, response) -> { })
                .build();
    }

    @Test
    void getIndexEndpoint_shouldReturn200OkAndIndexView () throws Exception {
        MockHttpServletRequestBuilder httpRequest = get("/");

        mockMvc.perform(httpRequest)
                .andExpect(view().name("index"))
                .andExpect(status().isOk());
    }

    @Test
    void getLoginEndpoint_shouldReturn200OkAndLoginView () throws Exception {
        MockHttpServletRequestBuilder httpRequest = get("/login");

        mockMvc.perform(httpRequest)
                .andExpect(view().name("login"))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("loginRequest"))
                .andExpect(model().attribute("loginRequest", instanceOf(bg.softuni.Inventorize.web.dto.LoginRequest.class)));
    }

    @Test
    void getLoginWithErrorParam_shouldReturnLoginViewWithErrorMessage() throws Exception {
        mockMvc.perform(get("/login").param("error", "true"))
                .andExpect(status().isOk())
                .andExpect(view().name("login"))
                .andExpect(model().attribute("errorMessage", "Incorrect username or password"));
    }

    @Test
    void getRegisterEndpoint_shouldReturn200OkAndRegisterView () throws Exception {
        MockHttpServletRequestBuilder httpRequest = get("/register");

        mockMvc.perform(httpRequest)
                .andExpect(view().name("register"))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("registerRequest"))
                .andExpect(model().attribute("registerRequest", instanceOf(bg.softuni.Inventorize.web.dto.RegisterRequest.class)));
    }

    @Test
    void postRegister_shouldReturn302FoundAndRedirectToLoginAndInvokeRegisterServiceMethod () throws Exception {
        MockHttpServletRequestBuilder httpRequest = post("/register")
                .formField("username", "admin")
                .formField("password", "adminx")
                .formField("firstName", "valentin")
                .formField("lastName", "stoyanov")
                .formField("email", "inventorize@gmail.com")
                .with(csrf());

        mockMvc.perform(httpRequest)
                .andExpect(status().isOk())
                .andExpect(view().name("redirect:/login"));
        verify(userService).register(any());
    }

    @Test
    void postRegisterWithInvalidFormData_shouldReturn200OkAndShowRegisterViewAndRegisterServiceMethodIsNeverInvoked () throws Exception {
        MockHttpServletRequestBuilder httpRequest = post("/register")
                .formField("username", "admin")
                .formField("password", "")
                .formField("firstName", "valentin")
                .formField("lastName", "stoyanov")
                .formField("email", "inventorize@gmail.com")
                .with(csrf());

        mockMvc.perform(httpRequest)
                .andExpect(status().isOk())
                .andExpect(view().name("register"))
                .andExpect(model().attributeExists("registerRequest"));
        verify(userService, never()).register(any());
    }

    @Test
    void getHomeEndpoint_shouldReturn200OkAndHomeView() throws Exception {
        UUID userId = UUID.randomUUID();
        UUID businessId = UUID.randomUUID();

        Business business = new Business();
        business.setId(businessId);
        UserData principal = new UserData(userId, "valentin", "password", "test@example.com", UserRole.MANAGER, business);

        User user = new User();
        user.setId(userId);
        user.setBusiness(business);
        user.setRole(UserRole.MANAGER);

        when(userService.getById(userId)).thenReturn(user);
        when(businessService.getById(businessId)).thenReturn(business);

        mockMvc.perform(get("/home").requestAttr("testUserData", principal))
                .andExpect(status().isOk())
                .andExpect(view().name("home"))
                .andExpect(model().attribute("user", user))
                .andExpect(model().attribute("business", business));

        verify(userService).getById(userId);
        verify(businessService).getById(businessId);
    }

    private static class TestUserDataArgumentResolver implements HandlerMethodArgumentResolver {
        @Override
        public boolean supportsParameter(MethodParameter parameter) {
            return parameter.getParameterType().equals(UserData.class);
        }

        @Override
        public Object resolveArgument(MethodParameter parameter,
                                      ModelAndViewContainer mavContainer,
                                      NativeWebRequest webRequest,
                                      WebDataBinderFactory binderFactory) {
            return webRequest.getAttribute("testUserData", NativeWebRequest.SCOPE_REQUEST);
        }
    }
}
