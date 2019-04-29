package com.inttra.mercury.bkfeed.transform;

import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrPartiesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrPartyType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrReferenceType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrReferenceTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrReferencesType;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class ExportBRHelper {

    public static String getNamedReferenceValue(PIBRHdrReferencesType references, PIBRHdrReferenceTypeValues referenceType) {
        if(references != null && references.getReference() != null) {
            return references.getReference().stream().filter(Objects::nonNull).filter(piReference -> referenceType.equals(piReference.getType()))
                    .map(PIBRHdrReferenceType::getValue).findFirst().orElse(null);
        }
        return null;
    }

    public static List<TransactionParty> getHeaderParties(PIBRHdrPartiesType parties) {
        if(parties != null && parties.getParty() != null) {
            return parties.getParty().stream().filter(Objects::nonNull).map(piParty -> getHeaderParty(piParty))
                    .filter(Objects::nonNull).collect(Collectors.toList());

        }
        return Collections.emptyList();
    }

    private static TransactionParty getHeaderParty(PIBRHdrPartyType pibrHdrParty) {
        if(pibrHdrParty != null && pibrHdrParty.getRole() != null) {
            return Utils.getTransactionParty(
                    pibrHdrParty.getRole().value()
                    ,pibrHdrParty.getPartyIdentifier()
                    ,pibrHdrParty.getPartyName()
                    ,pibrHdrParty.getDUNSNumber()
                    ,pibrHdrParty.getPassThroughCode()
                    ,pibrHdrParty.getAddress()
                    ,pibrHdrParty.getContacts()
                    ,pibrHdrParty.getRequestedDocuments());
        }

        return null;
    }
}
