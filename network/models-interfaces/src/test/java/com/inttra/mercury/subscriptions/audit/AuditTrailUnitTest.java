package com.inttra.mercury.subscriptions.audit;

import com.inttra.mercury.util.JsonSupport;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DisplayName("AuditTrail - Unit Tests")
class AuditTrailUnitTest {

    @Test
    @DisplayName("builder - with all fields - should create audit trail object")
    void builder_withAllFields_shouldCreateAuditTrailObject() {
        // Arrange
        Date now = new Date();
        Map<String, Object> additionalInfo = new HashMap<>();
        additionalInfo.put("key", "value");

        // Act
        AuditTrail auditTrail = AuditTrail.builder()
                .id(1L)
                .type(String.class)
                .displayName("Test Entity")
                .entityId("123")
                .attributeName("testAttribute")
                .previousValue("oldValue")
                .newValue("newValue")
                .createdById("user123")
                .createdByName("Test User")
                .createdDate(now)
                .previousEntity("testEntity")
                .additionalInfo(additionalInfo)
                .build();

        // Assert
        assertThat(auditTrail).isNotNull();
        assertThat(auditTrail.getId()).isEqualTo(1L);
        assertThat(auditTrail.getType()).isEqualTo(String.class);
        assertThat(auditTrail.getDisplayName()).isEqualTo("Test Entity");
        assertThat(auditTrail.getEntityId()).isEqualTo("123");
        assertThat(auditTrail.getAttributeName()).isEqualTo("testAttribute");
        assertThat(auditTrail.getPreviousValue()).isEqualTo("oldValue");
        assertThat(auditTrail.getNewValue()).isEqualTo("newValue");
        assertThat(auditTrail.getCreatedById()).isEqualTo("user123");
        assertThat(auditTrail.getCreatedByName()).isEqualTo("Test User");
        assertThat(auditTrail.getCreatedDate()).isEqualTo(now);
        assertThat(auditTrail.getAdditionalInfo()).isEqualTo(additionalInfo);
    }

    @Test
    @DisplayName("getEntityType - with null entityType - should return type simple name")
    void getEntityType_withNullEntityType_shouldReturnTypeSimpleName() {
        // Arrange
        AuditTrail auditTrail = AuditTrail.builder()
                .type(String.class)
                .build();

        // Act
        String entityType = auditTrail.getEntityType();

        // Assert
        assertThat(entityType).isEqualTo("String");
    }

    @Test
    @DisplayName("getEntityType - with existing entityType - should return existing value")
    void getEntityType_withExistingEntityType_shouldReturnExistingValue() {
        // Arrange
        AuditTrail auditTrail = AuditTrail.builder()
                .type(String.class)
                .entityType("CustomType")
                .build();

        // Act
        String entityType = auditTrail.getEntityType();

        // Assert
        assertThat(entityType).isEqualTo("CustomType");
    }

    @Test
    @DisplayName("getEntityType - called multiple times - should cache value")
    void getEntityType_calledMultipleTimes_shouldCacheValue() {
        // Arrange
        AuditTrail auditTrail = AuditTrail.builder()
                .type(Integer.class)
                .build();

        // Act
        String firstCall = auditTrail.getEntityType();
        String secondCall = auditTrail.getEntityType();

        // Assert
        assertThat(firstCall).isEqualTo("Integer");
        assertThat(secondCall).isEqualTo("Integer");
        assertThat(firstCall).isSameAs(secondCall);
    }

    @Test
    @DisplayName("getEntityClassName - with null entityClassName - should return type name")
    void getEntityClassName_withNullEntityClassName_shouldReturnTypeName() {
        // Arrange
        AuditTrail auditTrail = AuditTrail.builder()
                .type(String.class)
                .build();

        // Act
        String entityClassName = auditTrail.getEntityClassName();

        // Assert
        assertThat(entityClassName).isEqualTo("java.lang.String");
    }

    @Test
    @DisplayName("getEntityClassName - with existing entityClassName - should return existing value")
    void getEntityClassName_withExistingEntityClassName_shouldReturnExistingValue() {
        // Arrange
        AuditTrail auditTrail = AuditTrail.builder()
                .type(String.class)
                .entityClassName("com.custom.ClassName")
                .build();

        // Act
        String entityClassName = auditTrail.getEntityClassName();

        // Assert
        assertThat(entityClassName).isEqualTo("com.custom.ClassName");
    }

    @Test
    @DisplayName("getEntityClassName - called multiple times - should cache value")
    void getEntityClassName_calledMultipleTimes_shouldCacheValue() {
        // Arrange
        AuditTrail auditTrail = AuditTrail.builder()
                .type(Double.class)
                .build();

        // Act
        String firstCall = auditTrail.getEntityClassName();
        String secondCall = auditTrail.getEntityClassName();

        // Assert
        assertThat(firstCall).isEqualTo("java.lang.Double");
        assertThat(secondCall).isEqualTo("java.lang.Double");
        assertThat(firstCall).isSameAs(secondCall);
    }

    @Test
    @DisplayName("getType - with existing type - should return type")
    void getType_withExistingType_shouldReturnType() {
        // Arrange
        AuditTrail auditTrail = AuditTrail.builder()
                .type(String.class)
                .build();

        // Act
        Class<?> type = auditTrail.getType();

        // Assert
        assertThat(type).isEqualTo(String.class);
    }

    @Test
    @DisplayName("getType - with null type but valid entityClassName - should load class")
    void getType_withNullTypeButValidEntityClassName_shouldLoadClass() {
        // Arrange
        AuditTrail auditTrail = AuditTrail.builder()
                .entityClassName("java.lang.String")
                .build();

        // Act
        Class<?> type = auditTrail.getType();

        // Assert
        assertThat(type).isEqualTo(String.class);
    }

    @Test
    @DisplayName("getType - with null type and invalid entityClassName - should throw RuntimeException")
    void getType_withNullTypeAndInvalidEntityClassName_shouldThrowRuntimeException() {
        // Arrange
        AuditTrail auditTrail = AuditTrail.builder()
                .entityClassName("com.invalid.NonExistentClass")
                .build();

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            auditTrail.getType();
        });

        assertThat(exception.getMessage()).isEqualTo("Invalid class name");
    }

    @Test
    @DisplayName("getType - called multiple times - should cache loaded type")
    void getType_calledMultipleTimes_shouldCacheLoadedType() {
        // Arrange
        AuditTrail auditTrail = AuditTrail.builder()
                .entityClassName("java.lang.Integer")
                .build();

        // Act
        Class<?> firstCall = auditTrail.getType();
        Class<?> secondCall = auditTrail.getType();

        // Assert
        assertThat(firstCall).isEqualTo(Integer.class);
        assertThat(secondCall).isEqualTo(Integer.class);
        assertThat(firstCall).isSameAs(secondCall);
    }

    @Test
    @DisplayName("getPreviousEntity - with existing previousEntity - should return it")
    void getPreviousEntity_withExistingPreviousEntity_shouldReturnIt() {
        // Arrange
        String existingEntity = "existingEntity";
        AuditTrail auditTrail = AuditTrail.builder()
                .type(String.class)
                .previousEntity(existingEntity)
                .build();

        // Act
        Object previousEntity = auditTrail.getPreviousEntity();

        // Assert
        assertThat(previousEntity).isEqualTo(existingEntity);
    }

    @Test
    @DisplayName("getPreviousEntity - with null previousEntity and valid JSON - should deserialize")
    void getPreviousEntity_withNullPreviousEntityAndValidJSON_shouldDeserialize() {
        // Arrange
        TestEntity entity = new TestEntity("testValue", 123);
        String json = JsonSupport.toJson(entity);

        AuditTrail auditTrail = AuditTrail.builder()
                .type(TestEntity.class)
                .previousEntityStr(json)
                .build();

        // Act
        Object previousEntity = auditTrail.getPreviousEntity();

        // Assert
        assertThat(previousEntity).isNotNull();
        assertThat(previousEntity).isInstanceOf(TestEntity.class);
        TestEntity deserializedEntity = (TestEntity) previousEntity;
        assertThat(deserializedEntity.getName()).isEqualTo("testValue");
        assertThat(deserializedEntity.getValue()).isEqualTo(123);
    }

    @Test
    @DisplayName("getPreviousEntity - with null previousEntityStr - should return null")
    void getPreviousEntity_withNullPreviousEntityStr_shouldReturnNull() {
        // Arrange
        AuditTrail auditTrail = AuditTrail.builder()
                .type(String.class)
                .build();

        // Act
        Object previousEntity = auditTrail.getPreviousEntity();

        // Assert
        assertThat(previousEntity).isNull();
    }

    @Test
    @DisplayName("getPreviousEntity - with empty previousEntityStr - should return null")
    void getPreviousEntity_withEmptyPreviousEntityStr_shouldReturnNull() {
        // Arrange
        AuditTrail auditTrail = AuditTrail.builder()
                .type(String.class)
                .previousEntityStr("")
                .build();

        // Act
        Object previousEntity = auditTrail.getPreviousEntity();

        // Assert
        assertThat(previousEntity).isNull();
    }

    @Test
    @DisplayName("getPreviousEntity - with invalid JSON - should return null")
    void getPreviousEntity_withInvalidJSON_shouldReturnNull() {
        // Arrange
        AuditTrail auditTrail = AuditTrail.builder()
                .type(TestEntity.class)
                .previousEntityStr("{ invalid json }")
                .build();

        // Act
        Object previousEntity = auditTrail.getPreviousEntity();

        // Assert
        assertThat(previousEntity).isNull();
    }

    @Test
    @DisplayName("getPreviousEntity - with wrong type - should rebuild entity")
    void getPreviousEntity_withWrongType_shouldRebuildEntity() {
        // Arrange
        TestEntity entity = new TestEntity("test", 456);
        String json = JsonSupport.toJson(entity);

        AuditTrail auditTrail = AuditTrail.builder()
                .type(TestEntity.class)
                .previousEntity("wrongTypeObject")  // String instead of TestEntity
                .previousEntityStr(json)
                .build();

        // Act
        Object previousEntity = auditTrail.getPreviousEntity();

        // Assert
        assertThat(previousEntity).isNotNull();
        assertThat(previousEntity).isInstanceOf(TestEntity.class);
        TestEntity deserializedEntity = (TestEntity) previousEntity;
        assertThat(deserializedEntity.getName()).isEqualTo("test");
        assertThat(deserializedEntity.getValue()).isEqualTo(456);
    }

    @Test
    @DisplayName("getPreviousEntity - called multiple times - should cache result")
    void getPreviousEntity_calledMultipleTimes_shouldCacheResult() {
        // Arrange
        TestEntity entity = new TestEntity("cached", 789);
        String json = JsonSupport.toJson(entity);

        AuditTrail auditTrail = AuditTrail.builder()
                .type(TestEntity.class)
                .previousEntityStr(json)
                .build();

        // Act
        Object firstCall = auditTrail.getPreviousEntity();
        Object secondCall = auditTrail.getPreviousEntity();

        // Assert
        assertThat(firstCall).isNotNull();
        assertThat(secondCall).isNotNull();
        assertThat(firstCall).isSameAs(secondCall);
    }

    @Test
    @DisplayName("noArgsConstructor - should create empty audit trail")
    void noArgsConstructor_shouldCreateEmptyAuditTrail() {
        // Act
        AuditTrail auditTrail = new AuditTrail();

        // Assert
        assertThat(auditTrail).isNotNull();
        assertThat(auditTrail.getId()).isZero();
        // Don't call getType() when type is null as it will cause NPE
        auditTrail.setType(String.class);
        assertThat(auditTrail.getType()).isEqualTo(String.class);
    }

    @Test
    @DisplayName("allArgsConstructor - should create audit trail with all arguments")
    void allArgsConstructor_shouldCreateAuditTrailWithAllArguments() {
        // Arrange
        Date now = new Date();
        Map<String, Object> info = new HashMap<>();

        // Act
        AuditTrail auditTrail = new AuditTrail(
                100L,
                String.class,
                "ClassName",
                "Display",
                "entityId",
                "attribute",
                "prev",
                "new",
                "userId",
                "userName",
                now,
                "prevEntity",
                "prevEntityStr",
                "entityType",
                info
        );

        // Assert
        assertThat(auditTrail.getId()).isEqualTo(100L);
        assertThat(auditTrail.getType()).isEqualTo(String.class);
        assertThat(auditTrail.getEntityClassName()).isEqualTo("ClassName");
        assertThat(auditTrail.getDisplayName()).isEqualTo("Display");
    }

    @Test
    @DisplayName("setters - should update audit trail values")
    void setters_shouldUpdateAuditTrailValues() {
        // Arrange
        AuditTrail auditTrail = new AuditTrail();
        Date now = new Date();

        // Act
        auditTrail.setId(999L);
        auditTrail.setType(Integer.class);
        auditTrail.setDisplayName("Updated Display");
        auditTrail.setEntityId("newEntityId");
        auditTrail.setAttributeName("newAttribute");
        auditTrail.setPreviousValue("newPrev");
        auditTrail.setNewValue("newNew");
        auditTrail.setCreatedById("newUserId");
        auditTrail.setCreatedByName("New User");
        auditTrail.setCreatedDate(now);

        // Assert
        assertThat(auditTrail.getId()).isEqualTo(999L);
        assertThat(auditTrail.getType()).isEqualTo(Integer.class);
        assertThat(auditTrail.getDisplayName()).isEqualTo("Updated Display");
        assertThat(auditTrail.getEntityId()).isEqualTo("newEntityId");
        assertThat(auditTrail.getAttributeName()).isEqualTo("newAttribute");
        assertThat(auditTrail.getPreviousValue()).isEqualTo("newPrev");
        assertThat(auditTrail.getNewValue()).isEqualTo("newNew");
        assertThat(auditTrail.getCreatedById()).isEqualTo("newUserId");
        assertThat(auditTrail.getCreatedByName()).isEqualTo("New User");
        assertThat(auditTrail.getCreatedDate()).isEqualTo(now);
    }

    @Test
    @DisplayName("VALUES_MAX_LENGTH - should be 5120")
    void valuesMaxLength_shouldBe5120() {
        // Assert
        assertThat(AuditTrail.VALUES_MAX_LENGTH).isEqualTo(5120);
    }

    // Test helper class
    public static class TestEntity {
        private String name;
        private int value;

        public TestEntity() {
        }

        public TestEntity(String name, int value) {
            this.name = name;
            this.value = value;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public int getValue() {
            return value;
        }

        public void setValue(int value) {
            this.value = value;
        }
    }
}
