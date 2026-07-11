package bg.softuni.Inventorize.business.property;

import bg.softuni.Inventorize.business.model.BusinessType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class BusinessPropertiesTest {

    @Test
    void testBusinessPropertiesConstructor_ShouldCreateBusinessProperties() {
        BusinessProperties businessProperties = new BusinessProperties();

        assertNotNull(businessProperties);
    }

    @Test
    void testBusinessPropertiesSettersAndGetters_ShouldSetAndGetValues() {
        BusinessProperties businessProperties = new BusinessProperties();

        businessProperties.setName("Test");
        businessProperties.setType(BusinessType.RETAIL);

        assertEquals("Test", businessProperties.getName());
        assertEquals(BusinessType.RETAIL, businessProperties.getType());
    }
}
