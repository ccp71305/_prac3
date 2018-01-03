package com.inttra.mercury.cam.forecast.service.validator;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.contract.service.ContractService;
import com.inttra.mercury.cam.forecast.validator.ContractValidator;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

@RunWith(MockitoJUnitRunner.class)
public class ContractValidatorTest {
    private static final int COMPANY_ID = 1000;

    @Mock
    private ContractService contractServiceMock;
    @Mock
    private User userMock;
    @Mock
    private Contract contractMock;

    @InjectMocks
    private ContractValidator validator;


    @Before
    public void setUp() {
        given(userMock.getCompanyId()).willReturn(COMPANY_ID);
    }

    @Test
    public void shouldReturnTrueIfContractExists() {
        //given
        String contractNumber = "1584657";
        LocalDate validFrom = LocalDate.of(2017, 12, 30);
        LocalDate validUntil = LocalDate.of(2017, 12, 31);

        given(contractServiceMock.getContractById(contractNumber, validFrom, validUntil, COMPANY_ID))
                .willReturn(Optional.of(new Contract()));

        //when
        boolean actual = validator.exists(contractNumber, validFrom, validUntil, userMock);

        //then
        assertThat(actual).isTrue();
    }

    @Test
    public void shouldReturnFalseIfNoContractFound() {
        //given
        String contractNumber = "1584657";
        LocalDate validFrom = LocalDate.of(2017, 12, 30);
        LocalDate validUntil = LocalDate.of(2017, 12, 31);

        given(contractServiceMock.getContractById(contractNumber, validFrom, validUntil, COMPANY_ID))
                .willReturn(Optional.empty());

        //when
        boolean actual = validator.exists(contractNumber, validFrom, validUntil, userMock);

        //then
        assertThat(actual).isFalse();
    }

    @Test
    public void shouldReturnTrueIfContractIsActive() {
        //given
        given(contractMock.isActive()).willReturn(true);

        String contractNumber = "1584657";
        LocalDate validFrom = LocalDate.of(2017, 12, 30);
        LocalDate validUntil = LocalDate.of(2017, 12, 31);

        given(contractServiceMock.getContractById(contractNumber, validFrom, validUntil, COMPANY_ID))
                .willReturn(Optional.of(contractMock));

        //when
        boolean actual = validator.isActive(contractNumber, validFrom, validUntil, userMock);

        //then
        assertThat(actual).isTrue();
    }

    @Test
    public void shouldReturnFalseIfContractIsInactive() {
        //given
        given(contractMock.isActive()).willReturn(false);

        String contractNumber = "1584657";
        LocalDate validFrom = LocalDate.of(2017, 12, 30);
        LocalDate validUntil = LocalDate.of(2017, 12, 31);

        given(contractServiceMock.getContractById(contractNumber, validFrom, validUntil, COMPANY_ID))
                .willReturn(Optional.of(contractMock));

        //when
        boolean actual = validator.isActive(contractNumber, validFrom, validUntil, userMock);

        //then
        assertThat(actual).isFalse();
    }

}