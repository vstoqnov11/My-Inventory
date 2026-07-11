package bg.softuni.Inventorize.web;

import bg.softuni.Inventorize.business.model.Business;
import bg.softuni.Inventorize.business.model.BusinessType;
import bg.softuni.Inventorize.security.UserData;
import bg.softuni.Inventorize.user.model.User;
import bg.softuni.Inventorize.user.model.UserRole;
import bg.softuni.Inventorize.user.service.UserService;
import bg.softuni.Inventorize.web.dto.EditProfileRequest;
import bg.softuni.Inventorize.web.dto.NewEmployeeRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.MethodParameter;
import org.springframework.data.domain.PageImpl;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class UserControllerApiTest {

    @Mock
    private UserService userService;

    @InjectMocks
    private UserController userController;

    private UUID userId;
    private UUID businessId;
    private Business business;
    private User user;
    private UserData principal;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        businessId = UUID.randomUUID();
        business = Business.builder().id(businessId).businessType(BusinessType.RETAIL).build();
        user = User.builder()
                .id(userId)
                .business(business)
                .firstName("Ivan")
                .lastName("Ivanov")
                .email("ivan@example.com")
                .phoneNumber("0888888888")
                .role(UserRole.MANAGER)
                .build();
        principal = new UserData(userId, "manager", "password", "m@x.com", UserRole.MANAGER, business);
        mockMvc = MockMvcBuilders
                .standaloneSetup(userController)
                .setCustomArgumentResolvers(new TestUserDataArgumentResolver())
                .setViewResolvers((viewName, locale) -> (model, request, response) -> { })
                .build();
    }

    @Test
    void getUsersPage_shouldReturnUsersView() throws Exception {
        when(userService.getAllUsers(0)).thenReturn(new PageImpl<>(List.of(user)));
        when(userService.getById(userId)).thenReturn(user);

        mockMvc.perform(get("/users").requestAttr("testUserData", principal))
                .andExpect(status().isOk())
                .andExpect(view().name("users"))
                .andExpect(model().attributeExists("users"));
    }

    @Test
    void getEditProfilePage_shouldReturnEditProfileView() throws Exception {
        when(userService.getById(userId)).thenReturn(user);

        mockMvc.perform(get("/users/{id}/profile", userId))
                .andExpect(status().isOk())
                .andExpect(view().name("edit-profile"))
                .andExpect(model().attributeExists("editRequest"));
    }

    @Test
    void editProfile_valid_shouldRedirectHome() throws Exception {
        mockMvc.perform(put("/users/{id}/profile", userId)
                        .with(csrf())
                        .formField("firstName", "Peter")
                        .formField("lastName", "Petrov")
                        .formField("email", "peter@example.com")
                        .formField("phoneNumber", "0888888888"))
                .andExpect(status().isOk())
                .andExpect(view().name("redirect:/home"));
        verify(userService).updateProfile(any(EditProfileRequest.class), eq(userId));
    }

    @Test
    void editProfile_invalid_shouldReturnEditProfile() throws Exception {
        when(userService.getById(userId)).thenReturn(user);

        mockMvc.perform(put("/users/{id}/profile", userId)
                        .with(csrf())
                        .formField("firstName", "ab")
                        .formField("lastName", "")
                        .formField("email", "badmail")
                        .formField("phoneNumber", "1"))
                .andExpect(status().isOk())
                .andExpect(view().name("edit-profile"));
        verify(userService, never()).updateProfile(any(), any());
    }

    @Test
    void getNewEmployeePage_shouldReturnNewEmployeeView() throws Exception {
        when(userService.getById(userId)).thenReturn(user);

        mockMvc.perform(get("/users/new").requestAttr("testUserData", principal))
                .andExpect(status().isOk())
                .andExpect(view().name("new-employee"))
                .andExpect(model().attributeExists("newEmployeeRequest"));
    }

    @Test
    void newEmployee_valid_shouldRedirectEmployees() throws Exception {
        mockMvc.perform(post("/users/new")
                        .with(csrf())
                        .requestAttr("testUserData", principal)
                        .formField("username", "newuser")
                        .formField("password", "newpass")
                        .formField("firstName", "Nikolay")
                        .formField("lastName", "Nikolov")
                        .formField("email", "new@example.com")
                        .formField("phoneNumber", "0899999999"))
                .andExpect(status().isOk())
                .andExpect(view().name("redirect:/businesses/" + businessId + "/employees"));
        verify(userService).createEmployee(any(NewEmployeeRequest.class), eq(business));
    }

    @Test
    void newEmployee_invalid_shouldReturnNewEmployeePage() throws Exception {
        when(userService.getById(userId)).thenReturn(user);

        mockMvc.perform(post("/users/new")
                        .with(csrf())
                        .requestAttr("testUserData", principal)
                        .formField("username", "ab")
                        .formField("password", "1")
                        .formField("firstName", "")
                        .formField("lastName", "")
                        .formField("email", "invalid")
                        .formField("phoneNumber", "123"))
                .andExpect(status().isOk())
                .andExpect(view().name("new-employee"));
        verify(userService, never()).createEmployee(any(), any());
    }

    private static class TestUserDataArgumentResolver implements HandlerMethodArgumentResolver {
        @Override
        public boolean supportsParameter(MethodParameter parameter) {
            return parameter.getParameterType().equals(UserData.class);
        }

        @Override
        public Object resolveArgument(MethodParameter parameter, ModelAndViewContainer mavContainer, NativeWebRequest webRequest, WebDataBinderFactory binderFactory) {
            return webRequest.getAttribute("testUserData", NativeWebRequest.SCOPE_REQUEST);
        }
    }
}
