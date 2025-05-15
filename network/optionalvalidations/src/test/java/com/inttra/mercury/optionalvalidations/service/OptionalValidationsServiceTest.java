package com.inttra.mercury.optionalvalidations.service;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.optionalvalidations.model.*;
import com.inttra.mercury.optionalvalidations.persistance.OptionalValidationDefinitionDao;
import com.inttra.mercury.optionalvalidations.persistance.OptionalValidationsDao;
import com.inttra.mercury.util.JsonSupport;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import jakarta.ws.rs.BadRequestException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

public class OptionalValidationsServiceTest {

    private OptionalValidationsDao optionalValidationsDao;
    private OptionalValidation activeOv;
    private OptionalValidation inactiveOv;
    private OptionalValidationsService optionalValidationsService;
    private OptionalValidationDefinitionDao optionalValidationDefinitionDao;

    private final int inttraCompanyId = 888999;

    @Before
    public void setUp() throws Exception {
        optionalValidationsDao = mock(OptionalValidationsDao.class);
        optionalValidationDefinitionDao = mock(OptionalValidationDefinitionDao.class);

        activeOv = OptionalValidation.builder()
                .hashKey(UUID.randomUUID().toString())
                .inttraCompanyId(inttraCompanyId).moduleType(ModuleType.Booking).activeFlag(true)
                .ruleName("TestRuleOne")
                .validationType("error")
                .build();

        inactiveOv = OptionalValidation.builder()
                .hashKey(UUID.randomUUID().toString())
                .inttraCompanyId(inttraCompanyId).moduleType(ModuleType.Booking).activeFlag(false)
                .ruleName("TestRuleTwo")
                .validationType("warning")
                .build();

        OptionalValidationDefinition definition1 = OptionalValidationDefinition.builder().id(1).module("Booking")
                .value(OptionalValidationDefinitionValue.builder().originalValue("OriginalValue1").displayValue("displayValue1").description("description1").build()).build();
        OptionalValidationDefinition definition2 = OptionalValidationDefinition.builder().id(2).module("Booking")
                .value(OptionalValidationDefinitionValue.builder().originalValue("OriginalValue2").displayValue("displayValue2").description("description2").build()).build();
        OptionalValidationDefinition definition3 = OptionalValidationDefinition.builder().id(1).module("Booking")
                .value(OptionalValidationDefinitionValue.builder().originalValue("OriginalValue3").displayValue("displayValue3").description("description3").build()).build();
        when(optionalValidationDefinitionDao.getOptionalValidationDefinitions()).thenReturn(Arrays.asList(definition1, definition2, definition3));

        when(optionalValidationsDao.findByModuleAndCompanyId(eq(ModuleType.Booking),eq(inttraCompanyId), eq(false))).thenReturn(Collections.singletonList(activeOv));
        when(optionalValidationsDao.findByModuleAndCompanyId(eq(ModuleType.Booking),eq(inttraCompanyId), eq(true))).thenReturn(Arrays.asList(activeOv , inactiveOv));

        optionalValidationsService = new OptionalValidationsService(optionalValidationsDao, optionalValidationDefinitionDao);
    }

    @Test
    public void createOrUpdate() {
        User user = genTestUser(inttraCompanyId);
        when(optionalValidationsDao.save(any(OptionalValidation.class))).thenReturn(activeOv);
        OptionalValidation resultOv = optionalValidationsService.createOrUpdate(user, activeOv);
        Assert.assertNotNull(resultOv);
        Assert.assertEquals(resultOv, activeOv);
    }

    @Test (expected = BadRequestException.class)
    public void createOrUpdateEx() {
        User user = genTestUser(inttraCompanyId);
        OptionalValidation testOV = OptionalValidation.builder().validationType("ABC").build();
        optionalValidationsService.createOrUpdate(user, testOV);
    }

    @Test
    public void defaulValidationType() {
        OptionalValidation testOV = OptionalValidation.builder().build();
        Assert.assertEquals(ValidationType.error.name(), testOV.getValidationType());
    }

    @Test
    public void findByHashKey() {
    }

    @Test
    public void findOptionalValidation() {

        List<OptionalValidation> activeOptionalValidationList = optionalValidationsService.findOptionalValidation(ModuleType.Booking, inttraCompanyId, false);
        Assert.assertNotNull(activeOptionalValidationList);
        Assert.assertEquals(1, activeOptionalValidationList.size());
        Assert.assertEquals(activeOv, activeOptionalValidationList.get(0));

        List<OptionalValidation> optionalValidationList = optionalValidationsService.findOptionalValidation(ModuleType.Booking, inttraCompanyId, true);
        Assert.assertNotNull(optionalValidationList);
        Assert.assertEquals(2, optionalValidationList.size());
        Assert.assertTrue(optionalValidationList.contains(activeOv));
        Assert.assertTrue(optionalValidationList.contains(inactiveOv));

    }

    private final User genTestUser(int companyId) {
        User user = new User();
        user.setUserId(78277837);
        user.setCompanyId(companyId);
        user.setFirstName("John");
        user.setSurName("");
        user.setId(String.valueOf(user.getUserId()));
        user.setLoginName("John Smith");
        user.setRoles(Arrays.asList("Booking").stream().collect(Collectors.toSet()));
        user.setChannel("WEB");
        return user;
    }

    public void generateSampleRequest() {
        OptionalValidation ov = OptionalValidation.builder()
                .inttraCompanyId(888999)
                .moduleType(ModuleType.Booking)
                .ruleName("TestRuleOne")
                .conditions(Arrays.asList(Condition.builder()
                        .targetType(TargetType.PLACE_OF_RECEIPT)
                        .valueType(ValueType.UNLOC)
                        .operator(Operator.EQ)
                        .values(Arrays.asList("USNYC"))
                        .build()))
                .conditionOperator(ConditionOperator.AND)
                .ruleParameters(RuleParameters.builder().chargeTypes(Arrays.asList(ChargeType.DestinationHaulage)).build())
                .build();

        System.out.println(JsonSupport.toJson(ov));
    }

    @Test
    public void testGetOptionalValidationDefinitions() {
        List<OptionalValidationDefinition> optionalValidationDefinitionList = optionalValidationsService.getOptionalValidationDefinitions();
        Assert.assertNotNull(optionalValidationDefinitionList);
        Assert.assertEquals(3, optionalValidationDefinitionList.size());
        verify(optionalValidationDefinitionDao).getOptionalValidationDefinitions();
        verifyNoMoreInteractions(optionalValidationDefinitionDao);
    }

    @Test
    public void getOptionalValidations_returnsEmptyListWhenCompanyIdIsBlank() {
        OptionalValidationServiceCacheImpl service = new OptionalValidationServiceCacheImpl(companyIdToOVCache);
        List<OptionalValidation> result = service.getOptionalValidations(" ");
        assertTrue(result.isEmpty());
    }

    @Test
    public void getOptionalValidations_returnsEmptyListWhenCacheReturnsEmpty() {
        when(companyIdToOVCache.getValue("companyId")).thenReturn(Optional.empty());
        OptionalValidationServiceCacheImpl service = new OptionalValidationServiceCacheImpl(companyIdToOVCache);
        List<OptionalValidation> result = service.getOptionalValidations("companyId");
        assertTrue(result.isEmpty());
    }

    @Test
    public void getOptionalValidations_returnsValidationsFromCache() {
        List<OptionalValidation> validations = List.of(new OptionalValidation("rule1"), new OptionalValidation("rule2"));
        when(companyIdToOVCache.getValue("companyId")).thenReturn(Optional.of(validations));
        OptionalValidationServiceCacheImpl service = new OptionalValidationServiceCacheImpl(companyIdToOVCache);
        List<OptionalValidation> result = service.getOptionalValidations("companyId");
        assertEquals(validations, result);
    }

    @Test
    public void listOptionalValidations_returnsEmptySetWhenNoValidationsExist() {
        when(companyIdToOVCache.getValue("carrierId")).thenReturn(Optional.empty());
        OptionalValidationServiceCacheImpl service = new OptionalValidationServiceCacheImpl(companyIdToOVCache);
        Set<String> result = service.listOptionalValidations("carrierId");
        assertTrue(result.isEmpty());
    }

    @Test
    public void listOptionalValidations_filtersOutNullValues() {
        List<OptionalValidation> validations = List.of(
                new OptionalValidation("rule1"),
                null,
                new OptionalValidation(null),
                new OptionalValidation("rule2")
        );
        when(companyIdToOVCache.getValue("carrierId")).thenReturn(Optional.of(validations));
        OptionalValidationServiceCacheImpl service = new OptionalValidationServiceCacheImpl(companyIdToOVCache);
        Set<String> result = service.listOptionalValidations("carrierId");
        assertEquals(Set.of("rule1", "rule2"), result);
    }
}