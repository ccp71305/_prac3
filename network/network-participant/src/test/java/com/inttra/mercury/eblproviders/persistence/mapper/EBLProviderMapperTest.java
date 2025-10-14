package com.inttra.mercury.eblproviders.persistence.mapper;

import com.inttra.mercury.eblproviders.model.EBLProvider;
import org.apache.ibatis.annotations.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import jakarta.validation.ConstraintViolation;

import java.lang.reflect.Method;
import java.util.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link EBLProviderMapper} using reflection & model validation.
 * We do not spin up a MyBatis session; instead we assert annotation correctness,
 * SQL structure, model validation constraints, audit trail logic branches, performance & concurrency.
 */
@Execution(ExecutionMode.CONCURRENT)
@lombok.extern.slf4j.Slf4j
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

    // --------------------------- Annotation / SQL tests ---------------------------
    @Test
    @DisplayName("Test findById mapping & SQL")
    void testFindByIdAnnotation() throws NoSuchMethodException {
        Method m = EBLProviderMapper.class.getMethod("findById", Long.class);
        Select select = m.getAnnotation(Select.class);
        assertNotNull(select);
        String sql = select.value()[0].toLowerCase();
        assertTrue(sql.contains("from network.eblprovider"));
        Results results = m.getAnnotation(Results.class);
        assertNotNull(results);
        List<String> props = Arrays.stream(results.value()).map(Result::property).toList();
        assertTrue(props.containsAll(List.of("id","name","code","active","created","lastModified")));
    }

    @Test
    @DisplayName("Test findByNameAndCode annotation reuse of ResultMap")
    void testFindByNameAndCode() throws NoSuchMethodException {
        Method m = EBLProviderMapper.class.getMethod("findByNameAndCode", String.class, String.class);
        Select select = m.getAnnotation(Select.class);
        assertNotNull(select);
        String sql = select.value()[0].toLowerCase();
        assertTrue(sql.contains("where name = #{name}"));
        assertTrue(sql.contains("and code = #{code}"));
        assertNotNull(m.getAnnotation(org.apache.ibatis.annotations.ResultMap.class));
    }

    @Test
    @DisplayName("Test insert annotation and generated keys")
    void testInsertAnnotation() throws NoSuchMethodException {
        Method m = EBLProviderMapper.class.getMethod("insert", EBLProvider.class);
        Insert insert = m.getAnnotation(Insert.class);
        assertNotNull(insert);
        String sql = insert.value()[0].toLowerCase();
        assertTrue(sql.startsWith("insert into network.eblprovider"));
        Options options = m.getAnnotation(Options.class);
        assertNotNull(options);
        assertTrue(options.useGeneratedKeys());
        assertEquals("id", options.keyProperty());
    }

    @Test
    @DisplayName("Test update annotation")
    void testUpdateAnnotation() throws NoSuchMethodException {
        Method m = EBLProviderMapper.class.getMethod("update", EBLProvider.class);
        Update update = m.getAnnotation(Update.class);
        assertNotNull(update);
        assertTrue(update.value()[0].toLowerCase().startsWith("update network.eblprovider"));
    }

    @Test
    @DisplayName("Test deleteById annotation")
    void testDeleteAnnotation() throws NoSuchMethodException {
        Method m = EBLProviderMapper.class.getMethod("deleteById", Long.class);
        Delete delete = m.getAnnotation(Delete.class);
        assertNotNull(delete);
        assertTrue(delete.value()[0].toLowerCase().contains("delete from network.eblprovider"));
    }

    @Test
    @DisplayName("Test findAllActive annotation")
    void testFindAllActiveAnnotation() throws NoSuchMethodException {
        Method m = EBLProviderMapper.class.getMethod("findAllActive");
        Select select = m.getAnnotation(Select.class);
        assertNotNull(select);
        assertTrue(select.value()[0].toLowerCase().contains("where active = 1"));
    }

    @Test
    @DisplayName("Test findAll annotation")
    void testFindAllAnnotation() throws NoSuchMethodException {
        Method m = EBLProviderMapper.class.getMethod("findAll");
        Select select = m.getAnnotation(Select.class);
        assertNotNull(select);
        assertTrue(select.value()[0].toLowerCase().contains("order by name"));
    }

    @Test
    @DisplayName("Test activate annotation")
    void testActivateAnnotation() throws NoSuchMethodException {
        Method m = EBLProviderMapper.class.getMethod("activate", Long.class);
        Update update = m.getAnnotation(Update.class);
        assertNotNull(update);
        assertTrue(update.value()[0].toLowerCase().contains("set active = 1"));
    }

    @Test
    @DisplayName("Test deactivate annotation")
    void testDeactivateAnnotation() throws NoSuchMethodException {
        Method m = EBLProviderMapper.class.getMethod("deactivate", Long.class);
        Update update = m.getAnnotation(Update.class);
        assertNotNull(update);
        assertTrue(update.value()[0].toLowerCase().contains("set active = 0"));
    }

    @Test
    @DisplayName("Test existsAndActive annotation")
    void testExistsAndActiveAnnotation() throws NoSuchMethodException {
        Method m = EBLProviderMapper.class.getMethod("existsAndActive", Long.class);
        Select select = m.getAnnotation(Select.class);
        assertNotNull(select);
        String sql = select.value()[0].toLowerCase();
        assertTrue(sql.contains("select case when exists"));
        assertTrue(sql.contains("active = 1"));
    }

    @Test
    @DisplayName("Test no unexpected public methods")
    void testNoExtraMethods() {
        List<String> expected = List.of("findById","findByNameAndCode","insert","update","deleteById","findAllActive","findAll","activate","deactivate","existsAndActive");
        List<String> actual = Arrays.stream(EBLProviderMapper.class.getDeclaredMethods()).map(Method::getName).sorted().toList();
        assertEquals(expected.stream().sorted().toList(), actual);
    }

    // --------------------------- Model validation tests ---------------------------
    @Test
    @DisplayName("Constraint violations for blank name & code & null active")
    void testValidationViolations() {
        EBLProvider invalid = EBLProvider.builder()
                .name("")
                .code(" ")
                .active(null)
                .build();
        Set<ConstraintViolation<EBLProvider>> violations = validator.validate(invalid);
        assertFalse(violations.isEmpty());
        Set<String> fields = violations.stream().map(v -> v.getPropertyPath().toString()).collect(Collectors.toSet());
        assertTrue(fields.contains("name"));
        assertTrue(fields.contains("code"));
        assertTrue(fields.contains("active"));
    }

    @Test
    @DisplayName("Valid provider yields no violations & toString content")
    void testValidProvider() {
        EBLProvider valid = buildValidProvider(10L);
        Set<ConstraintViolation<EBLProvider>> violations = validator.validate(valid);
        assertTrue(violations.isEmpty());
        String s = valid.toString();
        assertTrue(s.contains("name:"));
        assertTrue(s.contains("code:"));
    }

    @Test
    @DisplayName("Audit trail branches: creation, update diff/no-diff, deletion")
    void testAuditTrailBranches() {
        EBLProvider original = buildValidProvider(5L);
        com.inttra.mercury.auth.model.InttraPrincipal principal = new com.inttra.mercury.auth.model.InttraPrincipal();
        principal.setId("user1");

        // Creation
        List<com.inttra.mercury.audittrail.model.AuditTrail> creation = original.getAuditTrailsOnCreation(principal);
        assertEquals(1, creation.size());

        // No diff update
        assertTrue(original.getAuditTrailsOnUpdate(principal, original).isEmpty());

        // Diff update
        EBLProvider modified = EBLProvider.builder()
                .id(5L)
                .name("ProviderName2")
                .code("PRV2")
                .active(false)
                .build();
        List<com.inttra.mercury.audittrail.model.AuditTrail> diff = modified.getAuditTrailsOnUpdate(principal, original);
        assertEquals(1, diff.size());

        // Deletion
        List<com.inttra.mercury.audittrail.model.AuditTrail> deletion = original.getAuditTrailsOnDeletion(principal);
        assertEquals(1, deletion.size());
    }

    // --------------------------- Performance & concurrency ---------------------------
    @Test
    @DisplayName("Performance: 1000 varied providers under 2s")
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    void testPerformanceVariedProviders() {
        int iterations = 1000;
        long start = System.currentTimeMillis();
        int activeCount = 0;
        for (int i = 0; i < iterations; i++) {
            EBLProvider p = createVariedTestObject(i);
            if (Boolean.TRUE.equals(p.getActive())) activeCount++;
        }
        long duration = System.currentTimeMillis() - start;
        log.info("Built {} providers, {} active, in {} ms", iterations, activeCount, duration);
        assertTrue(duration < 2000);
    }

    @Test
    @DisplayName("Thread safety: 15 concurrent varied builds & reflection")
    @Timeout(value = 3, unit = TimeUnit.SECONDS)
    void testThreadSafety() throws InterruptedException {
        int threads = 15;
        CountDownLatch latch = new CountDownLatch(threads);
        for (int t = 0; t < threads; t++) {
            final int idx = t;
            new Thread(() -> {
                try {
                    Method m = EBLProviderMapper.class.getDeclaredMethods()[0];
                    assertNotNull(m.getName());
                    EBLProvider p = createVariedTestObject(idx);
                    assertNotNull(p.getCode());
                } finally { latch.countDown(); }
            }).start();
        }
        assertTrue(latch.await(3, TimeUnit.SECONDS));
    }
}
