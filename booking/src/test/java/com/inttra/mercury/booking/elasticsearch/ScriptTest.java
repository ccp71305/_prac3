package com.inttra.mercury.booking.elasticsearch;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

public class ScriptTest {
    @Test
    public void constructorWithLangInlineAndParamsInitializesAllFields() {
        Map<String, Object> params = new HashMap<>();
        params.put("key", "value");
        Script script = new Script("groovy", "return params.key", params);

        Assertions.assertEquals("groovy", script.getLang());
        Assertions.assertEquals("return params.key", script.getInline());
        Assertions.assertEquals(params, script.getParams());
    }

    @Test
    public void getParamsReturnsNullWhenParamsNotInitialized() {
        Script script = new Script("groovy", "return params.key", null);

        Assertions.assertNull(script.getParams());
    }

    @Test
    public void setParamsToNullClearsParamsField() {
        Script script = new Script("return params.key", Map.of("key", "value"));
        script.setParams(null);

        Assertions.assertNull(script.getParams());
    }

    @Test
    public void setLangUpdatesLangField() {
        Script script = new Script();
        script.setLang("groovy");

        Assertions.assertEquals("groovy", script.getLang());
    }

    @Test
    public void setInlineUpdatesInlineField() {
        Script script = new Script();
        script.setInline("return 1+1");

        Assertions.assertEquals("return 1+1", script.getInline());
    }
}
