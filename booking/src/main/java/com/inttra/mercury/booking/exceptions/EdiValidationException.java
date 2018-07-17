package com.inttra.mercury.booking.exceptions;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Types.BookingRequestStateType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.booking.service.PartyLocator;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.apache.commons.lang3.StringUtils;

import javax.ws.rs.core.MultivaluedHashMap;
import java.io.IOException;
import java.util.Collections;
import java.util.Map;

@Data
@EqualsAndHashCode(callSuper = true)
public class EdiValidationException extends IllegalArgumentException {

    private static final String Annotations = "Annotations";
    private static final String RAC = "requestBooking";
    private static final String CPD = "confirmBooking";
    private static final String CODE = "code";
    private static final String VALUE = "value";
    private static final String INTTRA_ID = "1000";
    private static final String BOOKING_STATE = "bookingState";
    private static final String COMPANY_ID = "partyINTTRACompanyId";
    private static final String COMPANY_ALIAS = "partyAlias";

    private String annotations;
    private String contextCode;
    private PartyLocator partyLocator;

    private MultivaluedHashMap<String, String> errors;
    private Contract contract;
    private EnrichedAttributes enrichedAttributes;

    private ObjectMapper mapper;
    private Map<String, JsonNode> errorMap;

    public EdiValidationException(String annotations, String contextCode, PartyLocator partyLocator) throws IOException {
        this.annotations = annotations;
        this.contextCode = contextCode;
        this.partyLocator = partyLocator;

        mapper = new ObjectMapper();
        errorMap = mapper.readValue(this.annotations, new TypeReference<Map<String, JsonNode>>() {
        });

        parseErrors();
        parseContract();
        parseEnrichedAttributes();
    }

    private void parseErrors() {
        this.errors = new MultivaluedHashMap<>();
        if (errorMap.get(Annotations) != null && errorMap.get(Annotations).isArray()) {
            for (JsonNode node : errorMap.get(Annotations)
                    ) {
                this.errors.putSingle(node.get(CODE).asText(), node.get(VALUE).asText());
            }
        }
    }

    private void parseContract() {
        switch (contextCode) {
            case RAC:
                this.contract = buildRequestContact();
                break;
            case CPD:
                this.contract = buildConfirmContact();
                break;
        }
    }

    private void parseEnrichedAttributes() {
        this.enrichedAttributes = new EnrichedAttributes();
        TransactionParty party = this.partyLocator.resolveParty(buildTransactionParty(), INTTRA_ID);
        if (party == null || StringUtils.isBlank(party.getPartyId())) {
            throw new RuntimeException("No submitter found.");
        }
        enrichedAttributes.setTransactionPartyList(Collections.singletonList(party));
    }

    private TransactionParty buildTransactionParty() {
        String inttraCompanyId = this.errors.getFirst(COMPANY_ID);
        String partyAlias = this.errors.getFirst(COMPANY_ALIAS);

        if (StringUtils.isBlank(inttraCompanyId) && StringUtils.isBlank(partyAlias)) {
            throw new RuntimeException("No submitter found.");
        } else {
            return TransactionParty.builder()
                    .partyRole(this.contextCode.equals(CPD) ? PartyRole.Carrier.toString() : PartyRole.Booker.toString())
                    .partyINTTRACompanyId(inttraCompanyId)
                    .partyAlias(partyAlias)
                    .build();
        }
    }

    private ConfirmPendingMessage buildConfirmContact() {
        ConfirmPendingMessage contract = new ConfirmPendingMessage();
        contract.setParties(Collections.singletonList(buildTransactionParty()));
        contract.setBookingState(BookingState.valueOf(this.errors.getFirst(BOOKING_STATE)));

        return contract;
    }

    private BookingRequestContract buildRequestContact() {
        BookingRequestContract contract = new BookingRequestContract();
        contract.setParties(Collections.singletonList(buildTransactionParty()));
        contract.setBookingState(BookingRequestStateType.valueOf(this.errors.getFirst(BOOKING_STATE)));

        return contract;
    }
}

