package com.inttra.mercury.cam.bookingnotice.service;

import com.inttra.mercury.cam.allocation.service.AllocationSearchCriteria;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.model.BookingNoticeUtil;
import com.inttra.mercury.cam.bookingnotice.model.Container;
import com.inttra.mercury.cam.core.TeuUtil;
import com.inttra.mercury.cam.core.model.ContainerType;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.core.service.ContainerTypeService;
import com.inttra.mercury.cam.core.service.external.GeographyClient;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.cam.redshift.model.ReferenceType;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import java.time.LocalDateTime;
import java.util.List;

import static com.inttra.mercury.cam.redshift.model.PartyType.Consignee;
import static com.inttra.mercury.cam.redshift.model.PartyType.Shipper;

@Slf4j
public class AllocationCriteriaBuilder {

    private NetworkParticipantServiceClient networkParticipantClient;
    private GeographyClient geographyClient;
    private ContainerTypeService containerTypeService;

    @Inject
    public AllocationCriteriaBuilder(NetworkParticipantServiceClient networkParticipantClient,
                                     GeographyClient geographyClient,
                                     ContainerTypeService containerTypeService) {

        this.networkParticipantClient = networkParticipantClient;
        this.geographyClient = geographyClient;
        this.containerTypeService = containerTypeService;
    }

    public AllocationSearchCriteria prepareAllocationSearchCriteria(BookingNotice bookingNotice) {

        try {
            Integer carrierParticipantId = getCarrierParticipantId(bookingNotice.getCarrier().getScac());
            Integer yearWeek = toYearAndWeek(bookingNotice.getFirstMainCarriage().getEstimatedDepartureDateTimeUTC());
            Integer portOfLoadLocationId = getLocationId(bookingNotice.getFirstMainCarriage().getPortOfLoadUNLoc());
            Integer portOfDischargeLocationId = getLocationId(bookingNotice.getLastMainCarriage().getPortOfDischargeUNLoc());
            Integer teuQuantity = getTeuQuantity(bookingNotice).intValue();
            String contractNumber = BookingNoticeUtil.getReference(bookingNotice, ReferenceType.CarrierContractNumber).orElse(null);
            Integer globalCustomerId = getCustomerParticipantId(Integer.valueOf(bookingNotice.getBookerParticipantId()));
            Integer consignorCustomerId = null;
            Integer consigneeCustomerId = null;
            try {
                consignorCustomerId = BookingNoticeUtil.getParty(bookingNotice, Shipper).map(party -> getCustomerParticipantId(party.getPartnerAlias(), globalCustomerId))
                        .orElse(null);
            } catch (InvalidCustomerException ex) {
                log.warn("Customer unknown :", ex);
            }
            try {
                consigneeCustomerId = BookingNoticeUtil.getParty(bookingNotice, Consignee).map(party -> getCustomerParticipantId(party.getPartnerAlias(), globalCustomerId)).orElse(null);
            } catch (InvalidCustomerException ex) {
                log.warn("Customer unknown :", ex);
            }

            if (consignorCustomerId == null && consigneeCustomerId == null)
                new InvalidBookingNoticeException("Can't resolve any customers in the Booking");

            String containerType = bookingNotice.getContainers().get(0).getContainerISOCode();

            return new AllocationSearchCriteria(
                    carrierParticipantId,
                    contractNumber,
                    yearWeek,
                    portOfLoadLocationId,
                    portOfDischargeLocationId,
                    teuQuantity,
                    globalCustomerId,
                    Integer.parseInt(bookingNotice.getBookerParticipantId()), //TODO:
                    consignorCustomerId,
                    consigneeCustomerId,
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

    private Integer getLocationId(String unLocationCode) {
        return geographyClient.getByUnlocCode(unLocationCode)
                .orElseThrow(() -> new InvalidBookingNoticeException("Can't find locationId for given UNLOC: " + unLocationCode))
                .getLocationId();
    }

    private Integer toYearAndWeek(LocalDateTime dateTimeUTC) {
        return new YearAndWeek(dateTimeUTC).toInt();
    }

    private Integer getCarrierParticipantId(String carrierScac) {
        return networkParticipantClient.findNetworkParticipantByScac(carrierScac)
                .orElseThrow(() -> new InvalidBookingNoticeException("Can't find carrier for given SCAC: " + carrierScac))
                .getId();
    }

    private Integer getCustomerParticipantId(Integer customerInttraId) {
        return networkParticipantClient.getNetworkParticipantByInttraCompanyId(customerInttraId)
                .orElseThrow(() -> new InvalidBookingNoticeException("Can't find customer for given InttraId: " + customerInttraId))
                .getId();
    }

    private Integer getCustomerParticipantId(String alias, Integer globalParticipantId) {
        return networkParticipantClient.findAlias(alias, globalParticipantId)
                .orElseThrow(() -> new InvalidCustomerException("Can't find customer for given alias: " + alias))
                .getRefId();
    }
}
