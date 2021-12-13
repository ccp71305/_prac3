package com.inttra.mercury.vas.validators;

import com.inttra.mercury.vas.model.inttra.Container;
import com.inttra.mercury.vas.networkservices.container.ContainerTypeClient;
import com.inttra.mercury.vas.networkservices.container.model.ContainerType;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class ContainerValidatorTest {

    private ContainerTypeClient containerTypeClient;
    private ContainerValidator containerValidator;
    private List<String> errorMessages;

    @Before
    public void setUp() {
        containerTypeClient = mock(ContainerTypeClient.class);
        containerValidator = new ContainerValidator(containerTypeClient);
        errorMessages = new ArrayList<>();
    }

    @Test
    public void testValidateContainer() {

        Container container = new Container();
        container.setIsoCode("22G00");

        when(containerTypeClient.getContainerType("22G00")).thenReturn(null);
        containerValidator.validateContainer(container, errorMessages);
        Assert.assertEquals(Integer.valueOf(2), Integer.valueOf(errorMessages.size()));
        Assert.assertTrue(errorMessages.contains(String.format(ContainerValidator.CONTAINER_TYPE_IS_INVALID_OR_MISSING,
                container.getIsoCode())));
        Assert.assertTrue(errorMessages.contains(ContainerValidator.CONTAINER_QUANTITY_IS_REQUIRED));

        errorMessages.clear();
        container.setQuantity(0);
        containerValidator.validateContainer(container, errorMessages);
        Assert.assertEquals(Integer.valueOf(2), Integer.valueOf(errorMessages.size()));
        Assert.assertTrue(errorMessages.contains(String.format(ContainerValidator.CONTAINER_TYPE_IS_INVALID_OR_MISSING,
                container.getIsoCode())));
        Assert.assertTrue(errorMessages.contains(String.format(ContainerValidator.INVALID_CONTAINER_QUANTITY,
                container.getQuantity())));

        errorMessages.clear();
        container.setQuantity(1);
        container.setIsoCode("22G1");
        ContainerType containerType = ContainerType.builder().typeCode("22G1").build();
        when(containerTypeClient.getContainerType(container.getIsoCode())).thenReturn(containerType);
        containerValidator.validateContainer(container, errorMessages);
        Assert.assertTrue(errorMessages.isEmpty());

    }

    @Test
    public void testValidateContainers() {

        containerValidator.validateContainers(null, errorMessages);
        Assert.assertFalse(errorMessages.isEmpty());
        Assert.assertEquals(Integer.valueOf(1), Integer.valueOf(errorMessages.size()));

        List<Container> containers = new ArrayList<>();
        Container container = new Container();
        container.setIsoCode("22G00");
        containers.add(container);
        Container container1 = new Container();
        container1.setIsoCode("22G1");
        container1.setQuantity(0);
        containers.add(container1);

        errorMessages.clear();
        when(containerTypeClient.getContainerType("22G00")).thenReturn(null);
        ContainerType containerType = ContainerType.builder().typeCode("22G1").build();
        when(containerTypeClient.getContainerType("22G1")).thenReturn(containerType);
        containerValidator.validateContainers(containers, errorMessages);
        Assert.assertFalse(errorMessages.isEmpty());
        Assert.assertEquals(Integer.valueOf(3), Integer.valueOf(errorMessages.size()));
        Assert.assertTrue(errorMessages.contains(String.format(ContainerValidator.CONTAINER_TYPE_IS_INVALID_OR_MISSING,
                container.getIsoCode())));
        Assert.assertTrue(errorMessages.contains(ContainerValidator.CONTAINER_QUANTITY_IS_REQUIRED));
        Assert.assertTrue(errorMessages.contains(String.format(ContainerValidator.INVALID_CONTAINER_QUANTITY,
                container1.getQuantity())));

        errorMessages.clear();
        container.setIsoCode("22G1");
        container.setQuantity(1);
        container1.setQuantity(2);
        containerValidator.validateContainers(containers, errorMessages);
        Assert.assertTrue(errorMessages.isEmpty());
    }
}
