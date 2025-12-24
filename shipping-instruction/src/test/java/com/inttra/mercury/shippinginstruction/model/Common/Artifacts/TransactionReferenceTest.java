package com.inttra.mercury.shippinginstruction.model.Common.Artifacts;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Tests for {@link TransactionReference} interface.
 * As this is an interface, we use a minimal implementation for testing.
 */
public class TransactionReferenceTest {

    static class TestImpl implements TransactionReference {
        private final String value;
        private final String type;
        TestImpl(String value, String type) {
            this.value = value;
            this.type = type;
        }
        @Override
        public String calcReferenceType() {
            return type;
        }
        @Override
        public String getReferenceValue() {
            return value;
        }
        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            TestImpl testImpl = (TestImpl) o;
            return java.util.Objects.equals(value, testImpl.value) && java.util.Objects.equals(type, testImpl.type);
        }

        @Override
        public int hashCode() {
            return java.util.Objects.hash(value, type);
        }

        @Override
        public String toString() {
            return "TestImpl{" +
                    "value='" + value + '\'' +
                    ", type='" + type + '\'' +
                    '}';
        }
    }

    @Test
    @DisplayName("Test minimal implementation of TransactionReference")
    void testMinimalImplementation() {
        String value = "ref123";
        String type = "TYPE_A";
        TransactionReference ref = new TestImpl(value, type);
        assertEquals(type, ref.calcReferenceType());
        assertEquals(value, ref.getReferenceValue());
        assertEquals("TestImpl{value='ref123', type='TYPE_A'}", ref.toString());
    }
}
