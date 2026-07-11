package bg.softuni.Inventorize.web;

import bg.softuni.Inventorize.business.model.Business;
import bg.softuni.Inventorize.business.model.BusinessType;
import bg.softuni.Inventorize.business.service.BusinessService;
import bg.softuni.Inventorize.security.UserData;
import bg.softuni.Inventorize.user.model.User;
import bg.softuni.Inventorize.user.model.UserRole;
import bg.softuni.Inventorize.user.service.UserService;
import bg.softuni.Inventorize.web.dto.EditBusinessRequest;
import bg.softuni.Inventorize.web.dto.NewBusinessRequest;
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
class BusinessControllerApiTest {

    @Mock
    private UserService userService;

    @Mock
    private BusinessService businessService;

    @InjectMocks
    private BusinessController businessController;

    private UUID userId;
    private UUID businessId;
    private Business business;
    private UserData principal;
    private User user;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        businessId = UUID.randomUUID();
        business = Business.builder().id(businessId).name("Biz").businessType(BusinessType.RETAIL).build();
        principal = new UserData(userId, "manager", "pass", "m@x.com", UserRole.MANAGER, business);
        user = User.builder().id(userId).business(business).role(UserRole.MANAGER).build();
        mockMvc = MockMvcBuilders
                .standaloneSetup(businessController)
                .setCustomArgumentResolvers(new TestUserDataArgumentResolver())
                .setViewResolvers((viewName, locale) -> (model, request, response) -> { })
                .build();
    }

    @Test
    void getBusinessesPage_shouldReturnBusinessesView() throws Exception {
        when(businessService.getAllBusinesses(0)).thenReturn(new PageImpl<>(List.of(business)));
        when(userService.getById(userId)).thenReturn(user);

        mockMvc.perform(get("/businesses").requestAttr("testUserData", principal))
                .andExpect(status().isOk())
                .andExpect(view().name("businesses"))
                .andExpect(model().attributeExists("businesses"));
        verify(businessService).getAllBusinesses(0);
    }

    @Test
    void getCreateBusinessPage_shouldReturnNewBusinessView() throws Exception {
        when(userService.userHasBusiness("manager")).thenReturn(false);

        mockMvc.perform(get("/businesses/new").requestAttr("testUserData", principal))
                .andExpect(status().isOk())
                .andExpect(view().name("new-business"))
                .andExpect(model().attributeExists("newBusinessRequest", "hasBusiness"));
    }

    @Test
    void getEditPage_shouldReturnEditBusinessView() throws Exception {
        when(businessService.getById(businessId)).thenReturn(business);

        mockMvc.perform(get("/businesses/{id}/edit", businessId))
                .andExpect(status().isOk())
                .andExpect(view().name("edit-business"))
                .andExpect(model().attributeExists("editBusinessRequest", "business"));
    }

    @Test
    void createBusiness_withValidRequest_shouldRedirectHome() throws Exception {
        mockMvc.perform(post("/businesses/new")
                        .with(csrf())
                        .requestAttr("testUserData", principal)
                        .formField("name", "My Store")
                        .formField("type", "RETAIL")
                        .formField("address", "Mladost Sofia")
                        .formField("phoneNumber", "0888888888")
                        .formField("email", "store@example.com"))
                .andExpect(status().isOk())
                .andExpect(view().name("redirect:/home"));
        verify(businessService).createBusiness(any(NewBusinessRequest.class), eq("manager"));
    }

    @Test
    void createBusiness_withInvalidRequest_shouldReturnForm() throws Exception {
        when(userService.userHasBusiness("manager")).thenReturn(true);

        mockMvc.perform(post("/businesses/new")
                        .with(csrf())
                        .requestAttr("testUserData", principal)
                        .formField("name", "AB")
                        .formField("email", "badmail"))
                .andExpect(status().isOk())
                .andExpect(view().name("new-business"));
        verify(businessService, never()).createBusiness(any(), any());
    }

    @Test
    void editBusiness_withValidRequest_shouldRedirectHome() throws Exception {
        mockMvc.perform(put("/businesses/{id}/edit", businessId)
                        .with(csrf())
                        .formField("address", "Address Sofia")
                        .formField("phoneNumber", "0888888888")
                        .formField("email", "edited@example.com"))
                .andExpect(status().isOk())
                .andExpect(view().name("redirect:/home"));
        verify(businessService).updateBusiness(any(EditBusinessRequest.class), eq(businessId));
    }

    @Test
    void editBusiness_withInvalidRequest_shouldReturnForm() throws Exception {
        when(businessService.getById(businessId)).thenReturn(business);

        mockMvc.perform(put("/businesses/{id}/edit", businessId)
                        .with(csrf())
                        .formField("address", "a")
                        .formField("phoneNumber", "1")
                        .formField("email", "badmail"))
                .andExpect(status().isOk())
                .andExpect(view().name("edit-business"));
        verify(businessService, never()).updateBusiness(any(), any());
    }

    @Test
    void getEmployeesPage_shouldReturnEmployeesView() throws Exception {
        when(userService.getAllEmployees(0, businessId)).thenReturn(new PageImpl<>(List.of(user)));
        when(userService.getById(userId)).thenReturn(user);

        mockMvc.perform(get("/businesses/{id}/employees", businessId).requestAttr("testUserData", principal))
                .andExpect(status().isOk())
                .andExpect(view().name("employees"))
                .andExpect(model().attributeExists("employees"));
    }

    @Test
    void deleteEmployee_shouldRedirectToEmployees() throws Exception {
        UUID employeeId = UUID.randomUUID();

        mockMvc.perform(delete("/businesses/{businessId}/employees/{employeeId}", businessId, employeeId).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("redirect:/businesses/" + businessId + "/employees"));
        verify(userService).delete(employeeId);
    }

    @Test
    void toggleNotifications_shouldRedirectHome() throws Exception {
        mockMvc.perform(post("/businesses/{id}/toggle-notifications", businessId).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("redirect:/home"));
        verify(businessService).toggleNotifications(businessId);
    }

    @Test
    void toggleRestock_shouldRedirectHome() throws Exception {
        mockMvc.perform(post("/businesses/{id}/toggle-restock", businessId).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("redirect:/home"));
        verify(businessService).toggleRestock(businessId);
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
