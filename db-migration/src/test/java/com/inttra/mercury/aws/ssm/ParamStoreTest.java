package com.inttra.mercury.aws.ssm;

import com.inttra.mercury.db.migration.aws.ssm.ParamStore;
import com.inttra.mercury.db.migration.aws.ssm.ParameterNameNotFound;
import org.junit.jupiter.api.Test;
import java.util.Map;

import static org.assertj.core.api.Assertions.*;

class ParamStoreTest {
    @Test
    void testGetParametersReturnsValuesForExistingKeys() {
        ParamStore paramStore = new ParamStore();
        String[] keys = {"/test/param1", "/test/param2"};
        Map<String, String> result = paramStore.getParameters(keys);
        assertThat(result).hasSize(keys.length);
        for (String key : keys) {
            assertThat(result.get(key)).isNotNull().isNotEmpty();
        }
    }

    @Test
    void testGetParametersThrowsForMissingKey() {
        ParamStore paramStore = new ParamStore();
        String[] keys = {"/test/param1", "/test/param-does-not-exist"};
        Throwable thrown = catchThrowable(() -> paramStore.getParameters(keys));
        assertThat(thrown)
            .isInstanceOf(ParameterNameNotFound.class)
            .hasMessageContaining("Invalid SSM Parameter Store parameters");
    }
}
