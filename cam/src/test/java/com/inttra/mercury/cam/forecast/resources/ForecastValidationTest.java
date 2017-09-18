package com.inttra.mercury.cam.forecast.resources;

import com.inttra.mercury.cam.core.ValidationTestBase;
import com.inttra.mercury.cam.forecast.model.ForecastDetails;
import com.inttra.mercury.cam.forecast.model.MultiForecast;
import com.inttra.mercury.cam.forecast.model.Seaport;
import com.inttra.mercury.cam.forecast.model.WeeklyQuantity;
import org.junit.Test;

import javax.validation.ConstraintViolation;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

public class ForecastValidationTest extends ValidationTestBase<MultiForecast> {
    public static final String YEAR_AND_WEEK_IS_INVALID = "yearAndWeek is invalid. Required format is YYYYWW, e.g. 201735";

    @Test
    public void shouldNotAllowEmptyTimetable() {
        //given
        MultiForecast multiForecast = new MultiForecast();

        //when
        Set<ConstraintViolation<MultiForecast>> validationResults = validator.validate(multiForecast);

        //then
        assertThat(validationResults).isNotEmpty().hasSize(2);

        final List<ValidationError> validationErrors = convertToValidationErrors(validationResults);
        assertThat(validationErrors).contains(emptyError("forecasts"));
        assertThat(validationErrors).contains(nullError("details"));
    }

    @Test
    public void shouldNotAllowTimetableOfZeroQty() {
        //given
        MultiForecast multiForecast = new MultiForecast();
        multiForecast.setForecasts(Collections.singletonList(new WeeklyQuantity()));

        //when
        Set<ConstraintViolation<MultiForecast>> validationResults = validator.validate(multiForecast);

        //then
        assertThat(validationResults).isNotEmpty().hasSize(3);

        final List<ValidationError> validationErrors = convertToValidationErrors(validationResults);
        assertThat(validationErrors).contains(new ValidationError("forecasts[0].yearAndWeekValid", YEAR_AND_WEEK_IS_INVALID));
        assertThat(validationErrors).contains(new ValidationError("forecasts[0].quantity", MIN_1_VIOLATION));
        assertThat(validationErrors).contains(nullError("details"));
    }

    @Test
    public void shouldNotAllowNoPortsOrContainerTypeOrCustomer() {
        //given
        MultiForecast multiForecast = new MultiForecast();
        WeeklyQuantity weeklyQuantity = new WeeklyQuantity();
        weeklyQuantity.setQuantity(10);
        weeklyQuantity.setYearAndWeek(201710);
        multiForecast.setForecasts(Collections.singletonList(weeklyQuantity));
        ForecastDetails details = new ForecastDetails();
        details.setContainerType("ABC");
        multiForecast.setDetails(details);

        //when
        Set<ConstraintViolation<MultiForecast>> validationResults = validator.validate(multiForecast);

        //then
        assertThat(validationResults).isNotEmpty().hasSize(4);

        final List<ValidationError> validationErrors = convertToValidationErrors(validationResults);
        assertThat(validationErrors).contains(new ValidationError("details.containerTypeValid", "Invalid container type"));
        assertThat(validationErrors).contains(new ValidationError("details.customerParticipantId", MIN_1_VIOLATION));
        assertThat(validationErrors).contains(nullError("details.portOfLoad"));
        assertThat(validationErrors).contains(nullError("details.porOfDischarge"));
    }

    @Test
    public void shouldNotAllowEmptyDetails() {
        //given
        MultiForecast multiForecast = new MultiForecast();
        WeeklyQuantity weeklyQuantity = new WeeklyQuantity();
        weeklyQuantity.setQuantity(10);
        weeklyQuantity.setYearAndWeek(201710);
        multiForecast.setForecasts(Collections.singletonList(weeklyQuantity));
        ForecastDetails details = new ForecastDetails();
        details.setCustomerParticipantId(100);
        details.setContainerType("42R1");
        details.setPortOfLoad(new Seaport(1, null));
        details.setPorOfDischarge(new Seaport(2, null));
        multiForecast.setDetails(details);

        //when
        Set<ConstraintViolation<MultiForecast>> validationResults = validator.validate(multiForecast);

        //then
        assertThat(validationResults).isEmpty();
    }
}
