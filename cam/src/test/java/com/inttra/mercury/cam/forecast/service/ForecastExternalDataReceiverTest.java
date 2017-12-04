package com.inttra.mercury.cam.forecast.service;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.contract.service.ContractService;
import com.inttra.mercury.cam.core.exceptions.NetworkParticipantNotFoundException;
import com.inttra.mercury.cam.core.model.Geography;
import com.inttra.mercury.cam.core.model.NetworkParticipant;
import com.inttra.mercury.cam.core.model.Seaport;
import com.inttra.mercury.cam.core.service.ContainerTypeService;
import com.inttra.mercury.cam.core.service.external.GeographyClient;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.cam.forecast.model.AllocationPreference;
import com.inttra.mercury.cam.forecast.model.ForecastDetails;
import com.inttra.mercury.cam.forecast.model.ForecastExternalData;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Optional;

import static com.inttra.mercury.cam.forecast.service.ForecastExternalDataReceiver.CONNECTION_CARRIER_TYPE;
import static com.inttra.mercury.cam.forecast.service.ForecastExternalDataReceiver.CONNECTION_CUSTOMER_TYPE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.only;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.verifyZeroInteractions;

@RunWith(MockitoJUnitRunner.class)
public class ForecastExternalDataReceiverTest {

    private static final int PORT_OF_LOAD_ID = 101;
    private static final int PORT_OF_DISCHARGE_ID = 102;
    private static final int CUSTOMER_PARTICIPANT_ID = 333;
    private static final int INTTRA_COMPANY_ID = 12;
    private static final String CONTRACT_ID = "contractId";
    private static final Integer CARRIER_ID = 201;

    @Mock
    private GeographyClient geographyClient;

    @Mock
    private NetworkParticipantServiceClient networkParticipantServiceClient;

    @Mock
    private ContractService contractService;

    @Mock
    private ContainerTypeService containerTypeService;

    @InjectMocks
    private ForecastExternalDataReceiver dataReceiver;

    private ForecastDetails forecastDetails;

    @Before
    public void setUp() throws Exception {
        final AllocationPreference ap = AllocationPreference.builder()
                .contractId(CONTRACT_ID)
                .carrierParticipantId(CARRIER_ID)
                .build();
        forecastDetails = ForecastDetails.builder()
                .portOfLoad(new Seaport(PORT_OF_LOAD_ID, "code", "port name", 1, "AS"))
                .portOfDischarge(new Seaport(PORT_OF_DISCHARGE_ID, "code", "port name", 1, "AS"))
                .customerParticipantId(CUSTOMER_PARTICIPANT_ID)
                .allocationPreferences(ImmutableList.of(ap))
                .build();
    }

    @Test
    public void getForecastExternalData_shouldThrowException_whenGlobalParentNotFound() throws Exception {
        // given
        given(networkParticipantServiceClient.getGlobalParticipantId(INTTRA_COMPANY_ID))
                .willThrow(NetworkParticipantNotFoundException.class);

        // when / then
        assertThatThrownBy(() -> dataReceiver.getForecastExternalData(forecastDetails, INTTRA_COMPANY_ID))
                .isExactlyInstanceOf(NetworkParticipantNotFoundException.class);
        verifyZeroInteractions(geographyClient);
        verifyZeroInteractions(contractService);
        verify(networkParticipantServiceClient, never()).getNetworkParticipantById(any());
        verify(networkParticipantServiceClient, never()).verifyConnectionBetweenParticipants(any(), any(), any());
    }

    @Test
    public void getForecastExternalData_shouldReturnProperExternalDataObject() throws Exception {
        // given
        final Integer globalParticipantId = 111;
        final NetworkParticipant customer = new NetworkParticipant(1, "name", 123, null, 12);
        final Geography polLocation = Geography.builder().locationId(PORT_OF_LOAD_ID).build();
        final Geography podLocation = Geography.builder().locationId(PORT_OF_DISCHARGE_ID).build();
        final Contract contract = Contract.builder().uniqueId(CONTRACT_ID).build();
        given(networkParticipantServiceClient.getGlobalParticipantId(INTTRA_COMPANY_ID))
                .willReturn(globalParticipantId);
        given(networkParticipantServiceClient.getNetworkParticipantById(any())).willReturn(Optional.of(customer));
        given(geographyClient.getGeographyById(eq(PORT_OF_LOAD_ID))).willReturn(Optional.of(polLocation));
        given(geographyClient.getGeographyById(eq(PORT_OF_DISCHARGE_ID))).willReturn(Optional.of(podLocation));
        given(contractService.getContractsByIds(any())).willReturn(ImmutableList.of(contract));
        given(networkParticipantServiceClient.verifyConnectionBetweenParticipants(
                any(),
                eq(CONNECTION_CUSTOMER_TYPE),
                any()))
                .willReturn(ImmutableMap.of(CUSTOMER_PARTICIPANT_ID, true));
        given(networkParticipantServiceClient.verifyConnectionBetweenParticipants(
                any(),
                eq(CONNECTION_CARRIER_TYPE),
                any()))
                .willReturn(ImmutableMap.of(CARRIER_ID, true));

        // when
        final ForecastExternalData result = dataReceiver.getForecastExternalData(forecastDetails, INTTRA_COMPANY_ID);

        // then
        assertThat(result.getGlobalParticipantId()).isEqualTo(globalParticipantId);
        assertThat(result.getCustomer()).isEqualTo(customer);
        assertThat(result.isCustomerValid()).isEqualTo(true);
        assertThat(result.getPortOfLoad()).isEqualTo(polLocation);
        assertThat(result.getPortOfDischarge()).isEqualTo(podLocation);
        assertThat(result.getContracts()).containsEntry(CONTRACT_ID, contract);
        assertThat(result.getCarriersValidity()).containsEntry(CARRIER_ID, true);

        verify(networkParticipantServiceClient).getGlobalParticipantId(eq(INTTRA_COMPANY_ID));
        verify(networkParticipantServiceClient).getNetworkParticipantById(CUSTOMER_PARTICIPANT_ID);
        verify(networkParticipantServiceClient).verifyConnectionBetweenParticipants(
                eq(globalParticipantId),
                eq(CONNECTION_CUSTOMER_TYPE),
                eq(ImmutableList.of(CUSTOMER_PARTICIPANT_ID)));
        verify(networkParticipantServiceClient).verifyConnectionBetweenParticipants(
                eq(globalParticipantId),
                eq(CONNECTION_CARRIER_TYPE),
                eq(ImmutableList.of(CARRIER_ID)));
        verify(geographyClient).getGeographyById(PORT_OF_LOAD_ID);
        verify(geographyClient).getGeographyById(PORT_OF_DISCHARGE_ID);
        verifyNoMoreInteractions(geographyClient);
        verify(contractService, only()).getContractsByIds(any());
    }
}