package com.inttra.mercury.cam.bookingnotice.service;

import com.inttra.mercury.cam.allocation.service.AllocationSearchCriteria;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.model.BookingNoticeUtil;
import com.inttra.mercury.cam.bookingnotice.model.Container;
import com.inttra.mercury.cam.core.TeuUtil;
import com.inttra.mercury.cam.core.model.ContainerType;
import com.inttra.mercury.cam.core.model.Geography;
import com.inttra.mercury.cam.core.model.LocationIdentifier;
import com.inttra.mercury.cam.core.model.LocationIdentifierAssociation;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.core.service.external.ContainerTypeServiceClient;
import com.inttra.mercury.cam.core.service.external.GeographyClient;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.cam.customer.model.Customer;
import com.inttra.mercury.cam.customer.service.CustomerService;
import com.inttra.mercury.cam.redshift.model.ReferenceType;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static com.inttra.mercury.cam.redshift.model.PartyType.Consignee;
import static com.inttra.mercury.cam.redshift.model.PartyType.Shipper;
import static java.util.stream.Collectors.toList;

@Slf4j
public class AllocationCriteriaBuilder {

    private final NetworkParticipantServiceClient networkParticipantClient;
    private final GeographyClient geographyClient;
    private final ContainerTypeServiceClient containerTypeService;
    private final CustomerService customerService;

    @Inject
    public AllocationCriteriaBuilder(NetworkParticipantServiceClient networkParticipantClient,
                                     GeographyClient geographyClient,
                                     ContainerTypeServiceClient containerTypeService, CustomerService customerService) {

        this.networkParticipantClient = networkParticipantClient;
        this.geographyClient = geographyClient;
        this.containerTypeService = containerTypeService;
        this.customerService = customerService;
    }

    public AllocationSearchCriteria prepareAllocationSearchCriteria(BookingNotice bookingNotice) {

        try {
            Integer carrierParticipantId = getCarrierParticipantId(bookingNotice.getCarrier().getScac());
            Integer yearWeek = toYearAndWeek(bookingNotice.getFirstMainCarriage().getEstimatedDepartureDateTimeUTC());
            List<String> portOfLoadLocationCodes = getRelatedLocationCodes(bookingNotice.getFirstMainCarriage().getPortOfLoadUNLoc());
            List<String> portOfDischargeLocationCodes = getRelatedLocationCodes(bookingNotice.getLastMainCarriage().getPortOfDischargeUNLoc());
            Integer teuQuantity = getTeuQuantity(bookingNotice).intValue();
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

            String containerType = bookingNotice.getContainers().get(0).getContainerISOCode();

            return new AllocationSearchCriteria(
                    carrierParticipantId,
                    contractNumber,
                    yearWeek,
                    portOfLoadLocationCodes,
                    portOfDischargeLocationCodes,
                    teuQuantity,
                    parentBookerNetworkParticipantId,
                    getBookerInttraCompanyId(bookingNotice.getBookerParticipantId()),
                    consignorCustomerKey,
                    consigneeCustomerKey,
                    containerType);
        } catch (Exception e) {
            throw new UnableToCreateSearchCriteriaException(e.getMessage(), e);
        }
    }

    private Float getTeuQuantity(BookingNotice bookingNotice) {
        Container container = getContainer(bookingNotice);

        ContainerType containerType = containerTypeService.getContainerType(container.getContainerISOCode())
                .orElseThrow(() -> new InvalidBookingNoticeException("Unable to find container: " + container.getContainerISOCode()));

        return TeuUtil.calculateTeu(containerType, container.getCount());
    }

    private Container getContainer(BookingNotice bookingNotice) {
        List<Container> containers = bookingNotice.getContainers();
        if (containers.isEmpty() || containers.size() > 1) {
            throw new InvalidBookingNoticeException("Only one container per bookingNotice is supported.");
        }

        return containers.get(0);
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

    private Integer toYearAndWeek(LocalDateTime dateTimeUTC) {
        return new YearAndWeek(dateTimeUTC).toInt();
    }

    private Integer getCarrierParticipantId(String carrierScac) {
        return networkParticipantClient.findNetworkParticipantByScac(carrierScac)
                .orElseThrow(() -> new InvalidBookingNoticeException("Can't find carrier for given SCAC: " + carrierScac))
                .getId();
    }

    private Integer getBookerInttraCompanyId(Integer networkParticipantId) {
        return networkParticipantClient.getNetworkParticipantById(networkParticipantId)
                .orElseThrow(() -> new InvalidBookingNoticeException("Can't find inttra id for given network participant id: " + networkParticipantId))
                .getInttraCompanyId();
    }

    private Optional<String> getCustomerParticipantKey(String alias, Integer globalParticipantId) {
        Optional<Customer> optionalAlias = customerService.getByAlias(globalParticipantId, alias);
        return optionalAlias.map(Customer::getCustomerKey);
    }
}
