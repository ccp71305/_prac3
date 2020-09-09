package com.inttra.mercury.optionalvalidations.service;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.optionalvalidations.model.ChargeType;
import com.inttra.mercury.optionalvalidations.model.Condition;
import com.inttra.mercury.optionalvalidations.model.ConditionOperator;
import com.inttra.mercury.optionalvalidations.model.ModuleType;
import com.inttra.mercury.optionalvalidations.model.Operator;
import com.inttra.mercury.optionalvalidations.model.OptionalValidation;
import com.inttra.mercury.optionalvalidations.model.RuleParameters;
import com.inttra.mercury.optionalvalidations.model.TargetType;
import com.inttra.mercury.optionalvalidations.model.ValueType;
import com.inttra.mercury.optionalvalidations.persistance.OptionalValidationsDao;
import com.inttra.mercury.util.JsonSupport;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class OptionalValidationsServiceTest {

    private OptionalValidationsDao optionalValidationsDao;
    private OptionalValidation activeOv;
    private OptionalValidation inactiveOv;
    private OptionalValidationsService optionalValidationsService;

    private final int inttraCompanyId = 888999;

    @Before
    public void setUp() throws Exception {
        optionalValidationsDao = mock(OptionalValidationsDao.class);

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

        when(optionalValidationsDao.findByModuleAndCompanyId(eq(ModuleType.Booking),eq(inttraCompanyId), eq(false))).thenReturn(Collections.singletonList(activeOv));
        when(optionalValidationsDao.findByModuleAndCompanyId(eq(ModuleType.Booking),eq(inttraCompanyId), eq(true))).thenReturn(Arrays.asList(activeOv , inactiveOv));

        optionalValidationsService = new OptionalValidationsService(optionalValidationsDao);
    }

    @Test
    public void createOrUpdate() {
        User user = genTestUser(inttraCompanyId);
        when(optionalValidationsDao.save(any(OptionalValidation.class))).thenReturn(activeOv);
        OptionalValidation resultOv = optionalValidationsService.createOrUpdate(user, activeOv);
        Assert.assertNotNull(resultOv);
        Assert.assertEquals(resultOv, activeOv);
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
}