package com.inttra.mercury.cam.bookingnotice.service;

import com.inttra.mercury.cam.allocation.service.AllocationSearchCriteria;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.model.BookingNoticeUtil;
import com.inttra.mercury.cam.core.model.Geography;
import com.inttra.mercury.cam.core.model.LocationIdentifier;
import com.inttra.mercury.cam.core.model.LocationIdentifierAssociation;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.core.service.external.GeographyClient;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.cam.customer.model.Customer;
import com.inttra.mercury.cam.customer.service.CustomerService;
import com.inttra.mercury.cam.redshift.model.ReferenceType;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static com.inttra.mercury.cam.bookingnotice.model.PartyType.Consignee;
import static com.inttra.mercury.cam.bookingnotice.model.PartyType.Shipper;
import static java.util.stream.Collectors.toList;

@Slf4j
public class AllocationSearchCriteriaBuilder {

    private final NetworkParticipantServiceClient networkParticipantClient;
    private final GeographyClient geographyClient;
    private final CustomerService customerService;

    @Inject
    public AllocationSearchCriteriaBuilder(NetworkParticipantServiceClient networkParticipantClient,
                                           GeographyClient geographyClient,
                                           CustomerService customerService) {

        this.networkParticipantClient = networkParticipantClient;
        this.geographyClient = geographyClient;
        this.customerService = customerService;
    }

    public AllocationSearchCriteria createFromBookingNoticeHeader(BookingNotice bookingNotice) {
        try {
            Integer carrierParticipantId = getCarrierParticipantId(bookingNotice.getCarrier().getScac());
            YearAndWeek sailDate = new YearAndWeek(bookingNotice.getFirstMainCarriage().getEstimatedDepartureDateTimeUTC());
            List<String> portOfLoadLocationCodes = getRelatedLocationCodes(bookingNotice.getFirstMainCarriage().getPortOfLoadUNLoc());
            List<String> portOfDischargeLocationCodes = getRelatedLocationCodes(bookingNotice.getLastMainCarriage().getPortOfDischargeUNLoc());
            String contractNumber = BookingNoticeUtil.getReference(bookingNotice, ReferenceType.CarrierContractNumber).orElse(null);
            Integer parentBookerNetworkParticipantId = bookingNotice.getBookerParticipantId();
            String consignorCustomerKey = BookingNoticeUtil.getParty(bookingNotice, Shipper)
                    .flatMap(party -> getCustomerParticipantKey(party.getPartnerAlias(), parentBookerNetworkParticipantId))
                    .orElse(null);
            String consigneeCustomerKey = BookingNoticeUtil.getParty(bookingNotice, Consignee)
                    .flatMap(party -> getCustomerParticipantKey(party.getPartnerAlias(), parentBookerNetworkParticipantId))
                    .orElse(null);

            if (consignorCustomerKey == null && consigneeCustomerKey == null) {
                throw new InvalidBookingNoticeException("Can't resolve any customers in the Booking");
            }

            return AllocationSearchCriteria.builder()
                    .carrierParticipantId(carrierParticipantId)
                    .contractNumber(contractNumber)
                    .sailDate(sailDate)
                    .portOfLoadLocationCodes(portOfLoadLocationCodes)
                    .portOfDischargeLocationCodes(portOfDischargeLocationCodes)
                    .globalParticipantId(parentBookerNetworkParticipantId)
                    .consignor(consignorCustomerKey)
                    .consignee(consigneeCustomerKey)
                    .build();
        } catch (Exception e) {
            throw new UnableToCreateSearchCriteriaException(e.getMessage(), e);
        }
    }

    private List<String> getRelatedLocationCodes(String unLocationCode) {
        Optional<Geography> geography = geographyClient.getByUnlocCode(unLocationCode);
        if (geography.isPresent()) {
            List<String> identifierList = Optional.ofNullable(geography.get().getIdentifiers())
                    .orElseGet(Collections::emptyList)
                    .stream()
                    .map(LocationIdentifier::getValue)
                    .collect(toList());
            List<String> identifierAssociationList = Optional.ofNullable(geography.get().getIdentifierAssociations())
                    .orElseGet(Collections::emptyList)
                    .stream()
                    .map(LocationIdentifierAssociation::getValue)
                    .collect(toList());
            identifierList.addAll(identifierAssociationList);
            return identifierList.isEmpty() ? Collections.singletonList(geography.get().getUnLocode()) : identifierList;
        } else {
            throw new InvalidBookingNoticeException("Can't find location for given UNLOC: " + unLocationCode);
        }
    }

    private Integer getCarrierParticipantId(String carrierScac) {
        return networkParticipantClient.findNetworkParticipantByScac(carrierScac)
                .orElseThrow(() -> new InvalidBookingNoticeException("Can't find carrier for given SCAC: " + carrierScac))
                .getId();
    }

    private Optional<String> getCustomerParticipantKey(String alias, Integer globalParticipantId) {
        Optional<Customer> optionalAlias = customerService.getByAlias(globalParticipantId, alias);
        return optionalAlias.map(Customer::getCustomerKey);
    }
}
