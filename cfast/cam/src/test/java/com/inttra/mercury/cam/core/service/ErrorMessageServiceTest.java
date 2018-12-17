package com.inttra.mercury.cam.core.service;

import com.inttra.mercury.cam.core.service.message.ErrorMessagesService;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.customer.model.Customer;
import com.inttra.mercury.cam.excel.ExcelErrorMessages;
import org.junit.Test;

import java.util.Optional;

import static com.inttra.mercury.cam.core.service.message.ErrorString.wrap;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

public class ErrorMessageServiceTest {
    private TenantContext defaultTenantContext = TenantContext.builder()
            .globalParticipantId(119)
            .companyId(802299)
            .shipper(false)
            .build();

    private TenantContext shipperTenantContext = TenantContext.builder()
            .globalParticipantId(119)
            .companyId(802299)
            .shipper(true)
            .build();

    private ErrorMessagesService errorMessagesService = new ErrorMessagesService();

    @Test
    public void shouldLoadPropertiesByDefault() {
        //when
        String error = errorMessagesService.formatError(defaultTenantContext,
                wrap(ExcelErrorMessages.CUSTOMER_ALIAS_TOO_LONG, Customer.ALIAS_MAX));

        //then
        assertThat(error).isEqualTo("Customer Alias cannot exceed 35 characters.");
    }

    @Test
    public void shouldLoadPropertiesForShipper() {
        //when
        String error = errorMessagesService.formatError(shipperTenantContext,
                wrap(ExcelErrorMessages.CUSTOMER_ALIAS_TOO_LONG, Customer.ALIAS_MAX));

        //then
        assertThat(error).isEqualTo("Shipper Alias cannot exceed 35 characters.");
    }

    @Test
    public void shouldUseKeyAsTextIfNotFound() {
        //when
        String error = errorMessagesService.formatError(defaultTenantContext, wrap("No Such Message %d", 555));

        //then
        assertThat(error).isEqualTo("No Such Message 555");
    }
}
