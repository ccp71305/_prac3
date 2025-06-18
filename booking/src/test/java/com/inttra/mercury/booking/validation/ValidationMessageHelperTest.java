package com.inttra.mercury.booking.validation;

import com.inttra.mercury.booking.carrierrule.model.Condition;
import com.inttra.mercury.booking.carrierrule.model.ConditionOperator;
import com.inttra.mercury.booking.carrierrule.model.Operator;
import com.inttra.mercury.booking.carrierrule.model.OptionalValidation;
import com.inttra.mercury.booking.carrierrule.model.TargetType;
import com.inttra.mercury.booking.carrierrule.model.ValueType;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Common.Artifacts.Dimension;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Types.DimensionType;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.OutOfGaugeDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.testng.Assert;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.when;

public class ValidationMessageHelperTest {

    @Test
    public void testOOGInvalidDataTypeMsg(){

       OutOfGaugeDetails outOfGaugeDetails =  OutOfGaugeDetails.builder()
                        .length(Dimension.builder().type(DimensionType.Feet).value(830.0).build())
                        .width(Dimension.builder().type(DimensionType.Feet).value(830.0).build())
                        .height(Dimension.builder().type(DimensionType.Feet).value(830.0).build()).build();


        List<Condition> conditionList = new ArrayList<>();
        conditionList.add(Condition.builder().targetType(TargetType.CHANNEL)
                .valueType(ValueType.CHANNEL).values(Collections.singletonList("WEB")).operator(Operator.EQ).build());
        conditionList.add(Condition.builder().targetType(TargetType.OOG_HEIGHT)
                .valueType(ValueType.FEET).values(Collections.singletonList("INVALID")).operator(Operator.LESS_THAN_OR_EQUAL).build());
        conditionList.add(Condition.builder().targetType(TargetType.OOG_LENGTH)
                .valueType(ValueType.METER).values(Collections.singletonList("INVALID")).operator(Operator.LESS_THAN_OR_EQUAL).build());
        conditionList.add(Condition.builder().targetType(TargetType.OOG_WIDTH)
                .valueType(ValueType.METER).values(Collections.singletonList("INVALID")).operator(Operator.LESS_THAN_OR_EQUAL).build());


        OptionalValidation rule = OptionalValidation.builder()
                .ruleName(CarrierValidations.OOG_WITHIN_CONSTRAINTS)
                .conditionOperator(ConditionOperator.OR)
                .conditions(conditionList)
                .build();



       String msg = ValidationMessageHelper.resolveOOGErrorMessage(Optional.of(rule),outOfGaugeDetails);

        Assert.assertEquals(msg, "Height: INVALID Feet, Length: INVALID Feet, Width: INVALID Feet");
    }

    @Test
    public void testOOGValidDataTypeMsg(){

        OutOfGaugeDetails outOfGaugeDetails =  OutOfGaugeDetails.builder()
                .length(Dimension.builder().type(DimensionType.Feet).value(830.0).build())
                .width(Dimension.builder().type(DimensionType.Meter).value(830.0).build())
                .height(Dimension.builder().type(DimensionType.Feet).value(830.0).build()).build();


        List<Condition> conditionList = new ArrayList<>();
        conditionList.add(Condition.builder().targetType(TargetType.CHANNEL)
                .valueType(ValueType.CHANNEL).values(Collections.singletonList("WEB")).operator(Operator.EQ).build());
        conditionList.add(Condition.builder().targetType(TargetType.OOG_HEIGHT)
                .valueType(ValueType.METER).values(Collections.singletonList("830")).operator(Operator.GREATER_THAN).build());
        conditionList.add(Condition.builder().targetType(TargetType.OOG_LENGTH)
                .valueType(ValueType.METER).values(Collections.singletonList("253")).operator(Operator.GREATER_THAN).build());
        conditionList.add(Condition.builder().targetType(TargetType.OOG_WIDTH)
                .valueType(ValueType.FEET).values(Collections.singletonList("253")).operator(Operator.GREATER_THAN).build());


        OptionalValidation rule = OptionalValidation.builder()
                .ruleName(CarrierValidations.OOG_WITHIN_CONSTRAINTS)
                .conditionOperator(ConditionOperator.OR)
                .conditions(conditionList)
                .build();



        String msg = ValidationMessageHelper.resolveOOGErrorMessage(Optional.of(rule),outOfGaugeDetails);

        Assert.assertEquals(msg, "Height: 2723.0 Feet, Length: 830.0 Feet, Width: 77.0 Meter");
    }

    @Test
    public void testMissingValMsg(){

        OutOfGaugeDetails outOfGaugeDetails =  OutOfGaugeDetails.builder()
                .width(Dimension.builder().type(DimensionType.Meter).value(830.0).build())
                .height(Dimension.builder().type(DimensionType.Feet).value(830.0).build()).build();


        List<Condition> conditionList = new ArrayList<>();
        conditionList.add(Condition.builder().targetType(TargetType.CHANNEL)
                .valueType(ValueType.CHANNEL).values(Collections.singletonList("WEB")).operator(Operator.EQ).build());
        conditionList.add(Condition.builder().targetType(TargetType.OOG_HEIGHT)
                .valueType(ValueType.FEET).values(Collections.singletonList("830")).operator(Operator.GREATER_THAN).build());
        conditionList.add(Condition.builder().targetType(TargetType.OOG_LENGTH)
                .valueType(ValueType.METER).values(Collections.singletonList("253")).operator(Operator.GREATER_THAN).build());
        conditionList.add(Condition.builder().targetType(TargetType.OOG_WIDTH)
                .valueType(ValueType.METER).values(Collections.singletonList("253")).operator(Operator.GREATER_THAN).build());


        OptionalValidation rule = OptionalValidation.builder()
                .ruleName(CarrierValidations.OOG_WITHIN_CONSTRAINTS)
                .conditionOperator(ConditionOperator.OR)
                .conditions(conditionList)
                .build();



        String msg = ValidationMessageHelper.resolveOOGErrorMessage(Optional.of(rule),outOfGaugeDetails);

        Assert.assertEquals(msg, "Height: 830.0 Feet, Length: 253.0 Meter, Width: 253.0 Meter");
    }

    @Test
    public void testResolveOOGErrorMessage_EmptyConditions() {
        OutOfGaugeDetails outOfGaugeDetails = OutOfGaugeDetails.builder().build();
        OptionalValidation rule = OptionalValidation.builder().conditions(Collections.emptyList()).build();

        String msg = ValidationMessageHelper.resolveOOGErrorMessage(Optional.of(rule), outOfGaugeDetails);

        Assert.assertEquals(msg, "");
    }
    
    @Test
    public void testResolveOOGErrorMessage_NullDimensionType() {
        OutOfGaugeDetails outOfGaugeDetails = OutOfGaugeDetails.builder()
                .length(Dimension.builder().type(null).value(100.0).build())
                .build();

        List<Condition> conditions = Collections.singletonList(
                Condition.builder().targetType(TargetType.OOG_LENGTH).valueType(ValueType.METER).values(Collections.singletonList("100")).build()
        );

        OptionalValidation rule = OptionalValidation.builder().conditions(conditions).build();

        String msg = ValidationMessageHelper.resolveOOGErrorMessage(Optional.of(rule), outOfGaugeDetails);

        Assert.assertEquals(msg, "Length: 100.0 null");
    }

}
