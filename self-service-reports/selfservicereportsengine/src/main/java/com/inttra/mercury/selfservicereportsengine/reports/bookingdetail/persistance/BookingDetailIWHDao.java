package com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.persistance;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.inject.Inject;
import com.inttra.mercury.selfservicereportsengine.engine.model.LocationCode;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameters;
import com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.model.BookingConstants;
import com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.model.BookingDetail;
import com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.model.Location;
import com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.model.Package;
import com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.model.TransportLeg;
import com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.persistance.mapper.oracle.BookingDetailIWHMapper;
import com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.persistance.mapper.oracle.GeographyMapper;
import com.inttra.mercury.selfservicereportsengine.reports.common.model.TransactionParty;
import com.inttra.mercury.selfservicereportsengine.reports.common.model.TransactionReference;
import com.inttra.mercury.util.JsonSupport;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import static com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.model.BookingConstants.MAIN_CARRIAGE_STAGE;
import static com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.model.BookingConstants.OUTER_PACKAGE;
import static com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.model.BookingConstants.PIPE_SEPARATOR;

@Slf4j
public class BookingDetailIWHDao extends BookingDetailDao {

    private BookingDetailIWHMapper bookingDetailIWHMapper;
    private GeographyMapper geographyMapper;

    @Inject
    public BookingDetailIWHDao(BookingDetailIWHMapper bookingDetailIWHMapper, GeographyMapper geographyMapper) {
        this.bookingDetailIWHMapper = bookingDetailIWHMapper;
        this.geographyMapper = geographyMapper;
    }

    @Override
    public List<LocationCode> getLocationCode(List<String> geographyAreaCodeIdList) {
        return geographyMapper.getLocationCodes(geographyAreaCodeIdList);
    }

    @Override
    public List<BookingDetail> getBookingDetails(RequestParameters requestParameters, List<LocationCode> locationCodeList, int revisionBatchSize) {
        List<BookingDetail> resultBookingDetailList = new ArrayList<>();
        resultBookingDetailList.addAll(getLegacyBookingDetail(requestParameters, revisionBatchSize));
        resultBookingDetailList.addAll(getCloudBookingDetail_INTTRA(requestParameters, locationCodeList, revisionBatchSize));
        resultBookingDetailList.addAll(getCloudBookingDetail_NON_INTTRA(requestParameters, locationCodeList, revisionBatchSize));
        return resultBookingDetailList;
    }

    @Override
    protected List<TransactionReference> getTransactionReferences(BookingDetail bookingDetail) {
        JsonNode referenceNodeArr = getJsonNode(bookingDetail.getBk_references());
        List<TransactionReference> transactionReferenceList = new ArrayList<>();
        if(referenceNodeArr != null && referenceNodeArr.isArray()) {
            for (JsonNode referenceNode : referenceNodeArr) {
                transactionReferenceList.add(TransactionReference.builder(referenceNode).build());
            }
        }
        return transactionReferenceList;
    }



    private List<BookingDetail> getLegacyBookingDetail(RequestParameters requestParameters, int revisionBatchSize) {
        List<Long> filteredRevisionList = bookingDetailIWHMapper.getBK2LastRevisionIdList(requestParameters);
        filteredRevisionList = filteredRevisionList.stream().distinct().collect(Collectors.toList());

        List<BookingDetail> bookingDetailList = new ArrayList<>();
        for (List<Long> batchedFilterRevisionList : Lists.partition(filteredRevisionList, revisionBatchSize)) {
            bookingDetailList.addAll(bookingDetailIWHMapper.getBk2GetBookingDetails(batchedFilterRevisionList));
        }
        return bookingDetailList;
    }

    private List<BookingDetail> getCloudBookingDetail_INTTRA(RequestParameters requestParameters, List<LocationCode> locationCodeList, int revisionBatchSize) {
        List<Long> filteredRevisionList = bookingDetailIWHMapper.getBK3LastRevisionIdList_INTTRA(requestParameters, locationCodeList);
        filteredRevisionList = filteredRevisionList.stream().distinct().collect(Collectors.toList());
        List<BookingDetail> bookingDetailList = new ArrayList<>();
        for (List<Long> batchedFilterRevisionList : Lists.partition(filteredRevisionList, revisionBatchSize)) {
            List<BookingDetail> tempBookingDetails = bookingDetailIWHMapper.getBk3GetBookingDetails_INTTRA(batchedFilterRevisionList);
            prepBookingDetails(tempBookingDetails);
            bookingDetailList.addAll(tempBookingDetails);
        }
        return bookingDetailList;
    }

    private List<BookingDetail> getCloudBookingDetail_NON_INTTRA(RequestParameters requestParameters, List<LocationCode> locationCodeList, int revisionBatchSize) {
        List<Long> filteredRevisionList = bookingDetailIWHMapper.getBK3LastRevisionIdList_NON_INTTRA(requestParameters, locationCodeList);
        filteredRevisionList = filteredRevisionList.stream().distinct().collect(Collectors.toList());

        List<BookingDetail> bookingDetailList = new ArrayList<>();
        for (List<Long> batchedFilterRevisionList : Lists.partition(filteredRevisionList, revisionBatchSize)) {
            List<BookingDetail> tempBookingDetails = bookingDetailIWHMapper.getBk3GetBookingDetails_NON_INTTRA(batchedFilterRevisionList);
            prepBookingDetails(tempBookingDetails);
            bookingDetailList.addAll(tempBookingDetails);
        }
        return bookingDetailList;
    }

    @Override
    protected void prepAdditionalInfo(BookingDetail bookingDetail) {
        List<TransportLeg> transportLegs = JsonSupport.fromJsonArrayString(bookingDetail.getBk_transportlegs(), new TypeReference<List<TransportLeg>>() {});
        List<TransportLeg> mainCarriageTransportLegs = transportLegs.stream()
                .filter(leg ->  MAIN_CARRIAGE_STAGE.equalsIgnoreCase(leg.getStage()))
                .collect(Collectors.toList());

        if(mainCarriageTransportLegs != null && !mainCarriageTransportLegs.isEmpty()) {
            bookingDetail.setPolLocation(mainCarriageTransportLegs.stream().findFirst().map(leg -> getLocationValue(leg.getStartLocation())).orElse(null));
            bookingDetail.setPodLocation(Optional.of(mainCarriageTransportLegs.get(mainCarriageTransportLegs.size() -1)).map(leg -> getLocationValue(leg.getEndLocation()))
                    .orElse(null));
        }

        // Cargo Description
        List<Package> packages = JsonSupport.fromJsonArrayString(bookingDetail.getBk_packages(), new TypeReference<List<Package>>() {});
        if(packages != null && !packages.isEmpty()) {
            bookingDetail.setCargoDescription(packages.stream().filter(pkg -> OUTER_PACKAGE.equalsIgnoreCase(pkg.getPackageType()))
                                                .map(Package::getGoodsDescription).findFirst().orElse(null));
        }

        JsonNode commentsNode = getJsonNode(bookingDetail.getBk_comments());
        if(commentsNode != null && commentsNode.isArray() && commentsNode.size() > 0) {
            bookingDetail.setCarrierComments(commentsNode.get(0).asText());
        }
    }

    private String getLocationValue(Location location) {
        if(location != null && !Strings.isNullOrEmpty(location.getCity())) {
            return !Strings.isNullOrEmpty(location.getIdentifierValue()) ?
            String.format("%s (%s)", location.getCity(), location.getIdentifierValue()) : location.getCity();
        }
        return "";
    }

    private JsonNode getJsonNode(String jsonString) {
        try{
            return JsonSupport.fromJson(jsonString, JsonNode.class);
        }catch (Exception ex) {
            // do nothing
            return null;
        }
    }

    @Override
    public List<TransactionParty> getTransactionParties(BookingDetail bookingDetail) {
        String[] parties = bookingDetail.getBk_parties().split(PIPE_SEPARATOR);
        if(parties != null && parties.length > 0) {
            return Arrays.stream(parties)
                    .filter(partyStr -> !Strings.isNullOrEmpty(partyStr))
                    .map(partyStr -> TransactionParty.builder(partyStr).build())
                    .collect(Collectors.toList());

        }
        return Collections.emptyList();
    }

    public void prepBookingDetails(List<BookingDetail> bookingDetailList) {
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
