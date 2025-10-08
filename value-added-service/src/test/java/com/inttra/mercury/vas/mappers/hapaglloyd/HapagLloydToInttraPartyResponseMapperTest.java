package com.inttra.mercury.vas.mappers.hapaglloyd;

import com.inttra.mercury.vas.model.hapaglloyd.contractparty.HapagLloydContractPartyIdentificator;
import com.inttra.mercury.vas.model.hapaglloyd.contractparty.HapagLlyodContractPartyResponse;
import com.inttra.mercury.vas.model.inttra.PartyIdentificator;
import com.inttra.mercury.vas.model.inttra.response.PartyResponse;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mockito;

import jakarta.ws.rs.core.MultivaluedHashMap;
import jakarta.ws.rs.core.MultivaluedMap;
import jakarta.ws.rs.core.Response;
import java.util.Collections;

public class HapagLloydToInttraPartyResponseMapperTest {

    @Test
    public void testMapper() {
        HapagLloydToInttraPartyResponseMapper mapper = new HapagLloydToInttraPartyResponseMapper();
        HapagLloydContractPartyIdentificator identificator = HapagLloydContractPartyIdentificator.builder().name("ABCDEF").supplement(
                "123").build();
        HapagLlyodContractPartyResponse hapagLlyodContractPartyResponse =
                HapagLlyodContractPartyResponse.builder().
                        contractPartyIdentifier(identificator).
                        contractPartyShortName("HAPAG123").
                        validityOfContract("2021-12-17")
                        .build();

        Response response = Mockito.mock(Response.class);
        MultivaluedMap<String, Object> responseHeaders = new MultivaluedHashMap<>();
        responseHeaders.put("X-Global-Transaction-ID", Collections.singletonList("88888"));
        Mockito.when(response.getHeaders()).thenReturn(responseHeaders);

        PartyResponse partyResponse = mapper.mapResponse(hapagLlyodContractPartyResponse, response, "123");
        assertEquals(PartyIdentificator.builder().name("ABCDEF").supplement("123").build(),
                partyResponse.getContractPartyIdentificator());
        assertEquals(hapagLlyodContractPartyResponse.getContractPartyShortName(), partyResponse.getContractPartyShortName());
        assertEquals(hapagLlyodContractPartyResponse.getValidityOfContract(), partyResponse.getValidityOfContract());
        assertEquals("88888", partyResponse.getCarrierUniqueResponseId());
        assertNotNull(partyResponse.getId());

    }

}