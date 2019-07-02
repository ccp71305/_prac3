package com.inttra.mercury.sefeed.service;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.common.exception.EPersistence;
import com.inttra.mercury.common.vo.ContainerEvent;
import com.inttra.mercury.sefeed.dao.BookingDao;
import com.inttra.mercury.sefeed.dao.ContainerEventDao;
import com.inttra.mercury.sefeed.dao.EquipmentDetails;
import com.inttra.mercury.sefeed.dao.EventCode;
import com.inttra.mercury.sefeed.dao.EventLocationDetails;
import com.inttra.mercury.sefeed.dao.ReportingEntity;
import com.inttra.mercury.sefeed.dao.SERepository;
import com.inttra.mercury.sefeed.dao.StatusEventHeaderInfo;
import com.inttra.mercury.sefeed.util.CCarriageVO;
import com.inttra.mercury.sefeed.util.CContentVO;
import com.inttra.mercury.sefeed.util.CDetailsVO;
import com.inttra.mercury.sefeed.util.CEventDateVO;
import com.inttra.mercury.sefeed.util.CEventDetailsVO;
import com.inttra.mercury.sefeed.util.CEventReferenceVO;
import com.inttra.mercury.sefeed.util.CLocationDateVO;
import com.inttra.mercury.sefeed.util.CLocationDetailsVO;
import com.inttra.mercury.sefeed.util.CPartiesWithAccessVO;
import com.inttra.mercury.sefeed.util.CPropertiesVO;
import com.inttra.mercury.sefeed.util.CTransactionVO;
import com.inttra.mercury.sefeed.util.CVisibilityConstants;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
public class SEFeedService {
    private StatusEventFeedDao seFeedDao;
    private ContainerEventDao seDao;
    private SERepository repository;
    private BookingDao bookingDao;

    @Inject
    public SEFeedService(StatusEventFeedDao seFeedDao, ContainerEventDao seDao, SERepository repository) {
        this.seFeedDao = seFeedDao;
        this.seDao = seDao;
        this.repository = repository;
    }

    public void save(ContainerEvent containerEvent) {
        seDao.save(containerEvent);
        log.info("Save ContainerEvent with Id :" + containerEvent.getId());
    }

    /**
     * Method to bulk update SE Feed status using feed id
     */
    public void updateSEFeedStatus(final List<BigDecimal> seFeedIds, final int status) throws EPersistence {
        seFeedDao.updateSEFeedStatus(seFeedIds, status);
    }

    /**
     * Method to get a number of Status Event transaction header id and SE Feed
     * ID mentioned in fetch size for a batch of carriers
     */
    public List<String> getStatusEventByBatchNumbers(final List<Integer> batchNumbers, final Integer fetchSize) throws EPersistence {
        return seFeedDao.getStatusEventByBatchNumbers(batchNumbers, fetchSize);
    }

    public CContentVO getSEDetails(final String transactionId) throws EPersistence {
        return seFeedDao.getSEDetails(transactionId);
    }

    /**
     * Method to reset SE feed status back to SUBMITTED or COMPLETED if records
     * stay in PROCESSING status for long if timer gets stuck for some reason.
     */
    public void resetSEFeedStatus() throws EPersistence {
        seFeedDao.resetSEFeedStatus();
    }

    public CContentVO getContent(String transactionId) throws Exception {
        StatusEventHeaderInfo statusEventInfo = repository.getStatusEventHeaderInfo(transactionId);
        Booking booking = getBooking(statusEventInfo.getCarrier(), statusEventInfo.getCarrierReferenceNum());
        CContentVO contentVO = new CContentVO();
        contentVO.setDetails(getDetailsVO(transactionId));
        contentVO.setProperties(getProperties(transactionId, statusEventInfo, booking));
        setReportingEntity(contentVO, transactionId);
        return contentVO;
    }


    private CDetailsVO getDetailsVO(String transactionId) throws Exception {
        CDetailsVO detailsVO = getEquipmentDetailsAndFullIndicator(transactionId);
        detailsVO.setEventDetails(getEventDetails(transactionId));
        return detailsVO;
    }

    private CPropertiesVO getProperties(String transactionId, StatusEventHeaderInfo statusEventInfo, final Booking booking) throws Exception {
        CPropertiesVO properties = new CPropertiesVO();
        CCarriageVO carriage = getCarriage(transactionId);
        if (statusEventInfo.isBk2_match_ind())
            properties.setBkTransactions(getBKMatchData(booking));
        if (statusEventInfo.isSi_match_ind())
            properties.setSiTransactions(getSIMatchData(transactionId));
        properties.setParties(getPartiesWithAccess(transactionId, statusEventInfo, booking));
        properties.setCarriage(carriage);
        properties.setLocationDetails(getLocations(transactionId));
        return properties;
    }

    private CDetailsVO getEquipmentDetailsAndFullIndicator(String transactionId) throws Exception {
        EquipmentDetails equipmentDetails = repository.getEquipmentDetailsAndFullIndicator(transactionId);
        CDetailsVO equipmentSize = new CDetailsVO();
        if (null != equipmentDetails) {
            equipmentSize.setEquipmentSizeCodeType(CVisibilityConstants.ISO);
            equipmentSize.setEquipmentSizeCodeValue(equipmentDetails.getEquipmentSizeCodeValue());
            equipmentSize.setEquipmentSizeDescription(equipmentDetails.getEquipmentSizeDescription());
            equipmentSize.setFullIndicator(equipmentDetails.getFullIndicator());
            equipmentSize.setEquipmentIdentifier(equipmentDetails.getEquipmentIdentifier());
        }
        return equipmentSize;
    }

    private CEventDetailsVO getEventDetails(String transactionId) throws Exception {
        CEventDetailsVO eventDetails = new CEventDetailsVO();
        eventDetails.setEventCategory(CVisibilityConstants.CONTAINER_STATUS_EVENT);
        eventDetails.setEventSource(CVisibilityConstants.PROVIDED_BY_CARRIER);
        getEventCodeDetails(transactionId, eventDetails);
        getEventLocationDetails(transactionId, eventDetails);
        getEventDateDetails(transactionId, eventDetails);
        getEventReferenceDetails(transactionId, eventDetails);
        return eventDetails;
    }

    private void getEventCodeDetails(final String transactionId, final CEventDetailsVO eventDetails) throws Exception {
        Optional<EventCode> eventCode = repository.getEventCodeDetails(transactionId);
        if (eventCode.isPresent()) {
            eventDetails.setEventCodeValue(eventCode.get().getEventCodeValue());
            eventDetails.setEventCodeType(CVisibilityConstants.INTTRA);
            eventDetails.setEventDescription(eventCode.get().getEventDescription());
        }
    }

    private void getEventLocationDetails(final String transactionId, final CEventDetailsVO eventDetails) throws Exception {
        Optional<EventLocationDetails> eventLocationDetails = repository.getEventLocationDetails(transactionId);
        if (eventLocationDetails.isPresent()) {
            eventDetails.setEventLocationIdentifierType(CVisibilityConstants.UNLOC);
            eventDetails.setEventLocationIdentifierValue(eventLocationDetails.get().getEventLocationIdentifierValue());
            eventDetails.setEventLocationType(eventLocationDetails.get().getEventLocationType());
            eventDetails.setEventLocationName(eventLocationDetails.get().getEventLocationName());
            eventDetails.setEventLocationLiteral(eventLocationDetails.get().getEventLocationLiteral());
        }
    }

    private void getEventDateDetails(String transactionId, final CEventDetailsVO eventDetails) throws Exception {
        Optional<List<CEventDateVO>> eventDateDetails = repository.getEventDateDetails(transactionId);
        List<CEventDateVO> eventDates = null;
        if (eventDateDetails.isPresent()) {
            eventDates = new ArrayList<CEventDateVO>();
            for (CEventDateVO eventDateVO : eventDateDetails.get()) {
                CEventDateVO eventDate = new CEventDateVO();
                eventDate.setEventDateFormat(eventDateVO.getEventDateFormat());
                eventDate.setEventDateType(eventDateVO.getEventDateType());
                eventDate.setEventDateValue(eventDateVO.getEventDateValue());
                eventDates.add(eventDate);
            }
            eventDetails.setEventDates(eventDates);
        }
    }

    private void getEventReferenceDetails(final String transactionId, final CEventDetailsVO eventDetails) throws Exception {
        Optional<List<CEventReferenceVO>> eventReferenceDetails = repository.getEventReferenceDetails(transactionId);
        if (eventReferenceDetails.isPresent()) {
            List<CEventReferenceVO> eventReferences = new ArrayList<CEventReferenceVO>();
            for (CEventReferenceVO eventRefData : eventReferenceDetails.get()) {
                CEventReferenceVO reference = new CEventReferenceVO();
                reference.setEventReferenceType(eventRefData.getEventReferenceType());
                reference.setEventReferenceValue(eventRefData.getEventReferenceValue());
                eventReferences.add(reference);
            }
            eventDetails.setEventReferences(eventReferences);
        }
    }

    private CCarriageVO getCarriage(final String transactionId) throws Exception {
        Optional<CCarriageVO> carriageVO = repository.getCarriage(transactionId);
        CCarriageVO carriage = null;
        if (carriageVO.isPresent()) {
            carriage = new CCarriageVO();
            carriage.setCarrierSCAC(carriageVO.get().getCarrierSCAC());
            carriage.setConveyanceNumber(carriageVO.get().getConveyanceNumber());
            carriage.setCarriageMode(CVisibilityConstants.MARITIME_TRANSPORT);
            carriage.setTransportStage(carriageVO.get().getTransportStage());
            carriage.setVesselFlagCountryCodeValue(carriageVO.get().getVesselFlagCountryCodeValue());
            carriage.setVesselFlagCountryCodeType(CVisibilityConstants.ISO);
            carriage.setLloydsCode(carriageVO.get().getLloydsCode());
            carriage.setVesselName(carriageVO.get().getVesselName());
        }
        return carriage;
    }

    private List<CTransactionVO> getBKMatchData(final Booking booking) throws Exception {
        List<CTransactionVO> bkMatchData = new ArrayList<CTransactionVO>();
        if (booking != null) {
            CTransactionVO bkTransaction = new CTransactionVO();
            bkTransaction.setIdentifierType(CVisibilityConstants.INTTRA_REFERENCE);
            bkTransaction.setType(CVisibilityConstants.BOOKING);
            bkTransaction.setIdentifierValue(booking.getInttraReferenceNumber());
            bkMatchData.add(bkTransaction);
        }
        /*
        Optional<List<String>> inttraRefs = repository.getBKMatchData(transactionId);
        List<CTransactionVO> bkMatchData = new ArrayList<CTransactionVO>();

        if(inttraRefs.isPresent()){
            for(String inttraRef : inttraRefs.get()){
                CTransactionVO bkTransaction = new CTransactionVO();
                bkTransaction.setIdentifierType(CVisibilityConstants.INTTRA_REFERENCE);
                bkTransaction.setType(CVisibilityConstants.BOOKING);

                BigDecimal reference = new BigDecimal(inttraRef);
                if (null != reference) {
                    bkTransaction.setIdentifierValue(reference.toString());
                }

                bkMatchData.add(bkTransaction);
            }
        }
        */
        return bkMatchData;
    }

    private List<CTransactionVO> getSIMatchData(final String transactionId) throws Exception {
        Optional<List<String>> siIds = repository.getSIMatchData(transactionId);
        List<CTransactionVO> siMatchData = new ArrayList<CTransactionVO>();
        if (siIds.isPresent()) {
            for (String siId : siIds.get()) {
                final CTransactionVO siTransactionType = new CTransactionVO();
                siTransactionType.setType(CVisibilityConstants.SHIPPING_INSTRUCTION);
                siTransactionType.setIdentifierType(CVisibilityConstants.INTTRA_REFERENCE);
                final BigDecimal referenceNumber = new BigDecimal(siId);
                if (null != referenceNumber) {
                    siTransactionType.setIdentifierValue(referenceNumber.toString());
                }
                siMatchData.add(siTransactionType);
            }
        }
        return siMatchData;
    }

    private List<CLocationDetailsVO> getLocations(final String transactionId) throws Exception {
        List<CLocationDetailsVO> locations = null;
        Optional<List<CLocationDetailsVO>> locationDetails = repository.getLocations(transactionId);
        if (locationDetails.isPresent()) {
            locations = new ArrayList<>();
            for (CLocationDetailsVO locationDetail : locationDetails.get()) {
                CLocationDetailsVO location = new CLocationDetailsVO();
                location.setLocationIdentifierValue(locationDetail.getLocationIdentifierValue());
                location.setLocationIdentifierType(CVisibilityConstants.UNLOC);
                location.setCity(locationDetail.getCity());
                location.setCountry(locationDetail.getCountry());
                location.setLocationSystemLiteral(locationDetail.getLocationSystemLiteral());
                location.setLocationType(locationDetail.getLocationType());

                CLocationDateVO locationDate = new CLocationDateVO();
                locationDate.setLocationDateFormat(locationDetail.getLocationDate().getLocationDateFormat());
                locationDate.setLocationDateType(locationDetail.getLocationDate().getLocationDateType());
                locationDate.setLocationDateValue(locationDetail.getLocationDate().getLocationDateValue());
                location.setLocationDate(locationDate);

                locations.add(location);

            }
        }
        return getFilteredLocations(locations);
    }

    private List<CLocationDetailsVO> getFilteredLocations(final List<CLocationDetailsVO> listWithDuplicates) {
        Map<String, CLocationDetailsVO> locations = new HashMap<String, CLocationDetailsVO>();

        if (null != listWithDuplicates && !listWithDuplicates.isEmpty()) {
            for (CLocationDetailsVO location : listWithDuplicates) {
                if (null != locations.get(location.getLocationType())) {
                    CLocationDateVO locationDate = location.getLocationDate();
                    locations.get(location.getLocationType()).getLocationDates().put(locationDate.getLocationDateType(), locationDate);
                } else {
                    Map<String, CLocationDateVO> locationDates = new HashMap<String, CLocationDateVO>();
                    CLocationDateVO locationDate = location.getLocationDate();
                    locationDates.put(locationDate.getLocationDateType(), locationDate);
                    location.setLocationDates(locationDates);
                    locations.put(location.getLocationType(), location);
                }
            }
        }

        return new ArrayList<CLocationDetailsVO>(locations.values());
    }

    private void setReportingEntity(CContentVO contentVO, final String transactionId) throws Exception {
        Optional<ReportingEntity> reportingEntity = repository.getReportingEntity(transactionId);
        if (reportingEntity.isPresent()) {
            contentVO.setCarrierId(reportingEntity.get().getCarrierId());
            String companyName = reportingEntity.get().getCarrierName();
            contentVO.getDetails().getEventDetails().setReportingEntity(companyName);
        }
    }


    private List<CPartiesWithAccessVO> getPartiesWithAccess(final String transactionId, final StatusEventHeaderInfo matchIndicator,
                                                            final Booking booking) throws Exception {
        Set<CPartiesWithAccessVO> partiesWithAccess = new HashSet<>();
        if (matchIndicator.isBk2_match_ind()) {
            Optional<List<String>> bk = repository.getBKPartiesWithAccess(transactionId);
            if (bk.isPresent()) {
                Set<Party> parties = booking.calcValidRequestParties();
                for (Party party : parties) {
                    final CPartiesWithAccessVO partyVO = new CPartiesWithAccessVO();
                    partyVO.setPartyIdentifierType(CVisibilityConstants.INTTRA_COMPANY_ID);
                    partyVO.setPartyIdentifierValue(party.getPartyId());
                    partiesWithAccess.add(partyVO);
                }
            }
        }

        if (matchIndicator.isSi_match_ind()) {
            partiesWithAccess.addAll(buildSetForPartiesWithAccess(repository.getSIPartiesWithAccess(transactionId))); //TODO
        }

        if (matchIndicator.isFour_f_match_ind()) {
            partiesWithAccess.addAll(buildSetForPartiesWithAccess(repository.getFFPartiesWithAccess(transactionId)));
        }

        partiesWithAccess.addAll(buildSetForPartiesWithAccess(repository.getCarrierForAccess(transactionId)));
        return partiesWithAccess.stream().collect(Collectors.toList());
    }


    private Set<CPartiesWithAccessVO> buildSetForPartiesWithAccess(Optional<Set<String>> companies) throws Exception {
        Set<CPartiesWithAccessVO> partiesWithAccess = null;
        if (companies.isPresent()) {
            partiesWithAccess = new HashSet<CPartiesWithAccessVO>();
            for (String company : companies.get()) {
                final CPartiesWithAccessVO party = new CPartiesWithAccessVO();
                party.setPartyIdentifierType(CVisibilityConstants.INTTRA_COMPANY_ID);

                final BigDecimal companyId = new BigDecimal(company);
                if (null != companyId) {
                    party.setPartyIdentifierValue(companyId.toString());
                }
                partiesWithAccess.add(party);
            }
        }
        return partiesWithAccess;
    }

    private Booking getBooking(String carrierScac, String carrierReferenceNumber) {
        if (!Strings.isNullOrEmpty(carrierScac) && !Strings.isNullOrEmpty(carrierReferenceNumber)) {
            List<BookingDetail> bookingDetailList = bookingDao.findByCarrierScacAndCarrierReferenceNumber(carrierScac, carrierReferenceNumber);
            if (bookingDetailList != null && !bookingDetailList.isEmpty()) {
                return new Booking(bookingDetailList);
            }
        }
        throw new RuntimeException("No Booking Found for carrierScac - " + carrierScac + ", carrierReferenceNumber - " + carrierReferenceNumber);
    }

}




