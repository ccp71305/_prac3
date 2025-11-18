package com.inttra.mercury.shippinginstruction.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Reflection tests for {@link SIApplicationInjector} verifying generator wiring
 * without executing external resource initialization (DB, Dynamo, ES).
 */
class SIApplicationInjectorReflectionTest {

    @Test
    @DisplayName("generator sets internal config and environment references")
    void testGeneratorStoresReferences() throws Exception {
        SIApplicationConfig cfg = new SIApplicationConfig();
        // minimal nested config objects to avoid NPE when inspected later
        ESConfiguration es = new ESConfiguration();
        es.setEndpointUrl("https://endpoint");
        cfg.setSiElasticSearch(es);
        ESReindexConfiguration re = new ESReindexConfiguration();
        cfg.setReindexESConfiguration(re);
        CloudFormationConfig cf = new CloudFormationConfig();
        cf.setStackName("stack");
        cf.setTemplateFileResource("template.yaml");
        cfg.setCloudFormationConfig(cf);

        SIApplicationInjector injector = SIApplicationInjector.generator(cfg, null);
        assertNotNull(injector);
        Field fCfg = SIApplicationInjector.class.getDeclaredField("siApplicationConfig");
        fCfg.setAccessible(true);
        Field fEnv = SIApplicationInjector.class.getDeclaredField("environment");
        fEnv.setAccessible(true);
        assertSame(cfg, fCfg.get(injector));
        assertSame(null, fEnv.get(injector));
    }
}
