package com.inttra.mercury.booking.elasticsearch;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SortTest {

    @Test
    void defaultConstructorInitializesFieldSortSpecs() {
        Sort sort = new Sort();
        assertNotNull(sort.getFieldSortSpecs());
        assertTrue(sort.getFieldSortSpecs().isEmpty());
        assertNull(sort.getScriptSortSpec());
    }

    @Test
    void constructorWithScriptSortSpecSetsField() {
        ScriptSortSpec scriptSortSpec = new ScriptSortSpec();
        Sort sort = new Sort(scriptSortSpec);
        assertEquals(scriptSortSpec, sort.getScriptSortSpec());
        assertNotNull(sort.getFieldSortSpecs());
        assertTrue(sort.getFieldSortSpecs().isEmpty());
    }

    @Test
    void constructorWithVarargsFieldSortSpecs() {
        FieldSortSpec spec1 = new FieldSortSpec();
        FieldSortSpec spec2 = new FieldSortSpec();
        Sort sort = new Sort(spec1, spec2);
        assertEquals(2, sort.getFieldSortSpecs().size());
        assertTrue(sort.getFieldSortSpecs().contains(spec1));
        assertTrue(sort.getFieldSortSpecs().contains(spec2));
        assertNull(sort.getScriptSortSpec());
    }

    @Test
    void constructorWithListFieldSortSpecs() {
        FieldSortSpec spec1 = new FieldSortSpec();
        FieldSortSpec spec2 = new FieldSortSpec();
        Sort sort = new Sort(Arrays.asList(spec1, spec2));
        assertEquals(2, sort.getFieldSortSpecs().size());
        assertTrue(sort.getFieldSortSpecs().contains(spec1));
        assertTrue(sort.getFieldSortSpecs().contains(spec2));
        assertNull(sort.getScriptSortSpec());
    }

    @Test
    void setAndGetFieldSortSpecs() {
        FieldSortSpec spec = new FieldSortSpec();
        Sort sort = new Sort();
        sort.setFieldSortSpecs(Collections.singletonList(spec));
        assertEquals(1, sort.getFieldSortSpecs().size());
        assertEquals(spec, sort.getFieldSortSpecs().get(0));
    }

    @Test
    void setAndGetScriptSortSpec() {
        ScriptSortSpec scriptSortSpec = new ScriptSortSpec();
        Sort sort = new Sort();
        sort.setScriptSortSpec(scriptSortSpec);
        assertEquals(scriptSortSpec, sort.getScriptSortSpec());
    }

    @Test
    void fieldSortSpecsSetterHandlesNull() {
        Sort sort = new Sort();
        sort.setFieldSortSpecs(null);
        assertNull(sort.getFieldSortSpecs());
    }
}