package com.inttra.mercury.cam.supply.service;

import com.google.common.collect.ImmutableList;
import com.inttra.mercury.cam.core.ValidationTestBase;
import com.inttra.mercury.cam.core.model.RateType;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.supply.model.MultiSupply;
import com.inttra.mercury.cam.supply.model.RatedWeeklyQuantity;
import com.inttra.mercury.cam.supply.model.Supply;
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
        assertThat(multiSupply.toSupplies()).hasSize(10);
        for (Supply supply : multiSupply.toSupplies()) {
            assertThat(supply.getDetails()).isEqualTo(multiSupply.getDetails());
            assertThat(supply.getRateType()).isEqualTo(RateType.FAK);
            assertThat(supply.getTeuQuantity()).isLessThanOrEqualTo(SUPPLIES_COUNT);
            assertThat(supply.getYearAndWeek()).isLessThanOrEqualTo(201700 + SUPPLIES_COUNT);
        }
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
        assertThat(validationErrors).contains(emptyError("supplies"));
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
        assertThat(validationErrors).contains(nullError("details.contractId"));
        assertThat(validationErrors).contains(nullError("details.supplyBy"));
        assertThat(validationErrors).contains(nullError("details.carrierParticipantId"));
        assertThat(validationErrors).contains(nullError("details.tradeLane"));
        assertThat(validationErrors).contains(nullError("details.serviceId"));
    }

    @Test
    public void shouldInvalidateTimetable() {
        // given
        multiSupply.setSupplies(ImmutableList.of(new RatedWeeklyQuantity()));

        //when
        Set<ConstraintViolation<MultiSupply>> constraintViolations = validator.validate(multiSupply);

        //then
        assertThat(constraintViolations).isNotEmpty().hasSize(4);
        final List<ValidationError> validationErrors = convertToValidationErrors(constraintViolations);
        assertThat(validationErrors).contains(nullError("supplies[0].rateType"));
        assertThat(validationErrors).contains(nullError("supplies[0].yearAndWeek"));
        assertThat(validationErrors).contains(new ValidationError(
                "supplies[0].yearAndWeekValid",
                YEAR_AND_WEEK_IS_INVALID));
        assertThat(validationErrors).contains(new ValidationError("supplies[0].teuQuantity", MIN_1_VIOLATION));
    }

    private MultiSupply createMultiSupply() {
        MultiSupply multiSupply = new MultiSupply();
        SupplyDetails details = new SupplyDetails();
        details.setCarrierParticipantId(119);
        details.setContractId("New Contract Id|from|to");
        details.setServiceId(221);
        details.setSupplyBy(SupplyBy.SERVICE);
        details.setTradeLane("Asia-To-Europe");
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
