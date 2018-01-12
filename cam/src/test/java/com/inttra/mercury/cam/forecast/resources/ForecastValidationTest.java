package com.inttra.mercury.cam.forecast.resources;

import com.google.common.collect.ImmutableList;
import com.inttra.mercury.cam.core.ValidationTestBase;
import com.inttra.mercury.cam.core.model.Seaport;
import com.inttra.mercury.cam.core.validation.ContainerQuantity;
import com.inttra.mercury.cam.forecast.model.AllocationPreference;
import com.inttra.mercury.cam.forecast.model.ForecastDetails;
import com.inttra.mercury.cam.forecast.model.MultiForecast;
import com.inttra.mercury.cam.forecast.model.WeeklyQuantity;
import org.junit.Before;
import org.junit.Test;

import javax.validation.ConstraintViolation;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import static com.inttra.mercury.cam.core.model.RateType.FAK;
import static com.inttra.mercury.cam.core.model.RateType.NAC;
import static org.assertj.core.api.Assertions.assertThat;

public class ForecastValidationTest extends ValidationTestBase<MultiForecast> {
    private static final String SAME_PORTS_ERROR = "Port of Load and Port of Discharge cannot be same";
    private static final String INVALID_NAC_ALLOCATION_PREFERENCE = "Contract or carrier missing for one of NAC allocation preferences";
    private static final String FAK_WITHOUT_CARRIER_MESSAGE = "Allocation preference FAK without carrier should be the last preference.";

    private MultiForecast multiForecast;

    @Before
    public void setUp() throws Exception {
        multiForecast = createValidMultiForecast();
    }

    @Test
    public void multiForecast_shouldBeValid() {
        // when
        final Set<ConstraintViolation<MultiForecast>> validationResults = validator.validate(multiForecast);

        // then
        assertThat(validationResults).isEmpty();
    }

    @Test
    public void multiForecast_shouldNotAllowEmptyTimetable() {
        //given
        multiForecast.setDetails(null);
        multiForecast.setForecasts(Collections.emptyList());

        //when
        final Set<ConstraintViolation<MultiForecast>> validationResults = validator.validate(multiForecast);

        //then
        assertThat(validationResults).isNotEmpty().hasSize(2);

        final List<ValidationError> validationErrors = convertToValidationErrors(validationResults);
        assertThat(validationErrors).contains(emptyError("forecasts"));
        assertThat(validationErrors).contains(nullError("details"));
    }

    @Test
    public void multiForecast_shouldNotAllowTimetableOfZeroQty() {
        //given
        multiForecast.setForecasts(Collections.singletonList(new WeeklyQuantity()));

        //when
        final Set<ConstraintViolation<MultiForecast>> validationResults = validator.validate(multiForecast);

        //then
        assertThat(validationResults).isNotEmpty().hasSize(2);

        final List<ValidationError> validationErrors = convertToValidationErrors(validationResults);
        assertThat(validationErrors).contains(new ValidationError(
                "forecasts[0].yearAndWeek",
                YEAR_AND_WEEK_IS_INVALID));
        assertThat(validationErrors).contains(new ValidationError("forecasts[0].quantity", ContainerQuantity.MESSAGE));
    }

    @Test
    public void multiForecast_shouldNotAllowMoreThan4DigitsTeuQuantity() {
        //given
        WeeklyQuantity quantity = new WeeklyQuantity(201701, 10000);
        multiForecast.setForecasts(Collections.singletonList(quantity));

        //when
        final Set<ConstraintViolation<MultiForecast>> validationResults = validator.validate(multiForecast);

        //then
        assertThat(validationResults).hasSize(1);

        final List<ValidationError> validationErrors = convertToValidationErrors(validationResults);
        assertThat(validationErrors)
                .contains(new ValidationError("forecasts[0].quantity", ContainerQuantity.MESSAGE));
    }

    @Test
    public void multiForecast_shouldNotAllowEmptyForecastDetails() {
        //given
        multiForecast.setDetails(new ForecastDetails());

        //when
        final Set<ConstraintViolation<MultiForecast>> validationResults = validator.validate(multiForecast);

        //then
        assertThat(validationResults).isNotEmpty().hasSize(5);

        final List<ValidationError> validationErrors = convertToValidationErrors(validationResults);
        assertThat(validationErrors).contains(emptyError("details.customerKey"));
        assertThat(validationErrors).contains(nullError("details.portOfLoad"));
        assertThat(validationErrors).contains(nullError("details.portOfDischarge"));
        assertThat(validationErrors).contains(emptyError("details.containerType"));
        assertThat(validationErrors).contains(emptyError("details.allocationPreferences"));
    }

    @Test
    public void multiForecast_shouldNotAllowSamePorts() {
        //given
        final ForecastDetails details = createValidForecastDetails();
        final Seaport seaport = Seaport.builder()
                .locationId(1)
                .unlocCode("AAA")
                .locationName("Shanghai")
                .countryName("China")
                .countryId(1)
                .continent("AS")
                .build();
        details.setPortOfLoad(seaport);
        details.setPortOfDischarge(seaport);
        multiForecast.setDetails(details);

        //when
        final Set<ConstraintViolation<MultiForecast>> validationResults = validator.validate(multiForecast);

        //then
        assertThat(validationResults).isNotEmpty().hasSize(1);
        final List<ValidationError> validationErrors = convertToValidationErrors(validationResults);
        assertThat(validationErrors).contains(new ValidationError(
                "details.portOfLoadAndPortOfDischargeDifferent",
                SAME_PORTS_ERROR));
    }

    @Test
    public void multiForecast_shouldNotAllowAllocationPreferenceWithNullRateType() {
        //given
        final ForecastDetails details = createValidForecastDetails();
        details.setAllocationPreferences(ImmutableList.of(new AllocationPreference(), new AllocationPreference()));
        multiForecast.setDetails(details);

        //when
        final Set<ConstraintViolation<MultiForecast>> validationResults = validator.validate(multiForecast);

        //then
        assertThat(validationResults).isNotEmpty();
        final List<ValidationError> validationErrors = convertToValidationErrors(validationResults);
        assertThat(validationErrors).contains(nullError("details.allocationPreferences[0].rateType"));
        assertThat(validationErrors).contains(nullError("details.allocationPreferences[1].rateType"));
    }

    @Test
    public void multiForecast_shouldNotAllowNACAllocationPreference_withNullContractOrInvalidCarrierId() {
        //given
        final ForecastDetails details = createValidForecastDetails();
        final AllocationPreference ap = AllocationPreference.builder().rateType(NAC).build();
        details.setAllocationPreferences(ImmutableList.of(ap));
        multiForecast.setDetails(details);

        //when
        final Set<ConstraintViolation<MultiForecast>> validationResults = validator.validate(multiForecast);

        //then
        assertThat(validationResults).isNotEmpty().hasSize(1);
        final List<ValidationError> validationErrors = convertToValidationErrors(validationResults);
        assertThat(validationErrors).contains(new ValidationError(
                "details.NACAllocationPreferenceValid",
                INVALID_NAC_ALLOCATION_PREFERENCE));
    }

    @Test
    public void multiForecast_shouldNotAllowAllocationPreferences_whereFAKTypeWithoutCarrierIsNotLastOne() {
        //given
        final ForecastDetails details = createValidForecastDetails();
        final AllocationPreference ap1 = AllocationPreference.builder().rateType(FAK).build();
        final AllocationPreference ap2 = AllocationPreference.builder()
                .rateType(NAC)
                .contractId("someId")
                .carrierParticipantId(2)
                .build();
        details.setAllocationPreferences(ImmutableList.of(ap1, ap2));
        multiForecast.setDetails(details);

        //when
        final Set<ConstraintViolation<MultiForecast>> validationResults = validator.validate(multiForecast);

        //then
        assertThat(validationResults).isNotEmpty().hasSize(1);
        final List<ValidationError> validationErrors = convertToValidationErrors(validationResults);
        assertThat(validationErrors).contains(new ValidationError(
                "details.FAKAllocationPreferenceWithoutCarrierLastOne",
                FAK_WITHOUT_CARRIER_MESSAGE));
    }

    private MultiForecast createValidMultiForecast() {
        final WeeklyQuantity weeklyQuantity = new WeeklyQuantity();
        weeklyQuantity.setQuantity(10);
        weeklyQuantity.setYearAndWeek(201710);

        MultiForecast multiForecast = new MultiForecast();
        multiForecast.setForecasts(ImmutableList.of(weeklyQuantity));
        multiForecast.setDetails(createValidForecastDetails());
        return multiForecast;
    }

    private ForecastDetails createValidForecastDetails() {
        final ForecastDetails details = new ForecastDetails();
        details.setCustomerKey("customerHashKey");
        details.setContainerType("42R1");
        details.setPortOfLoad(Seaport.builder()
                .locationId(1)
                .locationName("Shanghai")
                .countryName("China")
                .countryId(1)
                .continent("AS")
                .build());
        details.setPortOfDischarge(Seaport.builder()
                .locationId(2)
                .locationName("Shanghai")
                .countryName("China")
                .countryId(1)
                .continent("AS")
                .build());

        final AllocationPreference ap = AllocationPreference.builder().rateType(FAK).build();
        details.setAllocationPreferences(ImmutableList.of(ap));
        return details;
    }
}
