package bg.softuni.Inventorize.user.property;


import bg.softuni.Inventorize.user.model.UserRole;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class UserPropertiesTest {

    @Test
    void testUserPropertiesConstructor_ShouldCreateUserProperties() {
        UserProperties userProperties = new UserProperties();

        assertNotNull(userProperties);
    }

    @Test
    void testUserPropertiesSettersAndGetters_ShouldSetAndGetValues() {
        UserProperties userProperties = new UserProperties();
        userProperties.setFirstName("John");
        userProperties.setLastName("Doe");
        userProperties.setRole(UserRole.EMPLOYEE);
        userProperties.setUsername("Test");
        userProperties.setPassword("Test");

        assertEquals("John", userProperties.getFirstName());
        assertEquals("Doe", userProperties.getLastName());
        assertEquals(UserRole.EMPLOYEE, userProperties.getRole());
        assertEquals("Test", userProperties.getUsername());
        assertEquals("Test", userProperties.getPassword());
    }
}
