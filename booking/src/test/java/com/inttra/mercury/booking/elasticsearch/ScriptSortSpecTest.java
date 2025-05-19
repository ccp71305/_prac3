package com.inttra.mercury.booking.elasticsearch;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.mock;

public class ScriptSortSpecTest {

    @Test
    public void scriptSortSpecInitializesCorrectlyWithAllParameters() {
        Script script = mock(Script.class);
        SortOrder sortOrder = SortOrder.asc;
        ScriptSortSpec spec = new ScriptSortSpec("number", script, sortOrder);

        Assertions.assertEquals("number", spec.getType());
        Assertions.assertEquals(script, spec.getScript());
        Assertions.assertEquals(sortOrder, spec.getOrder());
    }

    @Test
    public void scriptSortSpecHandlesNullScriptGracefully() {
        ScriptSortSpec spec = new ScriptSortSpec("string", null, SortOrder.desc);

        Assertions.assertEquals("string", spec.getType());
        Assertions.assertNull(spec.getScript());
        Assertions.assertEquals(SortOrder.desc, spec.getOrder());
    }

    @Test
    public void scriptSortSpecHandlesNullTypeGracefully() {
        Script script = mock(Script.class);
        ScriptSortSpec spec = new ScriptSortSpec(null, script, SortOrder.asc);

        Assertions.assertNull(spec.getType());
        Assertions.assertEquals(script, spec.getScript());
        Assertions.assertEquals(SortOrder.asc, spec.getOrder());
    }

    @Test
    public void scriptSortSpecHandlesNullSortOrderGracefully() {
        Script script = mock(Script.class);
        ScriptSortSpec spec = new ScriptSortSpec("date", script, null);

        Assertions.assertEquals("date", spec.getType());
        Assertions.assertEquals(script, spec.getScript());
        Assertions.assertNull(spec.getOrder());
    }

    @Test
    public void scriptSortSpecAllowsUpdatingProperties() {
        Script script = mock(Script.class);
        ScriptSortSpec spec = new ScriptSortSpec();
        spec.setType("custom");
        spec.setScript(script);
        spec.setOrder(SortOrder.desc);

        Assertions.assertEquals("custom", spec.getType());
        Assertions.assertEquals(script, spec.getScript());
        Assertions.assertEquals(SortOrder.desc, spec.getOrder());
    }
    
}
