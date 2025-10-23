package com.inttra.mercury.eblproviders.persistence.mapper;

import com.inttra.mercury.eblproviders.model.EBLProvider;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.annotations.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;

import java.lang.reflect.Method;
import java.util.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Comprehensive unit tests for {@link EBLProviderMapper} MyBatis interface.
 * Tests cover annotation correctness, SQL structure validation, result mapping
 * verification,
 * model constraint validation, audit trail behavior, performance, and thread
 * safety.
 * 
 * These tests use reflection to validate MyBatis annotations without requiring
 * database connectivity.
 */
@Slf4j
@Execution(ExecutionMode.CONCURRENT)
class EBLProviderMapperTest {

        private final Validator validator;

        EBLProviderMapperTest() {
                ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
                validator = factory.getValidator();
        }

        // --------------------------- Helper methods ---------------------------
        private EBLProvider buildValidProvider(Long id) {
                return EBLProvider.builder()
                                .id(id)
                                .name("ProviderName")
                                .code("PRV")
                                .active(Boolean.TRUE)
                                .build();
        }

        private EBLProvider createVariedTestObject(int iteration) {
                return EBLProvider.builder()
                                .id((long) iteration)
                                .name("Name" + iteration)
                                .code("C" + iteration)
                                .active(iteration % 2 == 0)
                                .build();
        }

        // ========== MYBATIS ANNOTATION TESTS ==========

        @Test
        @DisplayName("Test findById has correct @Select annotation and @Results mapping")
        void testFindByIdAnnotation() throws NoSuchMethodException {
                log.debug("Testing findById annotation structure and SQL");
                Method m = EBLProviderMapper.class.getMethod("findById", Long.class);

                // Verify @Select annotation exists
                Select select = m.getAnnotation(Select.class);
                assertNotNull(select, "@Select annotation should be present");

                // Verify SQL structure
                String sql = select.value()[0].toLowerCase();
                assertAll(
                                () -> assertTrue(sql.contains("select"), "SQL should contain SELECT"),
                                () -> assertTrue(sql.contains("from"), "SQL should contain FROM"),
                                () -> assertTrue(sql.contains("network.eblprovider"),
                                                "SQL should reference Network.EBLProvider table"),
                                () -> assertTrue(sql.contains("where id"), "SQL should have WHERE id clause"));

                // Verify @Results mapping
                Results results = m.getAnnotation(Results.class);
                assertNotNull(results, "@Results annotation should be present");

                List<String> props = Arrays.stream(results.value())
                                .map(Result::property)
                                .toList();

                assertAll(
                                () -> assertTrue(props.contains("id"), "Result mapping should include 'id'"),
                                () -> assertTrue(props.contains("name"), "Result mapping should include 'name'"),
                                () -> assertTrue(props.contains("code"), "Result mapping should include 'code'"),
                                () -> assertTrue(props.contains("active"), "Result mapping should include 'active'"),
                                () -> assertTrue(props.contains("created"), "Result mapping should include 'created'"),
                                () -> assertTrue(props.contains("lastModified"),
                                                "Result mapping should include 'lastModified'"),
                                () -> assertEquals(6, props.size(), "Should map exactly 6 properties"));
        }

        @Test
        @DisplayName("Test findByNameAndCode has @Select with WHERE clause and reuses @ResultMap")
        void testFindByNameAndCode() throws NoSuchMethodException {
                log.debug("Testing findByNameAndCode annotation and parameter mapping");
                Method m = EBLProviderMapper.class.getMethod("findByNameAndCode", String.class, String.class);

                // Verify @Select annotation
                Select select = m.getAnnotation(Select.class);
                assertNotNull(select, "@Select annotation should be present");

                // Verify SQL structure with parameterized WHERE clause
                String sql = select.value()[0].toLowerCase();
                assertAll(
                                () -> assertTrue(sql.contains("select"), "SQL should contain SELECT"),
                                () -> assertTrue(sql.contains("where"), "SQL should have WHERE clause"),
                                () -> assertTrue(sql.contains("name"), "SQL should filter by name"),
                                () -> assertTrue(sql.contains("code"), "SQL should filter by code"),
                                () -> assertTrue(sql.contains("and"), "SQL should use AND condition"));

                // Verify @ResultMap reuse (best practice to avoid duplication)
                org.apache.ibatis.annotations.ResultMap resultMap = m
                                .getAnnotation(org.apache.ibatis.annotations.ResultMap.class);
                assertNotNull(resultMap, "@ResultMap annotation should be present");
                assertEquals("EBLProviderResult", resultMap.value()[0], "Should reuse EBLProviderResult mapping");
        }

        @Test
        @DisplayName("Test insert has @Insert annotation with generated key configuration")
        void testInsertAnnotation() throws NoSuchMethodException {
                log.debug("Testing insert annotation and auto-generated key configuration");
                Method m = EBLProviderMapper.class.getMethod("insert", EBLProvider.class);

                // Verify @Insert annotation
                Insert insert = m.getAnnotation(Insert.class);
                assertNotNull(insert, "@Insert annotation should be present");

                // Verify SQL structure
                String sql = insert.value()[0].toLowerCase();
                assertAll(
                                () -> assertTrue(sql.startsWith("insert into"), "SQL should start with INSERT INTO"),
                                () -> assertTrue(sql.contains("network.eblprovider"),
                                                "SQL should reference Network.EBLProvider table"),
                                () -> assertTrue(sql.contains("values"), "SQL should have VALUES clause"),
                                () -> assertTrue(sql.contains("name"), "SQL should insert name"),
                                () -> assertTrue(sql.contains("code"), "SQL should insert code"),
                                () -> assertTrue(sql.contains("active"), "SQL should insert active"),
                                () -> assertTrue(sql.contains("current_timestamp"),
                                                "SQL should use CURRENT_TIMESTAMP"));

                // Verify @Options for auto-generated keys
                Options options = m.getAnnotation(Options.class);
                assertNotNull(options, "@Options annotation should be present");
                assertAll(
                                () -> assertTrue(options.useGeneratedKeys(), "Should use generated keys"),
                                () -> assertEquals("id", options.keyProperty(), "Key property should be 'id'"));
        }

        @Test
        @DisplayName("Test update has @Update annotation with SET and WHERE clauses")
        void testUpdateAnnotation() throws NoSuchMethodException {
                log.debug("Testing update annotation and SQL structure");
                Method m = EBLProviderMapper.class.getMethod("update", EBLProvider.class);

                Update update = m.getAnnotation(Update.class);
                assertNotNull(update, "@Update annotation should be present");

                String sql = update.value()[0].toLowerCase();
                assertAll(
                                () -> assertTrue(sql.startsWith("update"), "SQL should start with UPDATE"),
                                () -> assertTrue(sql.contains("network.eblprovider"),
                                                "SQL should reference Network.EBLProvider table"),
                                () -> assertTrue(sql.contains("set"), "SQL should have SET clause"),
                                () -> assertTrue(sql.contains("name"), "SQL should update name"),
                                () -> assertTrue(sql.contains("code"), "SQL should update code"),
                                () -> assertTrue(sql.contains("active"), "SQL should update active"),
                                () -> assertTrue(sql.contains("lastmodified"), "SQL should update lastModified"),
                                () -> assertTrue(sql.contains("where id"), "SQL should have WHERE id clause"));
        }

        @Test
        @DisplayName("Test deleteById has @Delete annotation with WHERE clause")
        void testDeleteAnnotation() throws NoSuchMethodException {
                log.debug("Testing deleteById annotation");
                Method m = EBLProviderMapper.class.getMethod("deleteById", Long.class);

                Delete delete = m.getAnnotation(Delete.class);
                assertNotNull(delete, "@Delete annotation should be present");

                String sql = delete.value()[0].toLowerCase();
                assertAll(
                                () -> assertTrue(sql.contains("delete from"), "SQL should contain DELETE FROM"),
                                () -> assertTrue(sql.contains("network.eblprovider"),
                                                "SQL should reference Network.EBLProvider table"),
                                () -> assertTrue(sql.contains("where id"), "SQL should have WHERE id clause"));
        }

        @Test
        @DisplayName("Test findAllActive has @Select with active filter and ORDER BY")
        void testFindAllActiveAnnotation() throws NoSuchMethodException {
                log.debug("Testing findAllActive annotation with active filter");
                Method m = EBLProviderMapper.class.getMethod("findAllActive");

                Select select = m.getAnnotation(Select.class);
                assertNotNull(select, "@Select annotation should be present");

                String sql = select.value()[0].toLowerCase();
                assertAll(
                                () -> assertTrue(sql.contains("select"), "SQL should contain SELECT"),
                                () -> assertTrue(sql.contains("where active"), "SQL should filter by active"),
                                () -> assertTrue(sql.contains("= 1") || sql.contains("=1"),
                                                "SQL should check active = 1"),
                                () -> assertTrue(sql.contains("order by name"), "SQL should order by name"));

                // Verify @ResultMap reuse
                org.apache.ibatis.annotations.ResultMap resultMap = m
                                .getAnnotation(org.apache.ibatis.annotations.ResultMap.class);
                assertNotNull(resultMap, "@ResultMap annotation should be present");
        }

        @Test
        @DisplayName("Test findAll has @Select with ORDER BY name")
        void testFindAllAnnotation() throws NoSuchMethodException {
                log.debug("Testing findAll annotation with ORDER BY");
                Method m = EBLProviderMapper.class.getMethod("findAll");

                Select select = m.getAnnotation(Select.class);
                assertNotNull(select, "@Select annotation should be present");

                String sql = select.value()[0].toLowerCase();
                assertAll(
                                () -> assertTrue(sql.contains("select"), "SQL should contain SELECT"),
                                () -> assertTrue(sql.contains("from"), "SQL should contain FROM"),
                                () -> assertTrue(sql.contains("order by name"), "SQL should order by name"),
                                () -> assertFalse(sql.contains("where"),
                                                "SQL should NOT have WHERE clause (gets all records)"));

                // Verify @ResultMap reuse
                org.apache.ibatis.annotations.ResultMap resultMap = m
                                .getAnnotation(org.apache.ibatis.annotations.ResultMap.class);
                assertNotNull(resultMap, "@ResultMap annotation should be present");
        }

        @Test
        @DisplayName("Test activate has @Update to set active = 1")
        void testActivateAnnotation() throws NoSuchMethodException {
                log.debug("Testing activate annotation (soft activation)");
                Method m = EBLProviderMapper.class.getMethod("activate", Long.class);

                Update update = m.getAnnotation(Update.class);
                assertNotNull(update, "@Update annotation should be present");

                String sql = update.value()[0].toLowerCase();
                assertAll(
                                () -> assertTrue(sql.contains("update"), "SQL should contain UPDATE"),
                                () -> assertTrue(sql.contains("set active"), "SQL should SET active"),
                                () -> assertTrue(sql.contains("= 1") || sql.contains("=1"),
                                                "SQL should set active = 1"),
                                () -> assertTrue(sql.contains("lastmodified"), "SQL should update lastModified"),
                                () -> assertTrue(sql.contains("where id"), "SQL should have WHERE id clause"));
        }

        @Test
        @DisplayName("Test deactivate has @Update to set active = 0")
        void testDeactivateAnnotation() throws NoSuchMethodException {
                log.debug("Testing deactivate annotation (soft deletion)");
                Method m = EBLProviderMapper.class.getMethod("deactivate", Long.class);

                Update update = m.getAnnotation(Update.class);
                assertNotNull(update, "@Update annotation should be present");

                String sql = update.value()[0].toLowerCase();
                assertAll(
                                () -> assertTrue(sql.contains("update"), "SQL should contain UPDATE"),
                                () -> assertTrue(sql.contains("set active"), "SQL should SET active"),
                                () -> assertTrue(sql.contains("= 0") || sql.contains("=0"),
                                                "SQL should set active = 0"),
                                () -> assertTrue(sql.contains("lastmodified"), "SQL should update lastModified"),
                                () -> assertTrue(sql.contains("where id"), "SQL should have WHERE id clause"));
        }

        @Test
        @DisplayName("Test existsAndActive uses efficient EXISTS query")
        void testExistsAndActiveAnnotation() throws NoSuchMethodException {
                log.debug("Testing existsAndActive annotation with EXISTS optimization");
                Method m = EBLProviderMapper.class.getMethod("existsAndActive", Long.class);

                Select select = m.getAnnotation(Select.class);
                assertNotNull(select, "@Select annotation should be present");

                String sql = select.value()[0].toLowerCase();
                assertAll(
                                () -> assertTrue(sql.contains("select"), "SQL should contain SELECT"),
                                () -> assertTrue(sql.contains("case when exists"),
                                                "SQL should use efficient EXISTS check"),
                                () -> assertTrue(sql.contains("where id"), "SQL should filter by id"),
                                () -> assertTrue(sql.contains("active"), "SQL should check active status"),
                                () -> assertTrue(sql.contains("= 1") || sql.contains("=1"),
                                                "SQL should check active = 1"));
        }

        @Test
        @DisplayName("Verify mapper interface has all expected methods and no extras")
        void testMapperMethodCompleteness() {
                log.debug("Testing mapper interface method completeness");
                List<String> expected = List.of(
                                "activate",
                                "deactivate",
                                "deleteById",
                                "existsAndActive",
                                "findAll",
                                "findAllActive",
                                "findById",
                                "findByNameAndCode",
                                "findCarrierConnectedEBLProviders",
                                "insert",
                                "update");

                List<String> actual = Arrays.stream(EBLProviderMapper.class.getDeclaredMethods())
                                .map(Method::getName)
                                .sorted()
                                .toList();

                assertEquals(expected, actual,
                                "Mapper should have exactly the expected methods, no more, no less");
        }

        // ========== MODEL VALIDATION TESTS ==========

        @Test
        @DisplayName("Model validation: blank name and code fail @NotBlank constraint")
        void testValidationViolations() {
                log.debug("Testing model validation failures for blank fields");
                EBLProvider invalid = EBLProvider.builder()
                                .name("") // Blank name (fails @NotBlank)
                                .code("   ") // Whitespace-only code (fails @NotBlank)
                                .active(null) // Null active (allowed - no @NotNull constraint)
                                .build();

                Set<ConstraintViolation<EBLProvider>> violations = validator.validate(invalid);
                assertFalse(violations.isEmpty(), "Should have validation violations");

                Set<String> fields = violations.stream()
                                .map(v -> v.getPropertyPath().toString())
                                .collect(Collectors.toSet());

                assertAll(
                                () -> assertTrue(fields.contains("name"), "Should have violation for blank name"),
                                () -> assertTrue(fields.contains("code"), "Should have violation for whitespace code"),
                                () -> assertEquals(2, violations.size(),
                                                "Should have exactly 2 violations (name and code)"));
        }

        @Test
        @DisplayName("Valid provider passes validation and toString includes key fields")
        void testValidProvider() {
                log.debug("Testing valid provider passes validation");
                EBLProvider valid = buildValidProvider(10L);

                Set<ConstraintViolation<EBLProvider>> violations = validator.validate(valid);
                assertTrue(violations.isEmpty(), "Valid provider should have no violations");

                String s = valid.toString();
                assertAll(
                                () -> assertTrue(s.contains("id:"), "toString should include id"),
                                () -> assertTrue(s.contains("name:"), "toString should include name"),
                                () -> assertTrue(s.contains("code:"), "toString should include code"),
                                () -> assertTrue(s.contains("active:"), "toString should include active"));
        }

        @Test
        @DisplayName("Test @Size constraint for name (max 128 characters)")
        void testNameSizeConstraint() {
                log.debug("Testing name @Size constraint validation");
                EBLProvider validMax = EBLProvider.builder()
                                .name("A".repeat(128)) // Exactly 128 chars (valid)
                                .code("CODE")
                                .active(true)
                                .build();

                assertTrue(validator.validate(validMax).isEmpty(),
                                "Name with 128 characters should be valid");

                EBLProvider invalid = EBLProvider.builder()
                                .name("A".repeat(129)) // 129 chars (exceeds max)
                                .code("CODE")
                                .active(true)
                                .build();

                Set<ConstraintViolation<EBLProvider>> violations = validator.validate(invalid);
                assertTrue(violations.stream()
                                .anyMatch(v -> v.getPropertyPath().toString().equals("name")),
                                "Name exceeding 128 characters should violate @Size constraint");
        }

        @Test
        @DisplayName("Test @Size constraint for code (max 64 characters)")
        void testCodeSizeConstraint() {
                log.debug("Testing code @Size constraint validation");
                EBLProvider validMax = EBLProvider.builder()
                                .name("Provider")
                                .code("C".repeat(64)) // Exactly 64 chars (valid)
                                .active(true)
                                .build();

                assertTrue(validator.validate(validMax).isEmpty(),
                                "Code with 64 characters should be valid");

                EBLProvider invalid = EBLProvider.builder()
                                .name("Provider")
                                .code("C".repeat(65)) // 65 chars (exceeds max)
                                .active(true)
                                .build();

                Set<ConstraintViolation<EBLProvider>> violations = validator.validate(invalid);
                assertTrue(violations.stream()
                                .anyMatch(v -> v.getPropertyPath().toString().equals("code")),
                                "Code exceeding 64 characters should violate @Size constraint");
        }

        // ========== AUDIT TRAIL TESTS ==========

        @Test
        @DisplayName("Audit trail creation generates trail for new provider")
        void testAuditTrailCreation() {
                log.debug("Testing audit trail creation");
                EBLProvider provider = buildValidProvider(5L);
                com.inttra.mercury.auth.model.InttraPrincipal principal = new com.inttra.mercury.auth.model.InttraPrincipal();
                principal.setId("user123");

                List<com.inttra.mercury.audittrail.model.AuditTrail> trails = provider
                                .getAuditTrailsOnCreation(principal);

                assertNotNull(trails, "Audit trails should not be null");
                assertFalse(trails.isEmpty(), "Should generate audit trail for creation");
        }

        @Test
        @DisplayName("Audit trail update with no changes returns empty list")
        void testAuditTrailUpdateNoChanges() {
                log.debug("Testing audit trail update with no field changes");
                EBLProvider provider = buildValidProvider(5L);
                com.inttra.mercury.auth.model.InttraPrincipal principal = new com.inttra.mercury.auth.model.InttraPrincipal();
                principal.setId("user123");

                List<com.inttra.mercury.audittrail.model.AuditTrail> trails = provider.getAuditTrailsOnUpdate(principal,
                                provider);

                assertNotNull(trails, "Audit trails should not be null");
                assertTrue(trails.isEmpty(),
                                "No field changes should result in empty audit trail list");
        }

        @Test
        @DisplayName("Audit trail update with changes generates trail")
        void testAuditTrailUpdateWithChanges() {
                log.debug("Testing audit trail update with field changes");
                EBLProvider original = buildValidProvider(5L);
                EBLProvider modified = EBLProvider.builder()
                                .id(5L)
                                .name("UpdatedName")
                                .code("NEW")
                                .active(false)
                                .build();

                com.inttra.mercury.auth.model.InttraPrincipal principal = new com.inttra.mercury.auth.model.InttraPrincipal();
                principal.setId("user123");

                List<com.inttra.mercury.audittrail.model.AuditTrail> trails = modified.getAuditTrailsOnUpdate(principal,
                                original);

                assertNotNull(trails, "Audit trails should not be null");
                assertFalse(trails.isEmpty(),
                                "Field changes should generate audit trail");
        }

        @Test
        @DisplayName("Audit trail deletion generates trail")
        void testAuditTrailDeletion() {
                log.debug("Testing audit trail deletion");
                EBLProvider provider = buildValidProvider(5L);
                com.inttra.mercury.auth.model.InttraPrincipal principal = new com.inttra.mercury.auth.model.InttraPrincipal();
                principal.setId("user123");

                List<com.inttra.mercury.audittrail.model.AuditTrail> trails = provider
                                .getAuditTrailsOnDeletion(principal);

                assertNotNull(trails, "Audit trails should not be null");
                assertFalse(trails.isEmpty(), "Should generate audit trail for deletion");
        }

        // ========== PERFORMANCE TESTS ==========

        @Test
        @DisplayName("Performance test: 1000 provider creations with validation")
        @Timeout(value = 5, unit = TimeUnit.SECONDS)
        void testPerformanceProviderCreation() {
                long start = System.currentTimeMillis();
                final int iterations = 1000;
                log.debug("Starting performance test with {} iterations", iterations);

                final int[] counts = { 0, 0 }; // [activeCount, validCount]

                for (int i = 0; i < iterations; i++) {
                        EBLProvider p = createVariedTestObject(i);
                        Set<ConstraintViolation<EBLProvider>> violations = validator.validate(p);

                        if (violations.isEmpty()) {
                                counts[1]++;
                        }
                        if (Boolean.TRUE.equals(p.getActive())) {
                                counts[0]++;
                        }
                }

                long duration = System.currentTimeMillis() - start;
                log.info("{} providers created ({} active, {} valid) in {} ms",
                                iterations, counts[0], counts[1], duration);

                assertAll(
                                () -> assertTrue(duration < 5000, "Should complete within 5 seconds"),
                                () -> assertEquals(iterations, counts[1], "All generated providers should be valid"));
        }

        // ========== THREAD SAFETY TESTS ==========

        @Test
        @DisplayName("Thread safety: 15 concurrent reflection and model operations")
        @Timeout(value = 5, unit = TimeUnit.SECONDS)
        void testThreadSafetyConcurrentReflection() throws InterruptedException {
                final int threadCount = 15;
                CountDownLatch latch = new CountDownLatch(threadCount);
                log.debug("Starting thread safety test with {} threads", threadCount);

                for (int t = 0; t < threadCount; t++) {
                        final int threadId = t;
                        new Thread(() -> {
                                try {
                                        // Test concurrent reflection access
                                        Method m = EBLProviderMapper.class.getDeclaredMethods()[0];
                                        assertNotNull(m.getName(), "Method name should not be null");

                                        // Test concurrent model creation and validation
                                        EBLProvider p = createVariedTestObject(threadId);
                                        assertNotNull(p.getCode(), "Provider code should not be null");
                                        assertNotNull(p.getName(), "Provider name should not be null");

                                        // Test concurrent validation
                                        Set<ConstraintViolation<EBLProvider>> violations = validator.validate(p);
                                        assertTrue(violations.isEmpty(),
                                                        "Thread " + threadId + " should create valid provider");

                                        log.debug("Thread {} completed successfully", threadId);
                                } catch (Exception e) {
                                        log.error("Thread {} failed", threadId, e);
                                        fail("Thread " + threadId + " encountered exception: " + e.getMessage());
                                } finally {
                                        latch.countDown();
                                }
                        }).start();
                }

                assertTrue(latch.await(5, TimeUnit.SECONDS),
                                "All threads should complete within timeout");
                log.debug("Thread safety test completed successfully with {} threads", threadCount);
        }

        @Test
        @DisplayName("Thread safety: concurrent annotation access on multiple methods")
        @Timeout(value = 5, unit = TimeUnit.SECONDS)
        void testThreadSafetyConcurrentAnnotationAccess() throws InterruptedException {
                final int threadCount = 15;
                CountDownLatch latch = new CountDownLatch(threadCount);
                log.debug("Starting concurrent annotation access test with {} threads", threadCount);

                String[] methodNames = { "findById", "insert", "update", "deleteById", "findAll" };

                for (int t = 0; t < threadCount; t++) {
                        final int threadId = t;
                        new Thread(() -> {
                                try {
                                        // Each thread accesses different method annotations
                                        String methodName = methodNames[threadId % methodNames.length];
                                        Method[] methods = EBLProviderMapper.class.getDeclaredMethods();

                                        for (Method m : methods) {
                                                if (m.getName().equals(methodName)) {
                                                        // Access annotations concurrently
                                                        Select select = m.getAnnotation(Select.class);
                                                        Insert insert = m.getAnnotation(Insert.class);
                                                        Update update = m.getAnnotation(Update.class);
                                                        Delete delete = m.getAnnotation(Delete.class);

                                                        // At least one annotation should be present
                                                        assertTrue(select != null || insert != null ||
                                                                        update != null || delete != null,
                                                                        "Method should have at least one MyBatis annotation");

                                                        log.debug("Thread {} accessed annotations for {}", threadId,
                                                                        methodName);
                                                        break;
                                                }
                                        }
                                } catch (Exception e) {
                                        log.error("Thread {} failed during annotation access", threadId, e);
                                        fail("Thread " + threadId + " encountered exception: " + e.getMessage());
                                } finally {
                                        latch.countDown();
                                }
                        }).start();
                }

                assertTrue(latch.await(5, TimeUnit.SECONDS),
                                "All threads should complete annotation access within timeout");
                log.debug("Concurrent annotation access test completed successfully");
        }
}
