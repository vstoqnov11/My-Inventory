package bg.softuni.Inventorize.web;

import bg.softuni.Inventorize.business.model.Business;
import bg.softuni.Inventorize.business.model.BusinessType;
import bg.softuni.Inventorize.business.service.BusinessService;
import bg.softuni.Inventorize.product.service.ProductService;
import bg.softuni.Inventorize.security.UserData;
import bg.softuni.Inventorize.user.model.User;
import bg.softuni.Inventorize.user.model.UserRole;
import bg.softuni.Inventorize.user.service.UserService;
import bg.softuni.Inventorize.web.dto.UpsertProductRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.MethodParameter;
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
class ProductControllerApiTest {

    @Mock
    private ProductService productService;

    @Mock
    private UserService userService;

    @Mock
    private BusinessService businessService;

    @InjectMocks
    private ProductController productController;

    private UUID userId;
    private UUID businessId;
    private UUID productId;
    private Business business;
    private UserData principal;
    private User user;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        businessId = UUID.randomUUID();
        productId = UUID.randomUUID();
        business = Business.builder().id(businessId).businessType(BusinessType.RETAIL).build();
        principal = new UserData(userId, "manager", "password", "m@x.com", UserRole.MANAGER, business);
        user = User.builder().id(userId).business(business).role(UserRole.MANAGER).build();
        mockMvc = MockMvcBuilders
                .standaloneSetup(productController)
                .setCustomArgumentResolvers(new TestUserDataArgumentResolver())
                .setViewResolvers((viewName, locale) -> (model, request, response) -> { })
                .build();
    }

    @Test
    void getProductsPage_shouldReturnProductsView() throws Exception {
        when(userService.getById(userId)).thenReturn(user);
        when(businessService.getById(businessId)).thenReturn(business);
        when(productService.getAllProducts(businessId)).thenReturn(List.of());

        mockMvc.perform(get("/businesses/{businessId}/products", businessId).requestAttr("testUserData", principal))
                .andExpect(status().isOk())
                .andExpect(view().name("products"))
                .andExpect(model().attributeExists("products"));
    }

    @Test
    void addNewProduct_valid_shouldRedirect() throws Exception {
        mockMvc.perform(post("/businesses/{businessId}/products/new", businessId)
                        .with(csrf())
                        .formField("name", "Laptop")
                        .formField("brand", "Lenovo")
                        .formField("quantity", "10")
                        .formField("minThreshold", "2")
                        .formField("maxThreshold", "20")
                        .formField("price", "1200"))
                .andExpect(status().isOk())
                .andExpect(view().name("redirect:/businesses/" + businessId + "/products"));
        verify(productService).create(any(UpsertProductRequest.class), eq(businessId));
    }

    @Test
    void addNewProduct_invalid_shouldReturnProductsView() throws Exception {
        mockMvc.perform(post("/businesses/{businessId}/products/new", businessId)
                        .with(csrf())
                        .formField("name", "")
                        .formField("brand", "")
                        .formField("quantity", "-1"))
                .andExpect(status().isOk())
                .andExpect(view().name("products"));
        verify(productService, never()).create(any(), any());
    }

    @Test
    void editProduct_valid_shouldRedirect() throws Exception {
        mockMvc.perform(put("/businesses/{businessId}/products/{productId}/edit", businessId, productId)
                        .with(csrf())
                        .formField("name", "Keyboard")
                        .formField("brand", "Logitech")
                        .formField("quantity", "4")
                        .formField("minThreshold", "1")
                        .formField("maxThreshold", "15")
                        .formField("price", "59"))
                .andExpect(status().isOk())
                .andExpect(view().name("redirect:/businesses/" + businessId + "/products"));
        verify(productService).edit(any(UpsertProductRequest.class), eq(businessId), eq(productId));
    }

    @Test
    void editProduct_invalid_shouldReturnProductsView() throws Exception {
        mockMvc.perform(put("/businesses/{businessId}/products/{productId}/edit", businessId, productId)
                        .with(csrf())
                        .formField("name", "")
                        .formField("brand", "")
                        .formField("price", "-1"))
                .andExpect(status().isOk())
                .andExpect(view().name("products"));
        verify(productService, never()).edit(any(), any(), any());
    }

    @Test
    void deleteProduct_shouldRedirectAndInvokeService() throws Exception {
        mockMvc.perform(delete("/businesses/{businessId}/products/{productId}/delete", businessId, productId).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("redirect:/businesses/" + businessId + "/products"));
        verify(productService).delete(productId);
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
