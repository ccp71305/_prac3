package com.inttra.mercury.sefeed.service;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.common.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.common.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.common.schema.visibility.export.v1.PIPartyIdentifierRoleValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIPartyIdentifierTransactionTypeValues;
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
    private ContainerEventDao seDao;
    private SERepository repository;
    private BookingDao bookingDao;
    private NetworkParticipantService networkParticipantService;

    @Inject
    public SEFeedService(ContainerEventDao seDao, SERepository repository, BookingDao bookingDao,
                         NetworkParticipantService networkParticipantService) {
        this.seDao = seDao;
        this.repository = repository;
        this.bookingDao = bookingDao;
        this.networkParticipantService = networkParticipantService;
    }

    public void save(ContainerEvent containerEvent) {
        seDao.save(containerEvent);
        log.info(String.format("ContainerEvent Saved - BookingNumber : %s, ContainerNumber : %s, Saved Id : %s ",
                containerEvent.getBookingNumber(),
                containerEvent.getEquipmentIdentifier(),
                containerEvent.getId()));
    }

    public StatusEventHeaderInfo getStatusEventHeaderInfo(String transactionId) {
        return repository.getStatusEventHeaderInfo(transactionId);
    }

    public Booking getBooking(StatusEventHeaderInfo statusEventInfo) {
        return getBooking(statusEventInfo.getCarrierId(), statusEventInfo.getCarrierReferenceNum());
    }

    public CContentVO getContent(String transactionId, Booking booking, StatusEventHeaderInfo statusEventInfo) throws Exception {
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
        if (booking != null)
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

                if (locationDetail.getLocationDate() != null) {
                    CLocationDateVO locationDate = new CLocationDateVO();
                    locationDate.setLocationDateFormat(locationDetail.getLocationDate().getLocationDateFormat());
                    locationDate.setLocationDateType(locationDetail.getLocationDate().getLocationDateType());
                    locationDate.setLocationDateValue(locationDetail.getLocationDate().getLocationDateValue());
                    location.setLocationDate(locationDate);
                    locations.add(location);
                }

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

            long startTime = System.currentTimeMillis();
            Optional<NetworkParticipant> networkParticipant = this.networkParticipantService
                    .getByInttraCompanyId(reportingEntity.get().getCarrierId());
            log.info("Network service call - ReportingEntityIdentifier Carrier :{} in {}ms", reportingEntity.get().getCarrierId(), (System.currentTimeMillis() - startTime));

            if (networkParticipant.isPresent()) {
                contentVO.getDetails().getEventDetails().setReportingEntityIdentifier(networkParticipant.get().getScacCode());
            }
        }
    }


    private List<CPartiesWithAccessVO> getPartiesWithAccess(final String transactionId, final StatusEventHeaderInfo matchIndicator,
                                                            final Booking booking) throws Exception {
        Set<CPartiesWithAccessVO> partiesWithAccess = new HashSet<>();
        if (booking != null) {
            BookingDetail latestCarrierBookingDetail = booking.getLatestCarrierBookingDetail();
            BookingDetail latestCustomerBookingDetail = booking.getLatestCustomerBookingDetail();
            List<TransactionParty> parties = new ArrayList<>();
            //Get all parties from latest customer version except Carrier
            if (latestCustomerBookingDetail != null) {
                boolean enrichmentIsNotNull = latestCustomerBookingDetail.getEnrichedAttributes() != null;
                if ( enrichmentIsNotNull && latestCustomerBookingDetail.getEnrichedAttributes().getTransactionPartyList() != null) {
                    parties.addAll(latestCustomerBookingDetail.getEnrichedAttributes().getTransactionPartyList()
                            .stream()
                            .filter(party -> !party.getPartyRole().equals("Carrier"))
                            .collect(Collectors.toList()));
                } else {
                    String message = (enrichmentIsNotNull)
                            ? "Enrichment is not null, Enrichment.TransactionPartyList IS NULL"
                            : "Enrichment IS NULL";
                    log.warn("Latest Customer Booking Detail [HashKey: {} Seq: {}] - {}",
                            latestCustomerBookingDetail.getHashKey(), latestCustomerBookingDetail.getSequenceNumber(), message);

                }
            }

            //Get Carrier from Latest Carrier Version, Also party types that are not present in Latest Customer Version
            if (latestCarrierBookingDetail != null)  {
                boolean enrichmentIsNotNull = latestCarrierBookingDetail.getEnrichedAttributes() != null;
                if (enrichmentIsNotNull && latestCarrierBookingDetail.getEnrichedAttributes().getTransactionPartyList() != null) {
                    for (TransactionParty transactionParty : latestCarrierBookingDetail.getEnrichedAttributes().getTransactionPartyList()) {
                        if (!parties.stream().filter(x -> x.getPartyRole().equals(transactionParty.getPartyRole())).findFirst().isPresent()) {
                            parties.add(transactionParty);
                        } else {
                            Optional<TransactionParty> transParty =
                                    parties.stream()
                                            .filter(x -> x.getPartyRole().equals(transactionParty.getPartyRole())).findFirst();
                            if (transParty.isPresent()) {
                                if (transParty.get().getPartyINTTRACompanyId() != null &&
                                        transactionParty.getPartyINTTRACompanyId() != null &&
                                        !transParty.get().getPartyINTTRACompanyId().equalsIgnoreCase(transactionParty.getPartyINTTRACompanyId())) {
                                    final CPartiesWithAccessVO partyVO = new CPartiesWithAccessVO();
                                    partyVO.setPartyIdentifierType(CVisibilityConstants.INTTRA_COMPANY_ID);
                                    partyVO.setPartyIdentifierValue(transactionParty.getPartyId());
                                    partiesWithAccess.add(partyVO);
                                }
                            }
                        }
                    }
                } else {
                    String message = (enrichmentIsNotNull)
                            ? "Enrichment is not null, Enrichment.TransactionPartyList IS NULL"
                            : "Enrichment IS NULL";
                    log.warn("Latest Carrier Booking Detail [HashKey: {} Seq: {}] - {}",
                            latestCarrierBookingDetail.getHashKey(), latestCarrierBookingDetail.getSequenceNumber(), message);

                }
            }

            for (TransactionParty party : parties) {
                try {
                    final CPartiesWithAccessVO partyVO = new CPartiesWithAccessVO();
                    partyVO.setPartyIdentifierType(CVisibilityConstants.INTTRA_COMPANY_ID);
                    partyVO.setPartyIdentifierValue(party.getPartyId());
                    partyVO.setRole(PIPartyIdentifierRoleValues.fromValue(party.getPartyRole()));
                    partyVO.setTransactionType(PIPartyIdentifierTransactionTypeValues.Booking);
                    partiesWithAccess.add(partyVO);
                } catch (Exception ex) {
                    log.warn("Ignoring unidentified parties ", ex);
                }
            }
        }

        if (matchIndicator.isSi_match_ind()) {
            addPartiesWithAccess(partiesWithAccess, repository.getSIPartiesWithAccess(transactionId), null);
        }

        if (matchIndicator.isFour_f_match_ind()) {
            addPartiesWithAccess(partiesWithAccess, repository.getFFPartiesWithAccess(transactionId), PIPartyIdentifierTransactionTypeValues.FF);
        }

        addCarrierParty(partiesWithAccess, repository.getCarrierForAccess(transactionId), booking);

        return partiesWithAccess.stream().collect(Collectors.toList());
    }

    private void addPartiesWithAccess(Set<CPartiesWithAccessVO> partiesWithAccess,
                                      Optional<Set<String>> companiesToAdd,
                                      PIPartyIdentifierTransactionTypeValues transactionType) throws Exception {
        Set<CPartiesWithAccessVO> additionalPartiesWithAccess = buildSetForPartiesWithAccess(companiesToAdd, null);
        if (additionalPartiesWithAccess != null) {
            partiesWithAccess.addAll(additionalPartiesWithAccess);
        }
    }

    private Set<CPartiesWithAccessVO> buildSetForPartiesWithAccess(Optional<Set<String>> companies,
                                                                   PIPartyIdentifierTransactionTypeValues transactionType) throws Exception {
        Set<CPartiesWithAccessVO> partiesWithAccess = null;
        if (companies.isPresent()) {
            partiesWithAccess = new HashSet<>();
            for (String company : companies.get()) {
                final CPartiesWithAccessVO party = new CPartiesWithAccessVO();
                party.setPartyIdentifierType(CVisibilityConstants.INTTRA_COMPANY_ID);
                // Verify company is a valid Number
                // Throw exception if not able to convert String to Number
                BigDecimal companyId = new BigDecimal(company);
                party.setPartyIdentifierValue(companyId.toString());
                if (transactionType != null) {
                    party.setTransactionType(transactionType);
                }
                partiesWithAccess.add(party);
            }
        }
        return partiesWithAccess;
    }

    private void addCarrierParty(Set<CPartiesWithAccessVO> partiesWithAccess, Optional<Set<String>> carriers, Booking booking) throws Exception {
        Set<CPartiesWithAccessVO> carrierParties = buildSetForPartiesWithAccess(carriers, null);
        if (carrierParties != null) {
            partiesWithAccess.addAll(
                    carrierParties
                            .stream()
                            .peek(party -> {
                                if (booking != null) {
                                    party.setRole(PIPartyIdentifierRoleValues.Carrier);
                                    party.setTransactionType(PIPartyIdentifierTransactionTypeValues.Booking);
                                }
                            })
                            .collect(Collectors.toSet())
            );
        }
    }

    private Booking getBooking(String carrierId, String carrierReferenceNumber) {
        if (!Strings.isNullOrEmpty(carrierId) && !Strings.isNullOrEmpty(carrierReferenceNumber)) {
            List<BookingDetail> bookingDetailList = bookingDao.findByCarrierIdAndCarrierReferenceNumber(carrierId, carrierReferenceNumber);
            if (bookingDetailList != null && !bookingDetailList.isEmpty()) {
                return new Booking(bookingDetailList);
            }
        }
        throw new RuntimeException("No Booking Found for carrierId - " + carrierId + ", carrierReferenceNumber - " + carrierReferenceNumber);
    }

}




