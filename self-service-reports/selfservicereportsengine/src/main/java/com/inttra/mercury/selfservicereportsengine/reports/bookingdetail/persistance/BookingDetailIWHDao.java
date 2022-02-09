package com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.persistance;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.inject.Inject;
import com.inttra.mercury.selfservicereportsengine.engine.model.LocationCode;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameters;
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
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.model.BookingConstants.MAIN_CARRIAGE_STAGE;
import static com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.model.BookingConstants.OUTER_PACKAGE;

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
    protected List<TransactionParty> getTransactionParties(BookingDetail bookingDetail) {
        return super.getTransactionParties(bookingDetail);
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
}
