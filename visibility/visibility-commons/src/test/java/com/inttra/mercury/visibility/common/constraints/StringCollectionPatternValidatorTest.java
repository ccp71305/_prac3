package com.inttra.mercury.visibility.common.constraints;

import com.inttra.mercury.visibility.common.model.constraints.StringCollectionPattern;
import lombok.Data;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;


public class StringCollectionPatternValidatorTest {
    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Data
    class TestObject {
        @StringCollectionPattern(max = 2)
        private Set<String> field1;

        @StringCollectionPattern(max = 2)
        private List<String> field2;
    }

    @Test
    public void testNNullFields() {
        TestObject testObject = new TestObject();
        Set<ConstraintViolation<TestObject>> cvs = validator.validate(testObject);
        assertEquals(0, cvs.size());
    }

    @Test
    public void testSetWithNNullFields() {
        TestObject testObject = new TestObject();
        Set<String> set = new HashSet<>();
        set.add(null);
        testObject.setField1(set);
        Set<ConstraintViolation<TestObject>> cvs = validator.validate(testObject);
        assertEquals(0, cvs.size());
    }

    @Test
    public void testListWithNNullFields() {
        TestObject testObject = new TestObject();
        List<String> list = new ArrayList<>();
        list.add(null);
        list.add(null);
        testObject.setField2(list);
        Set<ConstraintViolation<TestObject>> cvs = validator.validate(testObject);
        assertEquals(0, cvs.size());
    }

    @Test
    public void testInvalidSet() {
        TestObject testObject = new TestObject();
        Set<String> set = new HashSet<>();
        set.add(null);
        set.add("a");
        set.add("ab");
        set.add("abc");
        testObject.setField1(set);
        Set<ConstraintViolation<TestObject>> cvs = validator.validate(testObject);
        assertEquals(1, cvs.size());
    }

    @Test
    public void testInvalidList() {
        TestObject testObject = new TestObject();
        List<String> list = new ArrayList<>();
        list.add(null);
        list.add(null);
        list.add("xxxx");
        list.add("a");
        list.add("ab");
        list.add("abc");
        testObject.setField2(list);
        Set<ConstraintViolation<TestObject>> cvs = validator.validate(testObject);
        assertEquals(1, cvs.size());
    }
}