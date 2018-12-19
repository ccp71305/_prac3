package com.inttra.mercury.cam.supply.service;


import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.core.model.CarrierService;
import com.inttra.mercury.cam.core.model.CarrierServicePort;
import com.inttra.mercury.cam.core.model.NetworkParticipant;
import com.inttra.mercury.cam.core.model.RateType;
import com.inttra.mercury.cam.core.model.Seaport;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.cam.core.validation.ErrorMessages;
import com.inttra.mercury.cam.core.validation.ValidationException;
import com.inttra.mercury.cam.excel.ExcelErrorMessages;
import com.inttra.mercury.cam.forecast.validator.ContractValidator;
import com.inttra.mercury.cam.supply.model.MultiSupply;
import com.inttra.mercury.cam.supply.model.MultiSupplyExternalData;
import com.inttra.mercury.cam.supply.model.RatedWeeklyQuantity;
import com.inttra.mercury.cam.supply.model.SupplyBy;
import com.inttra.mercury.cam.supply.model.SupplyDetails;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;

@RunWith(MockitoJUnitRunner.class)
public class SupplyExternalDataValidatorTest {
    private static final LocalDateTime currentDateTime = LocalDateTime.of(2018, 2, 27, 12, 12);
    private static final LocalDate currentDate = currentDateTime.toLocalDate();

    @Mock
    private NetworkParticipantServiceClient networkParticipantServiceClient;

    private SupplyExternalDataValidator validator;
    private MultiSupply multiSupply;
    private MultiSupplyExternalData supplyExternalData;
    private final ContractValidator contractValidator = new ContractValidator(Clock.fixed(currentDateTime.toInstant(ZoneOffset.UTC), ZoneOffset.UTC));

    @Before
    public void setUp() {
        multiSupply = createValidMultiSupply();
        supplyExternalData = createValidExternalData();
        given(networkParticipantServiceClient
                .verifyConnectionBetweenParticipants(100,
                        SupplyExternalDataValidator.CONNECTION_TYPE_CARRIER,
                        Collections.singletonList(1)))
                .willReturn(ImmutableMap.of(1, true));
        validator = new SupplyExternalDataValidator(networkParticipantServiceClient, contractValidator);
    }

    @Test
    public void shouldValidateHappyData() throws ValidationException {
        // given valid supplies
        //when
        assertThatCode(() -> validator.validate(multiSupply, supplyExternalData))
                .doesNotThrowAnyException();
    }

    @Test
    public void shouldValidateMissingOrNullData() {
        //given
        MultiSupply multiSupply = new MultiSupply();
        multiSupply.setDetails(new SupplyDetails());
        multiSupply.setSupplies(Collections.emptyList());
        MultiSupplyExternalData data = new MultiSupplyExternalData();
        data.setSeaports(Collections.emptyList());

        //when/then
        assertThatThrownBy(() -> validator.validate(multiSupply, data))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining(SupplyExternalDataValidator.NO_CARRIER)
                .hasMessageContaining(SupplyExternalDataValidator.NO_CARRIER_SERVICE)
                .hasMessageContaining(ExcelErrorMessages.CONTRACT_NOT_FOUND);
    }

    @Test
    public void shouldValidateNoPortFound() {
        //given
        RatedWeeklyQuantity unknownPortSchedule = new RatedWeeklyQuantity();
        unknownPortSchedule.setPortLocationId(999);
        multiSupply.setSupplies(Collections.singletonList(unknownPortSchedule));

        //when/then
        assertThatThrownBy(() -> validator.validate(multiSupply, supplyExternalData))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining(String.format(SupplyExternalDataValidator.NO_PORT, 999));
    }

    @Test
    public void shouldValidateCarrierYouDoBusinessWith() {
        // given
        NetworkParticipant notConnectedCarrier = new NetworkParticipant();
        notConnectedCarrier.setId(999);
        supplyExternalData.setCarrier(notConnectedCarrier);

        //when/then
        assertThatThrownBy(() -> validator.validate(multiSupply, supplyExternalData))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining(SupplyExternalDataValidator.NOT_CONNECTED_CARRIER);
    }

    @Test
    public void shouldValidateContractBelongsToCarrier() {
        //given
        Contract anotherCarrierContract = new Contract();
        anotherCarrierContract.setCarrierParticipantId(999);
        supplyExternalData.setContract(anotherCarrierContract);

        //when/then
        assertThatThrownBy(() -> validator.validate(multiSupply, supplyExternalData))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining(SupplyExternalDataValidator.CONTRACT_NOT_FOR_CARRIER);
    }

    @Test
    public void shouldValidateContractHasExpired() {
        //given
        Contract contract = supplyExternalData.getContract();
        contract.setEffectiveFrom(currentDate.minus(2, ChronoUnit.YEARS));
        contract.setEffectiveUntil(currentDate.minus(1, ChronoUnit.YEARS));

        //when/then
        assertThat(contractValidator.isActive(contract)).isFalse();
        assertThatThrownBy(() -> validator.validate(multiSupply, supplyExternalData))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining(String.format(ErrorMessages.CONTRACT_EXPIRED, "Contract #1"));
    }

    @Test
    public void shouldValidateCarrierServiceBelongsToCarrier() {
        //when
        CarrierService serviceOfAnotherCarrier = new CarrierService();
        serviceOfAnotherCarrier.setCarrierParticipantId(999);
        CarrierServicePort port = new CarrierServicePort();
        port.setLocationId(777);
        serviceOfAnotherCarrier.setPorts(Collections.singletonList(port));
        supplyExternalData.setCarrierService(serviceOfAnotherCarrier);

        //when/then
        assertThatThrownBy(() -> validator.validate(multiSupply, supplyExternalData))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining(SupplyExternalDataValidator.CARRIER_SERVICE_NOT_OF_CARRIER);
    }

    @Test
    public void shouldValidatePortsBelongToService() {
        //when
        CarrierService carrierService = supplyExternalData.getCarrierService();
        CarrierServicePort carrierServicePort = new CarrierServicePort();
        carrierServicePort.setLocationId(777);
        carrierService.setPorts(Collections.singletonList(carrierServicePort));

        //when/then
        assertThatThrownBy(() -> validator.validate(multiSupply, supplyExternalData))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining(String.format(SupplyExternalDataValidator.PORT_NOT_OF_CARRIER_SERVICE, 100));
    }

    private MultiSupplyExternalData createValidExternalData() {
        MultiSupplyExternalData data = new MultiSupplyExternalData();
        NetworkParticipant carrier = new NetworkParticipant();
        carrier.setId(1);
        data.setCarrier(carrier);
        data.setGlobalParticipantId(100);
        Contract contract = new Contract();
        contract.setCarrierParticipantId(1);
        contract.setUniqueId("Contract #1");
        contract.setContractNumber("#1");
        data.setContract(contract);
        CarrierService carrierService = new CarrierService();
        carrierService.setCarrierParticipantId(1);
        carrierService.setId(10);
        CarrierServicePort carrierServicePort = new CarrierServicePort();
        carrierServicePort.setLocationId(100);
        carrierService.setPorts(ImmutableList.of(carrierServicePort));
        data.setCarrierService(carrierService);
        data.setSeaports(ImmutableList.of(
                Seaport.builder()
                        .locationId(100)
                        .unlocCode("NCCGF")
                        .locationName("Port #1")
                        .countryId(1)
                        .continent("AS")
                        .build()
        ));
        return data;
    }

    private MultiSupply createValidMultiSupply() {
        MultiSupply multiSupply = new MultiSupply();
        SupplyDetails details = new SupplyDetails();
        details.setCarrierParticipantId(1);
        details.setContractId("Contract #1");
        details.setSupplyBy(SupplyBy.PORT);
        details.setServiceId(10);
        details.setTradeLane("UE-NA");
        multiSupply.setDetails(details);

        RatedWeeklyQuantity scheduleFak = new RatedWeeklyQuantity();
        scheduleFak.setRateType(RateType.FAK);
        scheduleFak.setYearAndWeek(201712);
        scheduleFak.setTeuQuantity(7);
        scheduleFak.setPortLocationId(100);

        RatedWeeklyQuantity scheduleNac = new RatedWeeklyQuantity();
        scheduleNac.setRateType(RateType.NAC);
        scheduleNac.setTeuQuantity(3);
        scheduleNac.setYearAndWeek(201712);
        scheduleNac.setPortLocationId(100);

        multiSupply.setSupplies(ImmutableList.of(scheduleFak, scheduleNac));
        return multiSupply;
    }
}
