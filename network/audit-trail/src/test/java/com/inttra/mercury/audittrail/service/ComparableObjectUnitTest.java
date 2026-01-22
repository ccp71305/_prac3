package com.inttra.mercury.audittrail.service;

import com.inttra.mercury.audittrail.model.AuditTrail;
import com.inttra.mercury.auth.model.InttraPrincipal;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ComparableObjectUnitTest {

    // ComparableObject is abstract, so we create a minimal concrete subclass for testing
    private static class TestComparableObject extends ComparableObject<TestEntity> {
        @Override
        public List<AuditTrail> getAuditTrailsOnUpdate(InttraPrincipal inttraPrincipal, TestEntity objectToCompare) throws IllegalAccessException {
            return Collections.emptyList();
        }

        @Override
        public List<AuditTrail> getAuditTrailsOnCreation(InttraPrincipal inttraPrincipal) throws IllegalAccessException {
            return Collections.emptyList();
        }

        @Override
        public List<AuditTrail> getAuditTrailsOnDeletion(InttraPrincipal inttraPrincipal) throws IllegalAccessException {
            return Collections.emptyList();
        }
    }

    private static class TestEntity {
        private String name;
        public TestEntity(String name) { this.name = name; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
    }

    private TestComparableObject uut;

    @BeforeEach
    void setUp() {
        uut = new TestComparableObject();
    }

    @Test
    void toString_doesNotThrow() {
        assertDoesNotThrow(() -> String.valueOf(uut));
    }

    @Test
    void compareField_optionalVariant_returnsOrDoesNotThrow() {
        assertDoesNotThrow(() -> { 
            var result = uut.compareField(null, null, "", ""); 
        });
    }

    @ParameterizedTest
    @ValueSource(strings = { "", "test", " ", "null" })
    void compareField_optionalVariant_stringBranch1(String val) {
        assertDoesNotThrow(() -> { 
            var r = uut.compareField(null, null, val, ""); 
        });
    }

    @ParameterizedTest
    @ValueSource(strings = { "", "test", " ", "null" })
    void compareField_optionalVariant_stringBranch2(String val) {
        assertDoesNotThrow(() -> { 
            var r = uut.compareField(null, null, "", val); 
        });
    }

    @Test
    void compareField_booleanVariant_returnsOrDoesNotThrow() {
        assertDoesNotThrow(() -> { 
            var result = uut.compareField(null, null); 
        });
    }

    @Test
    void compareField_booleanVariant_withActualValues() {
        assertDoesNotThrow(() -> { 
            var result = uut.compareField("value1", "value2");
            assertNotNull(result);
        });
    }

    @Test
    void compareField_booleanVariant_withSameValues() {
        assertDoesNotThrow(() -> { 
            var result = uut.compareField("same", "same");
            assertNotNull(result);
        });
    }

    @Test
    void getStrValue_returnsOrDoesNotThrow() {
        assertDoesNotThrow(() -> { 
            var result = uut.getStrValue(null); 
        });
    }

    @Test
    void getStrValue_withString() {
        assertDoesNotThrow(() -> { 
            var result = uut.getStrValue("test");
            assertNotNull(result);
        });
    }

    @Test
    void getStrValue_withCollection() {
        assertDoesNotThrow(() -> { 
            var result = uut.getStrValue(Collections.singletonList("item"));
            assertNotNull(result);
        });
    }

    @Test
    void getStrValue_withNumber() {
        assertDoesNotThrow(() -> { 
            var result = uut.getStrValue(123);
            assertNotNull(result);
        });
    }

    @Test
    void compareField_optionalVariant_withDifferentValues() {
        assertDoesNotThrow(() -> { 
            var result = uut.compareField("old", "new", "fieldName", "Display Name");
            assertNotNull(result);
            assertTrue(result.isPresent());
        });
    }

    @Test
    void compareField_optionalVariant_withSameValues() {
        assertDoesNotThrow(() -> { 
            var result = uut.compareField("same", "same", "fieldName", "Display Name");
            assertNotNull(result);
            assertFalse(result.isPresent());
        });
    }

    @Test
    void compare_returnsOrDoesNotThrow() {
        assertDoesNotThrow(() -> { 
            var result = uut.compare(null, null, TestEntity.class); 
        });
    }

    @Test
    void compare_withBothNullObjects() {
        assertDoesNotThrow(() -> { 
            var result = uut.compare(null, null, TestEntity.class);
            assertNotNull(result);
            assertTrue(result.isEmpty());
        });
    }

    @Test
    void compare_withNewObjectCreated() {
        assertDoesNotThrow(() -> { 
            var result = uut.compare(null, new TestEntity("test"), TestEntity.class);
            assertNotNull(result);
            assertFalse(result.isEmpty());
        });
    }

    @Test
    void compare_withObjectDeleted() {
        assertDoesNotThrow(() -> { 
            var result = uut.compare(new TestEntity("test"), null, TestEntity.class);
            assertNotNull(result);
            assertFalse(result.isEmpty());
        });
    }

    @Test
    void getAuditTrailsOnUpdate_returnsOrDoesNotThrow() throws IllegalAccessException {
        assertDoesNotThrow(() -> { 
            var result = uut.getAuditTrailsOnUpdate(null, null); 
        });
    }

    @Test
    void getAuditTrailsOnCreation_returnsOrDoesNotThrow() throws IllegalAccessException {
        assertDoesNotThrow(() -> { 
            var result = uut.getAuditTrailsOnCreation(null); 
        });
    }

    @Test
    void getAuditTrailsOnDeletion_returnsOrDoesNotThrow() throws IllegalAccessException {
        assertDoesNotThrow(() -> { 
            var result = uut.getAuditTrailsOnDeletion(null); 
        });
    }
}
