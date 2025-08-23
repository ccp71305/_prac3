package com.inttra.mercury.aws.ssm;

import com.inttra.mercury.db.migration.aws.ssm.ParamStore;
import com.inttra.mercury.db.migration.aws.ssm.ParameterNameNotFound;
import org.junit.Test;
import java.util.Map;

import static org.assertj.core.api.Assertions.*;

public class ParamStoreTest {
    @Test
    public void testGetParametersReturnsValuesForExistingKeys() {
        ParamStore paramStore = new ParamStore();
        String[] keys = {"/inttra/int/mercuryservices/db/migration/user", "/inttra/int/mercuryservices/db/migration/password"};
        Map<String, String> result = paramStore.getParameters(keys);
        assertThat(result).hasSize(keys.length);
        for (String key : keys) {
            assertThat(result.get(key)).isNotNull().isNotEmpty();
        }
    }

    @Test
    public void testGetParametersThrowsForMissingKey() {
        ParamStore paramStore = new ParamStore();
        String[] keys = {"/test/param1", "/test/param-does-not-exist"};
        Throwable thrown = null;
        try {
            paramStore.getParameters(keys);
        } catch (Throwable t) {
            thrown = t;
        }
        assertThat(thrown)
            .isInstanceOf(ParameterNameNotFound.class)
            .hasMessageContaining("Invalid SSM Parameter Store parameters");
    }
}
