package com.inttra.mercury.webbl.networkservices.integrationprofileformat;

import com.inttra.mercury.webbl.externalwrapper.exception.RecoverableException;
import com.inttra.mercury.webbl.model.integrationprofileformat.IntegrationProfileFormat;
import com.inttra.mercury.webbl.networkservices.NetworkServicesException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CacheIntegrationProfileFormatServiceTest {

    private IntegrationProfileFormatService ipfService;
    private CacheIntegrationProfileFormatService cacheService;

    @BeforeEach
    void setUp() {
        ipfService = mock(IntegrationProfileFormatService.class);
        cacheService = new CacheIntegrationProfileFormatService(ipfService);
    }

    @Test
    void getIntegrationProfileFormat_returnsFormat_whenPresent() {
        IntegrationProfileFormat ipf = mock(IntegrationProfileFormat.class);
        when(ipfService.getIntegrationProfileFormat("COMP1")).thenReturn(ipf);

        IntegrationProfileFormat result = cacheService.getIntegrationProfileFormat("COMP1");

        assertThat(result).isSameAs(ipf);
        verify(ipfService).getIntegrationProfileFormat("COMP1");
    }

    @Test
    void getIntegrationProfileFormat_throwsRecoverableException_whenRecoverableExceptionOccurs() {
        when(ipfService.getIntegrationProfileFormat("RECOVER"))
                .thenThrow(new RecoverableException("recoverable", new Throwable("recoverable")));

        assertThatThrownBy(() -> cacheService.getIntegrationProfileFormat("RECOVER"))
                .isInstanceOf(RecoverableException.class)
                .hasMessageContaining("recoverable");
    }

    @Test
    void getIntegrationProfileFormat_throwsNetworkServicesException_whenOtherExceptionOccurs() {
        when(ipfService.getIntegrationProfileFormat("FAIL"))
                .thenThrow(new RuntimeException("other"));

        assertThatThrownBy(() -> cacheService.getIntegrationProfileFormat("FAIL"))
                .isInstanceOf(NetworkServicesException.class)
                .hasCauseInstanceOf(RuntimeException.class);
    }
}