package com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.persistance;

import com.google.common.base.Strings;
import com.inttra.mercury.selfservicereportsengine.engine.model.LocationCode;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameters;
import com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.model.BookingConstants;
import com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.model.BookingDetail;
import com.inttra.mercury.selfservicereportsengine.reports.common.model.TransactionParty;
import com.inttra.mercury.selfservicereportsengine.reports.common.model.TransactionReference;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import static com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.model.BookingConstants.PIPE_SEPARATOR;

public abstract class BookingDetailDao {

    public abstract List<LocationCode> getLocationCode(List<String> geographyAreaCodeIdList);

    public abstract List<BookingDetail> getBookingDetails(RequestParameters requestParameters, List<LocationCode> locationCodeList, int revisionBatchSize);

    protected List<TransactionParty> getTransactionParties(BookingDetail bookingDetail) {
        String[] parties = bookingDetail.getBk_parties().split(PIPE_SEPARATOR);
        if(parties != null && parties.length > 0) {
            return Arrays.stream(parties)
                    .filter(partyStr -> !Strings.isNullOrEmpty(partyStr))
                    .map(partyStr -> TransactionParty.builder(partyStr).build())
                    .collect(Collectors.toList());

        }
        return Collections.emptyList();
    }

    protected abstract List<TransactionReference> getTransactionReferences(BookingDetail bookingDetail);

    protected abstract void prepAdditionalInfo(BookingDetail bookingDetail);

    protected void prepBookingDetails(List<BookingDetail> bookingDetailList) {
        if(bookingDetailList != null && !bookingDetailList.isEmpty()) {
            for (BookingDetail bookingDetail : bookingDetailList) {

                setInTransitValue(bookingDetail);

                // Set PartyFields
                setPartyFields(bookingDetail, getTransactionParties(bookingDetail));

                // Set Booking references
                setReferenceFields(bookingDetail, getTransactionReferences(bookingDetail));

                prepAdditionalInfo(bookingDetail);
            }
        }
    }

    protected void setInTransitValue(BookingDetail bookingDetail) {
        bookingDetail.setInTransit(!Strings.isNullOrEmpty(bookingDetail.getLastReportedEvent()) ? "YES" : "NO");
    }

    private void setPartyFields(BookingDetail bookingDetail, List<TransactionParty> transactionPartyList) {
        if(transactionPartyList != null && !transactionPartyList.isEmpty() && bookingDetail != null) {
            TransactionParty party;

            // Set Booker
            party = getPartyByType(BookingConstants.BK_PARTY_BOOKER, transactionPartyList);
            bookingDetail.setBookerName(party.getName());
            bookingDetail.setBookerCompanyId(party.getCompanyId());

            // Set Shipper
            party = getPartyByType(BookingConstants.BK_PARTY_SHIPPER, transactionPartyList);
            bookingDetail.setShipperName(party.getName());
            bookingDetail.setShipperCompanyId(party.getCompanyId());

            //Set Consignee
            party = getPartyByType(BookingConstants.BK_PARTY_CONSIGNEE, transactionPartyList);
            bookingDetail.setConsigneeName(party.getName());
            bookingDetail.setConsigneeCompanyId(party.getCompanyId());

            //Set Contract Party
            party = getPartyByType(BookingConstants.BK_PARTY_CONTRACT_PARTY, transactionPartyList);
            bookingDetail.setContractPartyName(party.getName());
            bookingDetail.setContractPartyCompanyId(party.getCompanyId());


            //Set Main Notify Party
            party = getPartyByType(BookingConstants.BK_PARTY_MAIN_NOTIFY_PARTY, transactionPartyList);
            bookingDetail.setMainNotifyPartyName(party.getName());
            bookingDetail.setMainNotifyPartyCompanyId(party.getCompanyId());

            //Set Notify Party 2
            party = getPartyByType(BookingConstants.BK_PARTY_NOTIFY_PARTY_2, transactionPartyList);
            bookingDetail.setAdditionalNotifyParty1Name(party.getName());
            bookingDetail.setAdditionalNotifyParty1CompanyId(party.getCompanyId());

            //Set Notify Party 3
            party = getPartyByType(BookingConstants.BK_PARTY_NOTIFY_PARTY_3, transactionPartyList);
            bookingDetail.setAdditionalNotifyParty2Name(party.getName());
            bookingDetail.setAdditionalNotifyParty2CompanyId(party.getCompanyId());

            //Set Forwarder
            party = getPartyByType(BookingConstants.BK_PARTY_EXPORT_FORWARDER, transactionPartyList);
            bookingDetail.setForwarderName(party.getName());
            bookingDetail.setForwarderCompanyId(party.getCompanyId());
        }
    }

    private TransactionParty getPartyByType(String partyType, List<TransactionParty> transactionPartyList) {
        TransactionParty tParty = TransactionParty.builder().build(); // Default Empty Party. Do not return NULL (Avoid null pointer exception)
        if(transactionPartyList != null && !transactionPartyList.isEmpty() && !Strings.isNullOrEmpty(partyType)) {
            String[] partyTypeArr = partyType.split(PIPE_SEPARATOR);
            if(partyTypeArr != null && partyTypeArr.length > 0) {
                for (String pType : partyTypeArr) {
                    tParty = transactionPartyList.stream().filter(party -> pType.equalsIgnoreCase(party.getType()))
                            .findFirst().orElse(TransactionParty.builder().build());
                    if(!tParty.isUndefined()) {
                        break;
                    }
                }
            }
        }
        return tParty;
    }

    private void setReferenceFields(BookingDetail bookingDetail, List<TransactionReference> transactionReferenceList) {
        if(transactionReferenceList != null && !transactionReferenceList.isEmpty() && bookingDetail != null) {

            // Bill of Lading
            bookingDetail.setBlReferences(formattedReferencesByType(BookingConstants.BK_REFERENCES_BL_REFERENCE, transactionReferenceList));

            // Forwarders Reference
            bookingDetail.setForwarderReferences(formattedReferencesByType(BookingConstants.BK_REFERENCES_FORWARDERS_REFERENCE, transactionReferenceList));

            // Purchase Order Reference
            bookingDetail.setPurchaseOrderReferences(formattedReferencesByType(BookingConstants.BK_REFERENCES_PURCHASE_ORDER_REFERENCE, transactionReferenceList));

            // Contract Number
            bookingDetail.setContractNumbers(formattedReferencesByType(BookingConstants.BK_REFERENCES_CONTRACT_NUMBER, transactionReferenceList));

            // Tariff Number
            bookingDetail.setTariffNumbers(formattedReferencesByType(BookingConstants.BK_REFERENCES_TARIFF_NUMBER, transactionReferenceList));

            // Contract Party Reference
            bookingDetail.setContractPartyReferences(formattedReferencesByType(BookingConstants.BK_REFERENCES_CONTRACT_PARTY_REFERENCE, transactionReferenceList));

            // Consignee References
            bookingDetail.setConsigneeReferences(formattedReferencesByType(BookingConstants.BK_REFERENCES_CONSIGNEE_REFERENCE, transactionReferenceList));
        }
    }

    private String formattedReferencesByType(String referenceType, List<TransactionReference> transactionReferenceList) {
        String[] referenceArr = referenceType.split(PIPE_SEPARATOR);
        List<TransactionReference> references =  new ArrayList<>();
        if(referenceArr != null && referenceArr.length > 0) {
            for (String ref : referenceArr) {
                references = getReferencesByType(ref, transactionReferenceList);
                if (!references.isEmpty()) {
                    break;
                }
            }
        }
        return String.join(", ",references.stream().filter(Objects::nonNull).map(TransactionReference::getValue).collect(Collectors.toList()));
    }

    private List<TransactionReference> getReferencesByType(String referenceType, List<TransactionReference> transactionReferenceList) {
        if(transactionReferenceList != null && !transactionReferenceList.isEmpty() && !Strings.isNullOrEmpty(referenceType)) {
            return transactionReferenceList.stream().filter(reference -> referenceType.equalsIgnoreCase(reference.getType()))
                    .collect(Collectors.toList());
        }
        return Collections.emptyList(); // Empty Reference.
    }

}
