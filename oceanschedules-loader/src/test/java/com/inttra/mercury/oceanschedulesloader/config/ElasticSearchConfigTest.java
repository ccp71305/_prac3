package com.inttra.mercury.oceanschedulesloader.config;

import com.inttra.mercury.oceanschedulesloader.TestHelper;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

public class ElasticSearchConfigTest {
    private ElasticSearchConfig elasticSearchConfig;
    @Before
    public void setUp() throws Exception {
        elasticSearchConfig = TestHelper.getElasticSearchConfig();
    }

    @Test
    public void testIsInvalidFalse() throws Exception {
        assertFalse("All required field are provided", elasticSearchConfig.isInvalid());
    }

    @Test
    public void testIsInvalidTrue() throws Exception {
        elasticSearchConfig.setEs_resource("");
        assertTrue("Missing at least one field", elasticSearchConfig.isInvalid());
    }
}