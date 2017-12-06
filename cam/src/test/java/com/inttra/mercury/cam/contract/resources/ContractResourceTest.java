package com.inttra.mercury.cam.contract.resources;

import com.google.common.collect.ImmutableList;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.contract.model.FetchType;
import com.inttra.mercury.cam.contract.service.ContractService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import javax.ws.rs.core.SecurityContext;
import java.security.Principal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class ContractResourceTest {

    private static Integer COMPANY_ID = 12345;
    
    @Mock
    private ContractService contractService;
    
    @InjectMocks
    private ContractResource resource;


    @Test
    public void shouldReturnAllContracts_forGivenUser() {
        // given
        final Contract contract = Contract.builder().contractNumber("aaa").build();
        final List<Contract> contracts = ImmutableList.of(contract);
        given(contractService.getAllContracts(any(), any())).willReturn(contracts);

        // when
        final List<Contract> all = resource.getAll(securityContext, Optional.of(FetchType.WithAssociationExistsEnrichment));

        // then
        verify(contractService).getAllContracts(eq(COMPANY_ID), eq(FetchType.WithAssociationExistsEnrichment));
        assertThat(all).isNotEmpty().isEqualTo(contracts);
    }

    //TODO: more tests
    
    private static final SecurityContext securityContext = new SecurityContext() {
        @Override
        public Principal getUserPrincipal() {
            return User.builder().companyId(COMPANY_ID).build();
        }

        @Override
        public boolean isUserInRole(String role) {
            return false;
        }

        @Override
        public boolean isSecure() {
            return false;
        }

        @Override
        public String getAuthenticationScheme() {
            return null;
        }
    };
}