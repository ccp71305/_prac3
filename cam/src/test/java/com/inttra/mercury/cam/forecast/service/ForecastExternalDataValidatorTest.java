package com.inttra.mercury.cam.forecast.service;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.core.model.Location;
import com.inttra.mercury.cam.core.model.LocationFunction;
import com.inttra.mercury.cam.core.model.LocationIdentifier;
import com.inttra.mercury.cam.core.model.NetworkParticipant;
import com.inttra.mercury.cam.core.validation.ValidationException;
import com.inttra.mercury.cam.forecast.model.AllocationPreference;
import com.inttra.mercury.cam.forecast.model.ForecastDetails;
import com.inttra.mercury.cam.forecast.model.ForecastExternalData;
import org.assertj.core.api.Condition;
import org.junit.Before;
import org.junit.Test;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import static com.inttra.mercury.cam.forecast.service.ForecastExternalDataValidator.CONTRACT_NOT_ACTIVE;
import static com.inttra.mercury.cam.forecast.service.ForecastExternalDataValidator.CONTRACT_NOT_FOUND;
import static com.inttra.mercury.cam.forecast.service.ForecastExternalDataValidator.CUSTOMER_NOT_FOUND;
import static com.inttra.mercury.cam.forecast.service.ForecastExternalDataValidator.INVALID_CARRIER;
import static com.inttra.mercury.cam.forecast.service.ForecastExternalDataValidator.INVALID_CUSTOMER;
import static com.inttra.mercury.cam.forecast.service.ForecastExternalDataValidator.INVALID_POD;
import static com.inttra.mercury.cam.forecast.service.ForecastExternalDataValidator.INVALID_POL;
import static com.inttra.mercury.cam.forecast.service.ForecastExternalDataValidator.NOT_CARRIER_CONTRACT;
import static com.inttra.mercury.cam.forecast.service.ForecastExternalDataValidator.POD_IS_NOT_WATERPORT;
import static com.inttra.mercury.cam.forecast.service.ForecastExternalDataValidator.POL_IS_NOT_WATERPORT;
import static com.inttra.mercury.cam.forecast.service.ForecastExternalDataValidator.SEAPORT_CODE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class ForecastExternalDataValidatorTest {

    private ForecastExternalDataValidator validator;

    private ForecastDetails forecastDetails;

    private ForecastExternalData forecastExternalData;

    @Before
    public void setUp() throws Exception {
        validator = new ForecastExternalDataValidator();
        forecastDetails = ForecastDetails.builder()
                .allocationPreferences(Collections.emptyList())
                .build();
    }

    private ForecastExternalData createValidExternalData() {
        final LocationFunction lf = LocationFunction.builder()
                .functionCode(SEAPORT_CODE)
                .build();
        final Location port = Location.builder().functions(ImmutableList.of(lf)).build();
        return ForecastExternalData.builder()
                .customer(new NetworkParticipant())
                .isCustomerValid(true)
                .portOfLoad(port)
                .portOfDischarge(port)
                .build();
    }

    @Test
    public void validate_shouldReturnNoValidationErrors() throws Exception {
        // given
        forecastExternalData = createValidExternalData();

        // when / then
        assertThatCode(() -> validator.validate(forecastDetails, forecastExternalData))
                .doesNotThrowAnyException();
    }

    @Test
    public void validate_shouldValidateForecastCustomer() {
        // given
        forecastExternalData = ForecastExternalData.builder()
                .customer(null)
                .build();

        // when / then
        assertThatThrownBy(() -> validator.validate(forecastDetails, forecastExternalData))
                .isExactlyInstanceOf(ValidationException.class)
                .hasMessageContaining(CUSTOMER_NOT_FOUND);
    }

    @Test
    public void validate_shouldValidateWhetherForecastCustomerBelongsToMyCustomerList() {
        // given
        forecastExternalData = ForecastExternalData.builder()
                .customer(new NetworkParticipant())
                .isCustomerValid(false)
                .build();

        // when / then
        assertThatThrownBy(() -> validator.validate(forecastDetails, forecastExternalData))
                .isExactlyInstanceOf(ValidationException.class)
                .hasMessageContaining(INVALID_CUSTOMER);
    }

    @Test
    public void validate_shouldValidateWaterPorts_ifNull() {
        // given
        forecastExternalData = ForecastExternalData.builder()
                .customer(new NetworkParticipant())
                .portOfLoad(null)
                .portOfDischarge(null)
                .build();

        // when / then
        assertThatThrownBy(() -> validator.validate(forecastDetails, forecastExternalData))
                .isExactlyInstanceOf(ValidationException.class)
                .hasMessageContaining(INVALID_POL)
                .hasMessageContaining(INVALID_POD);
    }

    @Test
    public void validate_shouldValidateWaterPorts_ifNotWaterPort() {
        // given
        final List<LocationIdentifier> identifiers = ImmutableList.of(LocationIdentifier.builder()
                                                                              .type("aaa")
                                                                              .value("someValue")
                                                                              .build());
        forecastExternalData = ForecastExternalData.builder()
                .customer(new NetworkParticipant())
                .portOfLoad(new Location())
                .portOfDischarge(Location.builder().identifiers(identifiers).build())
                .build();

        // when / then
        assertThatThrownBy(() -> validator.validate(forecastDetails, forecastExternalData))
                .isExactlyInstanceOf(ValidationException.class)
                .hasMessageContaining(POL_IS_NOT_WATERPORT)
                .hasMessageContaining(POD_IS_NOT_WATERPORT);
    }

    @Test
    public void validate_shouldValidateAllocationPreferencesContracts_ifContractDoesNotExists() {
        // given
        final AllocationPreference preference = AllocationPreference.builder()
                .contractId("1|contractNumber|13|14")
                .carrierParticipantId(12)
                .build();
        forecastDetails.setAllocationPreferences(ImmutableList.of(preference));
        forecastExternalData = ForecastExternalData.builder()
                .contracts(Collections.emptyMap())
                .build();

        // when / then
        assertThatThrownBy(() -> validator.validate(forecastDetails, forecastExternalData))
                .isExactlyInstanceOf(ValidationException.class)
                .hasMessageContaining(String.format(CONTRACT_NOT_FOUND, preference.getContractId()));
    }

    @Test
    public void validate_shouldValidateAllocationPreferencesContracts_ifContractDoesNotBelongToProvidedCarrier() {
        // given
        final String contractId = "1|contractNumber|13|14";
        final int carrierParticipantId = 12;
        final AllocationPreference preference = AllocationPreference.builder()
                .contractId(contractId)
                .carrierParticipantId(carrierParticipantId)
                .build();
        forecastDetails.setAllocationPreferences(ImmutableList.of(preference));
        forecastExternalData = ForecastExternalData.builder()
                .contracts(ImmutableMap.of(contractId, Contract.builder().carrierParticipantId(13).build()))
                .build();

        // when / then
        assertThatThrownBy(() -> validator.validate(forecastDetails, forecastExternalData))
                .isExactlyInstanceOf(ValidationException.class)
                .hasMessageContaining(String.format(NOT_CARRIER_CONTRACT, contractId, carrierParticipantId));
    }

    @Test
    public void validate_shouldValidateAllocationPreferencesContracts_ifContractIsNotActive() {
        // given
        final String contractId = "1|contractNumber|13|14";
        final AllocationPreference preference = AllocationPreference.builder()
                .contractId(contractId)
                .build();
        forecastDetails.setAllocationPreferences(ImmutableList.of(preference));
        final Contract contract = Contract.builder()
                .effectiveFrom(LocalDate.MIN)
                .effectiveUntil(LocalDate.MIN)
                .build();
        forecastExternalData = ForecastExternalData.builder()
                .contracts(ImmutableMap.of(contractId, contract))
                .build();

        // when / then
        assertThatThrownBy(() -> validator.validate(forecastDetails, forecastExternalData))
                .isExactlyInstanceOf(ValidationException.class)
                .hasMessageContaining(String.format(CONTRACT_NOT_ACTIVE, contractId));
    }

    @Test
    public void validate_shouldValidateAllocationPreferencesCarriers() {
        // given
        final Integer carrierId = 101;
        final AllocationPreference preference = AllocationPreference.builder()
                .carrierParticipantId(carrierId)
                .build();
        forecastDetails.setAllocationPreferences(ImmutableList.of(preference));
        forecastExternalData = ForecastExternalData.builder()
                .carriersValidity(ImmutableMap.of(carrierId, false))
                .build();

        // when / then
        assertThatThrownBy(() -> validator.validate(forecastDetails, forecastExternalData))
                .isExactlyInstanceOf(ValidationException.class)
                .hasMessageContaining(String.format(INVALID_CARRIER, carrierId));
    }
}