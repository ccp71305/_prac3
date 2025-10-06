package com.inttra.mercury.ums.services.options;

import com.inttra.mercury.ums.model.attribute.AttributeIdValues;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;


public class OptionsBuilderFactoryTest {

    private PrimaryCompanyOptionsBuilder primaryCompanyOptionsBuilder;
    private SecondaryCompanyOptionsBuilder secondaryCompanyOptionsBuilder;
    private RoleOptionsBuilder roleOptionsBuilder;

    private OptionsBuilderFactory optionsBuilderFactory;

    @Before
    public void setUp() throws Exception {
        primaryCompanyOptionsBuilder = mock(PrimaryCompanyOptionsBuilder.class);
        secondaryCompanyOptionsBuilder = mock(SecondaryCompanyOptionsBuilder.class);
        roleOptionsBuilder = mock(RoleOptionsBuilder.class);
        optionsBuilderFactory = new OptionsBuilderFactory(primaryCompanyOptionsBuilder, secondaryCompanyOptionsBuilder, roleOptionsBuilder);
    }

    @Test
    public void getOptionsBuilder() {
        OptionsBuilder optionsBuilder;

        optionsBuilder = optionsBuilderFactory.getOptionsBuilder(AttributeIdValues.PrimaryCompany.getIdValue());
        Assert.assertNotNull(optionsBuilder);
        Assert.assertEquals(primaryCompanyOptionsBuilder.getClass(), optionsBuilder.getClass());

        optionsBuilder = optionsBuilderFactory.getOptionsBuilder(AttributeIdValues.SecondaryCompany.getIdValue());
        Assert.assertNotNull(optionsBuilder);
        Assert.assertEquals(secondaryCompanyOptionsBuilder.getClass(), optionsBuilder.getClass());

        optionsBuilder = optionsBuilderFactory.getOptionsBuilder(AttributeIdValues.Role.getIdValue());
        Assert.assertNotNull(optionsBuilder);
        Assert.assertEquals(roleOptionsBuilder.getClass(), optionsBuilder.getClass());
    }
}
