package com.inttra.mercury.cam.core.service;

import com.inttra.mercury.cam.core.InttraSecurityContext;
import com.inttra.mercury.cam.core.model.NetworkParticipant;
import com.inttra.mercury.cam.core.model.NetworkParticipantFunction;
import com.inttra.mercury.cam.core.service.external.CachingCompanyToParticipantResolver;
import com.inttra.mercury.cam.core.service.message.ErrorMessagesService;
import com.inttra.mercury.cam.customer.model.Customer;
import com.inttra.mercury.cam.excel.ExcelErrorMessages;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Collections;
import java.util.Optional;

import static com.inttra.mercury.cam.core.service.message.ErrorString.wrap;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

@RunWith(MockitoJUnitRunner.class)
public class ErrorMessageServiceTest {

    public static final int INTTRA_COMPANY_ID = 802299;
    public static final NetworkParticipant SHIPPER_PARTICIPANT = NetworkParticipant.builder()
            .id(199)
            .inttraCompanyId(INTTRA_COMPANY_ID)
            .networkFunction(Collections.singletonList(new NetworkParticipantFunction(NetworkParticipantFunction.SHIPPER)))
            .build();
    public static final NetworkParticipant DEFAULT_PARTICIPANT = NetworkParticipant.builder()
            .id(119)
            .inttraCompanyId(INTTRA_COMPANY_ID)
            .build();
    @Mock
    private InttraSecurityContext inttraSecurityContext;
    @Mock
    private CachingCompanyToParticipantResolver companyToParticipantResolver;
    @InjectMocks
    private ErrorMessagesService errorMessagesService;

    @Test
    public void shouldLoadPropertiesByDefault() {
        //given
        given(inttraSecurityContext.tryGetCompanyId()).willReturn(Optional.of(INTTRA_COMPANY_ID));
        given(companyToParticipantResolver.getNetworkParticipantByInttraCompanyId(INTTRA_COMPANY_ID))
                .willReturn(Optional.of(DEFAULT_PARTICIPANT));

        //when
        String error = errorMessagesService.formatError(wrap(ExcelErrorMessages.CUSTOMER_ALIAS_TOO_LONG, Customer.ALIAS_MAX));

        //then
        assertThat(error).isEqualTo("Customer Alias cannot exceed 35 characters.");
    }

    @Test
    public void shouldLoadPropertiesForShipper() {
        //given
        given(inttraSecurityContext.tryGetCompanyId()).willReturn(Optional.of(INTTRA_COMPANY_ID));
        given(companyToParticipantResolver.getNetworkParticipantByInttraCompanyId(INTTRA_COMPANY_ID))
                .willReturn(Optional.of(SHIPPER_PARTICIPANT));

        //when
        String error = errorMessagesService.formatError(wrap(ExcelErrorMessages.CUSTOMER_ALIAS_TOO_LONG, Customer.ALIAS_MAX));

        //then
        assertThat(error).isEqualTo("Shipper Alias cannot exceed 35 characters.");
    }

    @Test
    public void shouldUseKeyAsTextIfNotFound() {
        //given
        given(inttraSecurityContext.tryGetCompanyId()).willReturn(Optional.of(INTTRA_COMPANY_ID));
        given(companyToParticipantResolver.getNetworkParticipantByInttraCompanyId(INTTRA_COMPANY_ID))
                .willReturn(Optional.of(DEFAULT_PARTICIPANT));

        //when
        String error = errorMessagesService.formatError(wrap("No Such Message %d", 555));

        //then
        assertThat(error).isEqualTo("No Such Message 555");
    }
}
