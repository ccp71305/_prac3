package com.inttra.mercury.cam.supply.service;

import com.google.common.collect.ImmutableList;
import com.inttra.mercury.cam.core.ValidationTestBase;
import com.inttra.mercury.cam.core.model.RateType;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.core.validation.ContainerQuantity;
import com.inttra.mercury.cam.core.validation.ErrorMessages;
import com.inttra.mercury.cam.supply.model.MultiSupply;
import com.inttra.mercury.cam.supply.model.RatedWeeklyQuantity;
import com.inttra.mercury.cam.supply.model.SupplyBy;
import com.inttra.mercury.cam.supply.model.SupplyDetails;
import org.junit.Before;
import org.junit.Test;

import javax.validation.ConstraintViolation;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

public class MultiSupplyValidationTest extends ValidationTestBase<MultiSupply> {
    private static final int SUPPLIES_COUNT = 10;
    private MultiSupply multiSupply;

    @Before
    public void setUp() {
        multiSupply = createMultiSupply();
    }

    @Test
    public void testValidSupply() {
        // given
        //when
        Set<ConstraintViolation<MultiSupply>> constraintViolations = validator.validate(multiSupply);

        //then
        assertThat(constraintViolations).isEmpty();
    }

    @Test
    public void shouldInvalidateEmptyDetailsAndTimetable() {
        // given
        multiSupply.setDetails(null);
        multiSupply.setSupplies(Collections.emptyList());

        //when
        Set<ConstraintViolation<MultiSupply>> constraintViolations = validator.validate(multiSupply);

        //then
        assertThat(constraintViolations).isNotEmpty().hasSize(2);
        final List<ValidationError> validationErrors = convertToValidationErrors(constraintViolations);
        assertThat(validationErrors).contains(nullError("details"));
        assertThat(validationErrors).contains(new ValidationError("supplies", ErrorMessages.NO_CONTAINERS_SCHEDULED));
    }

    @Test
    public void shouldInvalidateDetails() {
        // given
        multiSupply.setDetails(new SupplyDetails());

        //when
        Set<ConstraintViolation<MultiSupply>> constraintViolations = validator.validate(multiSupply);

        //then
        assertThat(constraintViolations).isNotEmpty().hasSize(5);
        final List<ValidationError> validationErrors = convertToValidationErrors(constraintViolations);
        assertThat(validationErrors).contains(new ValidationError("details.contractId",
                ErrorMessages.CONTRACT_IS_REQUIRED));
        assertThat(validationErrors).contains(nullError("details.supplyBy"));
        assertThat(validationErrors).contains(new ValidationError("details.carrierParticipantId",
                ErrorMessages.CARRIER_INVALID));
        assertThat(validationErrors).contains(new ValidationError("details.tradeLane",
                ErrorMessages.TRADE_LANE_INVALID));
        assertThat(validationErrors).contains(new ValidationError("details.serviceId",
                ErrorMessages.CARRIER_SERVICE_INVALID));
    }

    @Test
    public void shouldInvalidateTimetable() {
        // given
        multiSupply.getDetails().setSupplyBy(SupplyBy.PORT);
        multiSupply.setSupplies(ImmutableList.of(new RatedWeeklyQuantity()));

        //when
        Set<ConstraintViolation<MultiSupply>> constraintViolations = validator.validate(multiSupply);

        //then
        assertThat(constraintViolations).isNotEmpty().hasSize(4);
        final List<ValidationError> validationErrors = convertToValidationErrors(constraintViolations);
        assertThat(validationErrors).contains(nullError("supplies[0].rateType"));
        assertThat(validationErrors).contains(new ValidationError(
                "supplies[0].yearAndWeek",
                YEAR_AND_WEEK_IS_INVALID));
        assertThat(validationErrors).contains(new ValidationError("supplies[0].teuQuantity", ContainerQuantity.MESSAGE));
        assertThat(validationErrors).contains(new ValidationError("portPopulatedForSupplyByPort",
                "No portLocationId specified in supplies for supply by port"));
    }

    private MultiSupply createMultiSupply() {
        MultiSupply multiSupply = new MultiSupply();
        SupplyDetails details = new SupplyDetails();
        details.setCarrierParticipantId(119);
        details.setContractId("New Contract Id|from|to");
        details.setServiceId(221);
        details.setSupplyBy(SupplyBy.SERVICE);
        details.setTradeLane("AS-EU");
        multiSupply.setDetails(details);
        ArrayList<RatedWeeklyQuantity> supplies = new ArrayList<>();
        for (int i = 1; i <= SUPPLIES_COUNT; i++) {
            RatedWeeklyQuantity ratedWeeklyQuantity = new RatedWeeklyQuantity();
            ratedWeeklyQuantity.setTeuQuantity(i);
            ratedWeeklyQuantity.setRateType(RateType.FAK);
            ratedWeeklyQuantity.setYearAndWeek(new YearAndWeek(2017, i).toInt());
            supplies.add(ratedWeeklyQuantity);
        }
        multiSupply.setSupplies(supplies);
        return multiSupply;
    }
}
