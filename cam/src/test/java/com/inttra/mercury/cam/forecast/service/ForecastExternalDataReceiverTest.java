package com.inttra.mercury.cam.forecast.service;

import com.google.common.collect.ImmutableList;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.contract.service.ContractService;
import com.inttra.mercury.cam.core.exceptions.NetworkParticipantNotFoundException;
import com.inttra.mercury.cam.core.model.Location;
import com.inttra.mercury.cam.core.model.NetworkParticipant;
import com.inttra.mercury.cam.core.service.external.GeographyClient;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.cam.forecast.model.AllocationPreference;
import com.inttra.mercury.cam.forecast.model.ForecastDetails;
import com.inttra.mercury.cam.forecast.model.ForecastExternalData;
import com.inttra.mercury.cam.forecast.model.Seaport;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Optional;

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

    @Mock
    private GeographyClient geographyClient;

    @Mock
    private NetworkParticipantServiceClient networkParticipantServiceClient;

    @Mock
    private ContractService contractService;

    @InjectMocks
    private ForecastExternalDataReceiver dataReceiver;

    private ForecastDetails forecastDetails;

    @Before
    public void setUp() throws Exception {
        final AllocationPreference ap = AllocationPreference.builder()
                .contractId(CONTRACT_ID)
                .build();
        forecastDetails = ForecastDetails.builder()
                .portOfLoad(new Seaport(PORT_OF_LOAD_ID, "code"))
                .portOfDischarge(new Seaport(PORT_OF_DISCHARGE_ID, "code"))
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
        verify(networkParticipantServiceClient, never()).getNetworkParticipantById(any());
    }

    @Test
    public void getForecastExternalData_shouldReturnProperExternalDataObject() throws Exception {
        // given
        final Integer globalParticipantId = 111;
        final NetworkParticipant customer = new NetworkParticipant(1, "name", "companyId", 12);
        final Location polLocation = Location.builder().id(PORT_OF_LOAD_ID).build();
        final Location podLocation = Location.builder().id(PORT_OF_DISCHARGE_ID).build();
        final Contract contract = Contract.builder().uniqueId(CONTRACT_ID).build();
        given(networkParticipantServiceClient.getGlobalParticipantId(INTTRA_COMPANY_ID))
                .willReturn(globalParticipantId);
        given(networkParticipantServiceClient.getNetworkParticipantById(any())).willReturn(Optional.of(customer));
        given(geographyClient.getLocationById(eq(PORT_OF_LOAD_ID))).willReturn(Optional.of(polLocation));
        given(geographyClient.getLocationById(eq(PORT_OF_DISCHARGE_ID))).willReturn(Optional.of(podLocation));
        given(contractService.getContractsByIds(any())).willReturn(ImmutableList.of(contract));

        // when
        final ForecastExternalData result = dataReceiver.getForecastExternalData(forecastDetails, INTTRA_COMPANY_ID);

        // then
        assertThat(result.getGlobalParticipantId()).isEqualTo(globalParticipantId);
        assertThat(result.getCustomer()).isEqualTo(customer);
        assertThat(result.getPortOfLoad()).isEqualTo(polLocation);
        assertThat(result.getPortOfDischarge()).isEqualTo(podLocation);
        assertThat(result.getContracts()).containsEntry(CONTRACT_ID, contract);

        verify(networkParticipantServiceClient).getGlobalParticipantId(eq(INTTRA_COMPANY_ID));
        verify(networkParticipantServiceClient).getNetworkParticipantById(CUSTOMER_PARTICIPANT_ID);
        verify(geographyClient).getLocationById(PORT_OF_LOAD_ID);
        verify(geographyClient).getLocationById(PORT_OF_DISCHARGE_ID);
        verifyNoMoreInteractions(geographyClient);
        verify(contractService, only()).getContractsByIds(any());
    }
}