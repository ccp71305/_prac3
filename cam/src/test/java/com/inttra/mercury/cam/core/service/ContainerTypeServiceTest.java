package com.inttra.mercury.cam.core.service;

import com.inttra.mercury.cam.core.model.ContainerType;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import org.junit.Test;

import java.util.Arrays;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

public class ContainerTypeServiceTest {
    private NetworkParticipantServiceClient participantServiceClient = mock(NetworkParticipantServiceClient.class);

    @Test
    public void shouldReturnContainerTypeByCode() {
        //given
        ContainerType containerType1 = new ContainerType();
        containerType1.setCode("ABC");
        ContainerType containerType2 = new ContainerType();
        containerType2.setCode("XYZ");
        given(participantServiceClient.getContainerTypes())
                .willReturn(Arrays.asList(containerType1, containerType2));

        //when
        ContainerTypeService containerTypeService = new ContainerTypeService(participantServiceClient);
        Optional<ContainerType> abcOptional = containerTypeService.getContainerType("ABC");

        //then
        verify(participantServiceClient).getContainerTypes();
        assertThat(abcOptional).isPresent();
        assertThat(abcOptional.get()).isSameAs(containerType1);
        assertThat(containerTypeService.getContainerType("UNKNOWN")).isNotPresent();
    }
}
