package com.inttra.mercury.cam.excel.forecast.mapper;

import com.inttra.mercury.cam.core.model.NetworkParticipant;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.excel.Result;
import com.inttra.mercury.cam.forecast.validator.PartnershipValidator;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Optional;

import static com.inttra.mercury.cam.core.service.message.ErrorString.wrap;
import static com.inttra.mercury.cam.core.validation.ErrorMessages.CARRIER_SCAC_IS_INVALID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;

@RunWith(MockitoJUnitRunner.class)
public class CarrierMapperTest {

    private static final int COMPANY_ID = 1000;
    private static final int GLOBAL_PARTICIPANT_ID = 1;
    private static final int CARRIER_PARTICIPANT_ID = 42;
    private static final String SCAC_CODE = "MAEU";

    @Mock
    private NetworkParticipantServiceClient networkParticipantClientMock;
    @Mock
    private PartnershipValidator partnershipValidatorMock;
    @Mock
    private TenantContext userMock;

    @InjectMocks
    private CarrierMapper mapper;

    @Before
    public void setUp() {
        given(userMock.getCompanyId()).willReturn(COMPANY_ID);
        given(networkParticipantClientMock.getGlobalParticipantId(COMPANY_ID)).willReturn(GLOBAL_PARTICIPANT_ID);
        given(partnershipValidatorMock.hasCarrierPartnership(eq(GLOBAL_PARTICIPANT_ID), eq(CARRIER_PARTICIPANT_ID))).willReturn(true);

        NetworkParticipant networkParticipant = new NetworkParticipant();
        networkParticipant.setId(CARRIER_PARTICIPANT_ID);
        networkParticipant.setScacCode(SCAC_CODE);
        given(networkParticipantClientMock.findNetworkParticipantByScac(SCAC_CODE)).willReturn(Optional.of(networkParticipant));
    }

    @Test
    public void shouldReturnMappedCarrier() {
        //when
        Result<NetworkParticipant> actual = mapper.map("MAEU - Maersk Line", userMock);

        //then
        assertThat(actual.isPresent()).isTrue();
        assertThat(actual.get()).isNotNull();
    }

    @Test
    public void shouldReturnEmptyResultIfNoCarrierSpecified() {
        //when
        Result<NetworkParticipant> actual = mapper.map(null, userMock);

        //then
        assertThat(actual.isSuccess()).isTrue();
        assertThat(actual.isPresent()).isFalse();
    }

    @Test
    public void shouldReturnFailureOnInvalidCarrierString() {
        //when
        Result<NetworkParticipant> actual = mapper.map("MAEU !- Maersk Line", userMock);

        //then
        assertThat(actual.isFailure()).isTrue();
        assertThat(actual.getErrors()).containsExactly(wrap(CARRIER_SCAC_IS_INVALID, "MAEU !- Maersk Line"));
    }

    @Test
    public void shouldReturnFailureIfCarrierNotExists() {
        //given
        given(networkParticipantClientMock.findNetworkParticipantByScac("NOT_MAEU")).willReturn(Optional.empty());

        //when
        Result<NetworkParticipant> actual = mapper.map("NOT_MAEU - Maersk Line", userMock);

        //then
        assertThat(actual.isFailure()).isTrue();
        assertThat(actual.getErrors()).containsExactly(wrap(CARRIER_SCAC_IS_INVALID, "NOT_MAEU"));
    }

    @Test
    public void shouldReturnFailureIfCarrierIsNotRelatedToCurrentParticipant() {
        //given
        given(partnershipValidatorMock.hasCarrierPartnership(eq(GLOBAL_PARTICIPANT_ID), eq(CARRIER_PARTICIPANT_ID))).willReturn(false);

        //when
        Result<NetworkParticipant> actual = mapper.map("MAEU - Maersk Line", userMock);

        //then
        assertThat(actual.isFailure()).isTrue();
        assertThat(actual.getErrors()).containsExactly(wrap("C-FAST is not configured to use carrier '%s'.", "MAEU"));
    }

}