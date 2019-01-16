package com.inttra.mercury.cam.forecast.service.validator;

import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.cam.core.service.external.ConnectionType;
import com.inttra.mercury.cam.forecast.validator.PartnershipValidator;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static java.util.Collections.emptyMap;
import static java.util.Collections.singletonList;
import static java.util.Collections.singletonMap;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

@RunWith(MockitoJUnitRunner.class)
public class PartnershipValidatorTest {

    private static final int GLOBAL_PARTICIPANT_ID = 1;

    @Mock
    private NetworkParticipantServiceClient networkParticipantServiceClientMock;

    @InjectMocks
    private PartnershipValidator validator;

    @Test
    public void shouldReturnTrueIfPartnershipWithCarrierExists() {
        //given
        int carrierId = 5;
        given(networkParticipantServiceClientMock.verifyConnectionBetweenParticipants(GLOBAL_PARTICIPANT_ID, ConnectionType.CARRIER.getType(), singletonList(carrierId)))
                .willReturn(singletonMap(carrierId, true));

        //when
        boolean actual = validator.hasCarrierPartnership(GLOBAL_PARTICIPANT_ID, carrierId);

        //then
        assertThat(actual).isTrue();
    }

    @Test
    public void shouldReturnFalseIfPartnershipWithCarrierNotExists() {
        //given
        int carrierId = 5;
        given(networkParticipantServiceClientMock.verifyConnectionBetweenParticipants(GLOBAL_PARTICIPANT_ID, ConnectionType.CARRIER.getType(), singletonList(carrierId)))
                .willReturn(emptyMap());

        //when
        boolean actual = validator.hasCarrierPartnership(GLOBAL_PARTICIPANT_ID, carrierId);

        //then
        assertThat(actual).isFalse();
    }


}