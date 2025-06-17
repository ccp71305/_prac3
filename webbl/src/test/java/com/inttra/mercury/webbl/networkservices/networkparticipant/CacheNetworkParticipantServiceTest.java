package com.inttra.mercury.webbl.networkservices.networkparticipant;

import com.inttra.mercury.webbl.externalwrapper.exception.RecoverableException;
import com.inttra.mercury.webbl.model.NetworkParticipant;
import com.inttra.mercury.webbl.networkservices.NetworkServicesException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CacheNetworkParticipantServiceTest {

    private NetworkParticipantService networkParticipantService;
    private CacheNetworkParticipantService cacheService;

    @BeforeEach
    void setUp() {
        networkParticipantService = mock(NetworkParticipantService.class);
        cacheService = new CacheNetworkParticipantService(networkParticipantService);
    }

    @Test
    void getNetworkParticipantByCompanyId_returnsParticipant_whenPresent() {
        NetworkParticipant participant = mock(NetworkParticipant.class);
        when(networkParticipantService.getNetworkParticipantByCompanyId("COMP1"))
                .thenReturn(Optional.of(participant));

        Optional<NetworkParticipant> result = cacheService.getNetworkParticipantByCompanyId("COMP1");

        assertThat(result).isPresent().contains(participant);
        verify(networkParticipantService).getNetworkParticipantByCompanyId("COMP1");
    }

    @Test
    void getNetworkParticipantByCompanyId_returnsEmpty_whenNotPresent() {
        when(networkParticipantService.getNetworkParticipantByCompanyId("UNKNOWN"))
                .thenReturn(Optional.empty());

        Optional<NetworkParticipant> result = cacheService.getNetworkParticipantByCompanyId("UNKNOWN");

        assertThat(result).isEmpty();
        verify(networkParticipantService).getNetworkParticipantByCompanyId("UNKNOWN");
    }

    @Test
    void getNetworkParticipantByCompanyId_throwsRecoverableException_whenRecoverableExceptionOccurs() {
        when(networkParticipantService.getNetworkParticipantByCompanyId("RECOVER"))
                .thenThrow(new RecoverableException("recoverable", new Throwable()));

        assertThatThrownBy(() -> cacheService.getNetworkParticipantByCompanyId("RECOVER"))
                .isInstanceOf(RecoverableException.class)
                .hasMessageContaining("recoverable");
    }

    @Test
    void getNetworkParticipantByCompanyId_throwsNetworkServicesException_whenOtherExceptionOccurs() {
        when(networkParticipantService.getNetworkParticipantByCompanyId("FAIL"))
                .thenThrow(new RuntimeException("other"));

        assertThatThrownBy(() -> cacheService.getNetworkParticipantByCompanyId("FAIL"))
                .isInstanceOf(NetworkServicesException.class)
                .hasCauseInstanceOf(RuntimeException.class);
    }

    @Test
    void getNetworkParticipantBySCACCode_returnsParticipant_whenPresent() {
        NetworkParticipant participant = mock(NetworkParticipant.class);
        when(networkParticipantService.getNetworkParticipantBySCACCode("SCAC1"))
                .thenReturn(Optional.of(participant));

        Optional<NetworkParticipant> result = cacheService.getNetworkParticipantBySCACCode("SCAC1");

        assertThat(result).isPresent().contains(participant);
        verify(networkParticipantService).getNetworkParticipantBySCACCode("SCAC1");
    }

    @Test
    void getNetworkParticipantBySCACCode_returnsEmpty_whenNotPresent() {
        when(networkParticipantService.getNetworkParticipantBySCACCode("UNKNOWN"))
                .thenReturn(Optional.empty());

        Optional<NetworkParticipant> result = cacheService.getNetworkParticipantBySCACCode("UNKNOWN");

        assertThat(result).isEmpty();
        verify(networkParticipantService).getNetworkParticipantBySCACCode("UNKNOWN");
    }

    @Test
    void getNetworkParticipantBySCACCode_throwsRecoverableException_whenRecoverableExceptionOccurs() {
        when(networkParticipantService.getNetworkParticipantBySCACCode("RECOVER"))
                .thenThrow(new RecoverableException("recoverable", new Throwable()));

        assertThatThrownBy(() -> cacheService.getNetworkParticipantBySCACCode("RECOVER"))
                .isInstanceOf(RecoverableException.class)
                .hasMessageContaining("recoverable");
    }

    @Test
    void getNetworkParticipantBySCACCode_throwsNetworkServicesException_whenOtherExceptionOccurs() {
        when(networkParticipantService.getNetworkParticipantBySCACCode("FAIL"))
                .thenThrow(new RuntimeException("other"));

        assertThatThrownBy(() -> cacheService.getNetworkParticipantBySCACCode("FAIL"))
                .isInstanceOf(NetworkServicesException.class)
                .hasCauseInstanceOf(RuntimeException.class);
    }

    @Test
    void getNetworkParticipantByAlias_returnsParticipant_whenPresent() {
        NetworkParticipant participant = mock(NetworkParticipant.class);
        when(networkParticipantService.getNetworkParticipantByAlias(AliasCacheKey.builder().alias("ALIAS").ownerId("OWNER").build()))
                .thenReturn(Optional.of(participant));

        Optional<NetworkParticipant> result = cacheService.getNetworkParticipantByAlias(AliasCacheKey.builder().alias("ALIAS").ownerId("OWNER").build());

        assertThat(result).isPresent().contains(participant);
        verify(networkParticipantService).getNetworkParticipantByAlias(AliasCacheKey.builder().alias("ALIAS").ownerId("OWNER").build());
    }

    @Test
    void getNetworkParticipantByAlias_returnsEmpty_whenNotPresent() {
        when(networkParticipantService.getNetworkParticipantByAlias(AliasCacheKey.builder().alias("ALIAS").ownerId("OWNER").build()))
                .thenReturn(Optional.empty());

        Optional<NetworkParticipant> result = cacheService.getNetworkParticipantByAlias(AliasCacheKey.builder().alias("ALIAS").ownerId("OWNER").build());

        assertThat(result).isEmpty();
        verify(networkParticipantService).getNetworkParticipantByAlias(AliasCacheKey.builder().alias("ALIAS").ownerId("OWNER").build());
    }

    @Test
    void getNetworkParticipantByAlias_throwsRecoverableException_whenRecoverableExceptionOccurs() {
        when(networkParticipantService.getNetworkParticipantByAlias(AliasCacheKey.builder().alias("RECOVER").ownerId("OWNER").build()))
                .thenThrow(new RecoverableException("recoverable", new Throwable()));

        assertThatThrownBy(() -> cacheService.getNetworkParticipantByAlias(AliasCacheKey.builder().alias("RECOVER").ownerId("OWNER").build()))
                .isInstanceOf(RecoverableException.class)
                .hasMessageContaining("recoverable");
    }

    @Test
    void getNetworkParticipantByAlias_throwsNetworkServicesException_whenOtherExceptionOccurs() {
        when(networkParticipantService.getNetworkParticipantByAlias(AliasCacheKey.builder().alias("FAIL").ownerId("OWNER").build()))
                .thenThrow(new RuntimeException("other"));

        assertThatThrownBy(() -> cacheService.getNetworkParticipantByAlias(AliasCacheKey.builder().alias("FAIL").ownerId("OWNER").build()))
                .isInstanceOf(NetworkServicesException.class)
                .hasCauseInstanceOf(RuntimeException.class);
    }
}