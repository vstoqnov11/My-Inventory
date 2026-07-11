package bg.softuni.Inventorize.web;

import bg.softuni.Inventorize.product.service.NotificationServiceClient;
import bg.softuni.Inventorize.web.dto.NotificationRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class NotificationControllerApiTest {

    @Mock
    private NotificationServiceClient notificationServiceClient;

    @InjectMocks
    private NotificationController notificationController;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void sendLowStockNotification_success_shouldReturnOkResponse() throws Exception {
        NotificationRequest request = NotificationRequest.builder()
                .businessId(UUID.randomUUID())
                .businessName("My Shop")
                .businessEmail("shop@example.com")
                .productId(UUID.randomUUID())
                .productName("Rice")
                .productBrand("Brand")
                .currentQuantity(2)
                .minStockThreshold(5)
                .build();

        when(notificationServiceClient.sendLowStockNotification(any())).thenReturn(ResponseEntity.ok("Notification sent"));

        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(notificationController).build();
        mockMvc.perform(post("/api/v1/notifications/low-stock")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.message").value("Notification sent"));
    }

    @Test
    void sendLowStockNotification_successWithNullBody_shouldUseDefaultMessage() throws Exception {
        NotificationRequest request = NotificationRequest.builder().businessId(UUID.randomUUID()).build();
        when(notificationServiceClient.sendLowStockNotification(any())).thenReturn(ResponseEntity.ok(null));

        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(notificationController).build();
        mockMvc.perform(post("/api/v1/notifications/low-stock")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.message").value("Low stock notification sent successfully"));
    }

    @Test
    void sendLowStockNotification_whenClientThrows_shouldReturnInternalServerError() throws Exception {
        NotificationRequest request = NotificationRequest.builder()
                .businessId(UUID.randomUUID())
                .businessName("My Shop")
                .businessEmail("shop@example.com")
                .productId(UUID.randomUUID())
                .productName("Rice")
                .productBrand("Brand")
                .currentQuantity(2)
                .minStockThreshold(5)
                .build();

        when(notificationServiceClient.sendLowStockNotification(any())).thenThrow(new RuntimeException("Email service down"));

        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(notificationController).build();
        mockMvc.perform(post("/api/v1/notifications/low-stock")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value("error"))
                .andExpect(jsonPath("$.message").value("Failed to send notification: Email service down"));
    }
}
