package com.inttra.mercury.cam.bookingnotice.commands;

import com.google.common.collect.ImmutableList;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.atlantida.helper.ErrorString;
import com.inttra.mercury.cam.bookingnotice.events.BookingEvent;
import com.inttra.mercury.cam.bookingnotice.events.BookingEventsAttacher;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.model.BookingNoticeView;
import com.inttra.mercury.cam.bookingnotice.model.BookingState;
import com.inttra.mercury.cam.bookingnotice.model.Carrier;
import com.inttra.mercury.cam.bookingnotice.model.Container;
import com.inttra.mercury.cam.bookingnotice.model.FirstMainCarriage;
import com.inttra.mercury.cam.bookingnotice.model.LastMainCarriage;
import com.inttra.mercury.cam.bookingnotice.model.Party;
import com.inttra.mercury.cam.bookingnotice.persistence.BookingNoticeService;
import com.inttra.mercury.cam.bookingnotice.service.ContainerCalculator;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.contract.model.ContractUnit;
import com.inttra.mercury.cam.contract.service.ContractService;
import com.inttra.mercury.cam.core.model.ContainerType;
import com.inttra.mercury.cam.core.model.Geography;
import com.inttra.mercury.cam.core.model.NetworkParticipant;
import com.inttra.mercury.cam.core.model.Seaport;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.core.service.external.CachingContainerTypeService;
import com.inttra.mercury.cam.core.service.external.ConnectionType;
import com.inttra.mercury.cam.core.service.external.GeographyClient;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.cam.core.service.message.ErrorMessagesService;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.customer.model.Customer;
import com.inttra.mercury.cam.customer.model.CustomerUnit;
import com.inttra.mercury.cam.customer.service.CustomerService;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang.StringUtils;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import static com.inttra.mercury.cam.bookingnotice.model.PartyType.Consignee;
import static com.inttra.mercury.cam.bookingnotice.model.PartyType.Shipper;
import static java.util.stream.Collectors.toList;
import static org.apache.commons.lang3.StringUtils.isNotBlank;

@Singleton
public class BookingNoticeValidator extends AbstractBookingCommandHandler<BookingCommand.Validate> {
    private final BookingNoticeService bookingNoticeService;
    private final ViewRecovery viewRecovery;
    private final NetworkParticipantServiceClient networkParticipantClient;
    private final GeographyClient geographyClient;
    private final ErrorMessagesService errorMessagesService;
    private final CustomerService customerService;
    private final Clock clock;
    private final CachingContainerTypeService cachingContainerTypeService;
    private final ContractService contractService;
    private final ContainerCalculator containerCalculator;

    public interface BookingErrorMessages {
        String CARRIER_NOTCONNECTED = "cfast.error.bookingnotice.carrier.notconnected";
        String CARRIER_NOTFOUND = "cfast.error.bookingnotice.carrier.notfound";
        String CARRIER_BLANK = "cfast.error.bookingnotice.carrier.blank";
        String PORTOFLOAD_INVALID = "cfast.error.bookingnotice.portofload.invalid";
        String FIRSTCARRIAGE_BLANK = "cfast.error.bookingnotice.firstcarriage.blank";
        String PORTOFDISCHARGE_INVALID = "cfast.error.bookingnotice.portofdischarge.invalid";
        String LASTCARRIAGE_BLANK = "cfast.error.bookingnotice.lastcarriage.blank";
        String INVALID_STATE = "cfast.error.bookingnotice.state.invalid";
        String FFREF_REQUEST_DUPLICATE = "cfast.error.bookingnotice.ffref.duplicate";
        String FFREF_REQUEST_BLANK = "cfast.error.bookingnotice.ffref.blank";
        String SAIL_DATE_BLANK = "cfast.error.bookingnotice.saildate.blank";
        String CREATED_DATE_BLANK = "cfast.error.bookingnotice.createddate.blank";
        String CANNOT_RESOLVE_ALIAS = "cfast.error.bookingnotice.customer.invalid";
        String CONTAINER_CODE_INVALID = "cfast.error.bookingnotice.containercode.invalid";
        String CONTAINER_CODE_BLANK = "cfast.error.bookingnotice.containercode.blank";
        String CONTAINERS_BLANK = "cfast.error.bookingnotice.containers.blank";
        String CONTRACT_BLANK = "cfast.error.bookingnotice.contract.blank";
        String CONTRACT_INVALID = "cfast.error.bookingnotice.contract.invalid";
    }

    @Inject
    public BookingNoticeValidator(BookingNoticeService bookingNoticeService, ViewRecovery viewRecovery, BookingEventsAttacher bookingEventsAttacher,
                                  GeographyClient geographyClient, NetworkParticipantServiceClient networkParticipantClient,
                                  ErrorMessagesService errorMessagesService, CustomerService customerService, Clock clock,
                                  CachingContainerTypeService cachingContainerTypeService, ContractService contractService,
                                  ContainerCalculator containerCalculator) {
        super(bookingNoticeService, viewRecovery, bookingEventsAttacher);
        this.viewRecovery = viewRecovery;
        this.networkParticipantClient = networkParticipantClient;
        this.geographyClient = geographyClient;
        this.errorMessagesService = errorMessagesService;
        this.bookingNoticeService = bookingNoticeService;
        this.customerService = customerService;
        this.clock = clock;
        this.cachingContainerTypeService = cachingContainerTypeService;
        this.contractService = contractService;
        this.containerCalculator = containerCalculator;
    }

    @Override
    protected List<BookingEvent> handleCommand(BookingNotice bookingNotice, BookingNoticeView bookingNoticeView, BookingCommand.Validate command) {
        if (!BookingState.isCodeValid(bookingNotice.getState())) {
            return validateUnknown(command.getTenantContext(), bookingNotice);
        }
        if (BookingState.isRequest(bookingNotice) && BookingState.isExternalSource(bookingNotice)) {
            return validateRequest(command.getTenantContext(), bookingNotice);
        }
        if (BookingState.isConfirm(bookingNotice)) {
            return validateConfirm(command.getTenantContext(), bookingNotice);
        }
        if (BookingState.isTerminatingState(bookingNotice)) {
            return validateCancel(command.getTenantContext(), bookingNotice);
        }
        if (BookingState.isAmend(bookingNotice)) {
            return validateAmend(command.getTenantContext(), bookingNotice);
        }
        return Collections.emptyList();
    }

    private List<BookingEvent> validateUnknown(TenantContext tenantContext, BookingNotice bookingNotice) {
        List<ErrorString> errors = new ArrayList<>();

        Optional<NetworkParticipant> carrier = validateCarrier(tenantContext, errors, bookingNotice.getCarrier());
        final FirstMainCarriage firstMainCarriage = bookingNotice.getFirstMainCarriage();
        Optional<Geography> portOfLoad = validateFirstMainCarriage(errors, firstMainCarriage);
        LastMainCarriage lastMainCarriage = bookingNotice.getLastMainCarriage();
        Optional<Geography> portOfDischarge = validateLastMainCarriage(errors, lastMainCarriage);

        final Customers customers = validateParties(errors, tenantContext, bookingNotice.getParties());

        ErrorString errorString = ErrorString.wrap(BookingErrorMessages.INVALID_STATE, bookingNotice.getState());
        String errorMessage = errorMessagesService.formatError(tenantContext, errorString);

        List<Integer> teuQuantities = bookingNotice.getContainers() != null ?
                containerCalculator.getTeuQuantities(bookingNotice.getContainers()) : null;

        return Collections.singletonList(
                BookingEvent.RequestRejected.builder()
                        .tenantContext(tenantContext)
                        .parentBookingRequestId(bookingNotice.getUniqueId())
                        .sourceBookingNoticeId(bookingNotice.getUniqueId())
                        .freightForwarderReference(bookingNotice.getFreightForwarderReference())
                        .reasons(ImmutableList.of(errorMessage))
                        .created(LocalDateTime.now(clock))
                        .containers(bookingNotice.getContainers())
                        .containerTeus(teuQuantities)
                        .carrierId(carrier.map(NetworkParticipant::getId).orElse(null))
                        .carrierName(carrier.map(NetworkParticipant::getName).orElse(null))
                        .portOfLoad(portOfLoad.map(Seaport::new).orElse(null))
                        .portOfDischarge(portOfDischarge.map(Seaport::new).orElse(null))
                        .consignor(customers.getConsignor().map(CustomerUnit::of).orElse(null))
                        .build()
        );
    }

    private List<BookingEvent> validateAmend(TenantContext tenantContext, BookingNotice bookingNoticeAmend) {
        List<ErrorString> errors = new ArrayList<>();

        validateCreatedDate(errors, bookingNoticeAmend.getCreatedDateTimeUTC());

        if (errors.isEmpty()) {
            BookingEvent.AmendAccepted amendAccepted = BookingEvent.AmendAccepted.builder()
                    .tenantContext(tenantContext)
                    .sourceBookingNoticeId(bookingNoticeAmend.getUniqueId())
                    .created(LocalDateTime.now(clock))
                    .build();
            return Collections.singletonList(amendAccepted);
        } else {
            BookingEvent.AmendRejected amendRejected = BookingEvent.AmendRejected.builder()
                    .tenantContext(tenantContext)
                    .sourceBookingNoticeId(bookingNoticeAmend.getUniqueId())
                    .created(LocalDateTime.now(clock))
                    .reasons(formatErrors(tenantContext, errors))
                    .build();
            return Collections.singletonList(amendRejected);
        }
    }

    private List<BookingEvent> validateConfirm(TenantContext tenantContext, BookingNotice bookingNoticeConfirm) {
        List<ErrorString> errors = new ArrayList<>();

        validateCreatedDate(errors, bookingNoticeConfirm.getCreatedDateTimeUTC());

        if (errors.isEmpty()) {
            BookingEvent.ConfirmAccepted confirmAccepted = BookingEvent.ConfirmAccepted.builder()
                    .tenantContext(tenantContext)
                    .sourceBookingNoticeId(bookingNoticeConfirm.getUniqueId())
                    .created(LocalDateTime.now(clock))
                    .build();
            return Collections.singletonList(confirmAccepted);
        } else {
            BookingEvent.ConfirmRejected confirmRejected = BookingEvent.ConfirmRejected.builder()
                    .tenantContext(tenantContext)
                    .sourceBookingNoticeId(bookingNoticeConfirm.getUniqueId())
                    .created(LocalDateTime.now(clock))
                    .reasons(formatErrors(tenantContext, errors))
                    .build();
            return Collections.singletonList(confirmRejected);
        }
    }

    private List<BookingEvent> validateCancel(TenantContext tenantContext, BookingNotice bookingNoticeCancel) {
        List<ErrorString> errors = new ArrayList<>();

        validateCreatedDate(errors, bookingNoticeCancel.getCreatedDateTimeUTC());

        if (errors.isEmpty()) {
            BookingEvent.CancelAccepted cancelAccepted = BookingEvent.CancelAccepted.builder()
                    .tenantContext(tenantContext)
                    .sourceBookingNoticeId(bookingNoticeCancel.getUniqueId())
                    .created(LocalDateTime.now(clock))
                    .build();
            return Collections.singletonList(cancelAccepted);
        } else {
            BookingEvent.CancelRejected cancelRejected = BookingEvent.CancelRejected.builder()
                    .tenantContext(tenantContext)
                    .sourceBookingNoticeId(bookingNoticeCancel.getUniqueId())
                    .created(LocalDateTime.now(clock))
                    .reasons(formatErrors(tenantContext, errors))
                    .build();
            return Collections.singletonList(cancelRejected);
        }
    }

    private List<BookingEvent> validateRequest(TenantContext tenantContext, BookingNotice bookingNoticeRequest) {
        List<ErrorString> errors = new ArrayList<>();
        final String freightForwarderReference = bookingNoticeRequest.getFreightForwarderReference();

        validateFfRef(tenantContext, bookingNoticeRequest, errors);
        validateCreatedDate(errors, bookingNoticeRequest.getCreatedDateTimeUTC());
        validateContainers(errors, bookingNoticeRequest.getContainers());
        Optional<NetworkParticipant> carrier = validateCarrier(tenantContext, errors, bookingNoticeRequest.getCarrier());
        final FirstMainCarriage firstMainCarriage = bookingNoticeRequest.getFirstMainCarriage();
        Optional<Geography> portOfLoad = validateFirstMainCarriage(errors, firstMainCarriage);
        Optional<Geography> portOfDischarge = validateLastMainCarriage(errors, bookingNoticeRequest.getLastMainCarriage());
        Optional<YearAndWeek> yearAndWeek = validateSailDate(errors,
                firstMainCarriage != null ? firstMainCarriage.getEstimatedDepartureDateTimeUTC() : null);

        final Customers customers = validateParties(errors, tenantContext, bookingNoticeRequest.getParties());

        String contractNumber = bookingNoticeRequest.getContractNumber();
        Optional<Contract> contract = validateContract(tenantContext, errors, carrier.orElse(null), contractNumber);

        List<Integer> teuQuantities = bookingNoticeRequest.getContainers() != null ?
                containerCalculator.getTeuQuantities(bookingNoticeRequest.getContainers()) : null;

        if (errors.isEmpty() && carrier.isPresent()
                && portOfLoad.isPresent() && portOfDischarge.isPresent()
                && yearAndWeek.isPresent()) {
            NetworkParticipant carrierParticipant = carrier.get();
            BookingEvent.RequestAccepted requestAccepted = BookingEvent.RequestAccepted.builder()
                    .tenantContext(tenantContext)
                    .parentBookingRequestId(bookingNoticeRequest.getUniqueId())
                    .sourceBookingNoticeId(bookingNoticeRequest.getUniqueId())
                    .carrierId(carrierParticipant.getId())
                    .carrierName(carrierParticipant.getName())
                    .portOfLoad(new Seaport(portOfLoad.get()))
                    .portOfDischarge(new Seaport(portOfDischarge.get()))
                    .yearAndWeek(yearAndWeek.get())
                    .consignor(customers.getConsignor().map(CustomerUnit::of).orElse(null))
                    .consignee(customers.getConsignee().map(CustomerUnit::of).orElse(null))
                    .contract(contract.map(ContractUnit::from).orElse(null))
                    .created(LocalDateTime.now(clock))
                    .containers(bookingNoticeRequest.getContainers())
                    .containerTeus(teuQuantities)
                    .build();
            return Collections.singletonList(requestAccepted);
        } else {
            BookingEvent.RequestRejected requestRejected = BookingEvent.RequestRejected.builder()
                    .tenantContext(tenantContext)
                    .parentBookingRequestId(bookingNoticeRequest.getUniqueId())
                    .sourceBookingNoticeId(bookingNoticeRequest.getUniqueId())
                    .freightForwarderReference(freightForwarderReference)
                    .reasons(formatErrors(tenantContext, errors))
                    .created(LocalDateTime.now(clock))
                    .containers(bookingNoticeRequest.getContainers())
                    .containerTeus(teuQuantities)
                    .carrierId(carrier.map(NetworkParticipant::getId).orElse(null))
                    .carrierName(carrier.map(NetworkParticipant::getName).orElse(null))
                    .portOfLoad(portOfLoad.map(Seaport::new).orElse(null))
                    .portOfDischarge(portOfDischarge.map(Seaport::new).orElse(null))
                    .consignor(customers.getConsignor().map(CustomerUnit::of).orElse(null))
                    .build();
            return Collections.singletonList(requestRejected);
        }
    }

    private List<String> formatErrors(TenantContext tenantContext, List<ErrorString> errors) {
        return errors.stream()
                .map(errorString -> errorMessagesService.formatError(tenantContext, errorString))
                .collect(toList());
    }

    private Optional<Contract> validateContract(TenantContext tenantContext, List<ErrorString> errors, NetworkParticipant carrier, String contractNumber) {
        if (isNotBlank(contractNumber)) {
            List<Contract> allContracts = contractService.getAllContracts(tenantContext, false);
            Optional<Contract> optionalContract = allContracts.stream()
                    .filter(contract -> carrier == null || Objects.equals(carrier.getId(), contract.getCarrierParticipantId()))
                    .filter(contract -> contract.getContractNumber().equalsIgnoreCase(contractNumber))
                    .findFirst();
            if (!optionalContract.isPresent()) {
                errors.add(ErrorString.wrap(BookingErrorMessages.CONTRACT_INVALID, contractNumber));
            }
            return optionalContract;
        } else {
            errors.add(ErrorString.wrap(BookingErrorMessages.CONTRACT_BLANK));
        }
        return Optional.empty();
    }

    private Customers validateParties(List<ErrorString> errors, TenantContext tenantContext, List<Party> partiesNullable) {
        final List<Party> parties = Optional.ofNullable(partiesNullable).orElse(Collections.emptyList());

        final Optional<Party> consignorParty = parties.stream()
                .filter(r -> Shipper.getCode().equals(r.getPartyType()))
                .findAny();

        final Optional<Party> consigneeParty = parties.stream()
                .filter(r -> Consignee.getCode().equals(r.getPartyType()))
                .findAny();

        if (!consignorParty.isPresent() && !consigneeParty.isPresent()) {
            // add error no valid parties given
            return new Customers(Optional.empty(), Optional.empty());
        }

        final Optional<Customer> consignorCustomer = consignorParty.map(party -> getCustomerForParty(tenantContext, party))
                .filter(Optional::isPresent).map(Optional::get);

        final Optional<Customer> consigneeCustomer = consigneeParty.map(party -> getCustomerForParty(tenantContext, party))
                .filter(Optional::isPresent).map(Optional::get);

        if (!consignorCustomer.isPresent() && !consigneeCustomer.isPresent()) {
            consignorParty.ifPresent(consignor ->
                    errors.add(ErrorString.wrap(BookingErrorMessages.CANNOT_RESOLVE_ALIAS, Shipper.getCode(), consignor.getPartnerAlias())));
            consigneeParty.ifPresent(consignee ->
                    errors.add(ErrorString.wrap(BookingErrorMessages.CANNOT_RESOLVE_ALIAS, Consignee.getCode(), consignee.getPartnerAlias())));
        }

        return new Customers(consigneeCustomer, consignorCustomer);
    }

    private Optional<Customer> getCustomerForParty(TenantContext tenantContext, Party party) {
        return customerService.getByAlias(tenantContext.getGlobalParticipantId(), party.getPartnerAlias());
    }

    private Optional<YearAndWeek> validateSailDate(List<ErrorString> errors, LocalDateTime sailDateTimeUTC) {
        if (sailDateTimeUTC == null) {
            errors.add(ErrorString.wrap(BookingErrorMessages.SAIL_DATE_BLANK));
            return Optional.empty();
        }
        YearAndWeek yearAndWeek = new YearAndWeek(sailDateTimeUTC);
        return Optional.of(yearAndWeek);
    }

    private void validateCreatedDate(List<ErrorString> errors, LocalDateTime createdDateTimeUTC) {
        if (createdDateTimeUTC == null) {
            errors.add(ErrorString.wrap(BookingErrorMessages.CREATED_DATE_BLANK));
        }
    }

    private void validateContainers(List<ErrorString> errors, List<Container> containers) {
        if (containers != null && !containers.isEmpty()) {
            containers.forEach(container -> {
                if (StringUtils.isNotBlank(container.getContainerISOCode())) {
                    final Optional<ContainerType> containerType =
                            cachingContainerTypeService.getContainerType(container.getContainerISOCode());
                    if (!containerType.isPresent()) {
                        errors.add(ErrorString.wrap(BookingErrorMessages.CONTAINER_CODE_INVALID, container.getContainerISOCode()));
                    }
                } else {
                    errors.add(ErrorString.wrap(BookingErrorMessages.CONTAINER_CODE_BLANK));
                }
            });
        } else {
            errors.add(ErrorString.wrap(BookingErrorMessages.CONTAINERS_BLANK));
        }
    }

    private void validateFfRef(TenantContext tenantContext, BookingNotice bookingNoticeRequest, List<ErrorString> errors) {
        String freightForwarderReference = bookingNoticeRequest.getFreightForwarderReference();
        if (isNotBlank(freightForwarderReference)) {
            List<BookingNotice> requestsByFreightForwarderRef = bookingNoticeService.findByFreightForwarderRef(tenantContext, freightForwarderReference)
                    .stream()
                    .filter(bookingNotice -> !bookingNotice.getUniqueId().equals(bookingNoticeRequest.getUniqueId()))
                    .filter(BookingState::isRequest)
                    .filter(BookingState::isExternalSource)
                    .collect(toList());
            for (BookingNotice bookingNoticeDuplicate : requestsByFreightForwarderRef) {
                BookingNoticeView duplicateView = viewRecovery.recover(bookingNoticeDuplicate, BookingNoticeView::new);
                if (duplicateView.isValid()) {
                    errors.add(ErrorString.wrap(BookingErrorMessages.FFREF_REQUEST_DUPLICATE, bookingNoticeDuplicate.getUniqueId()));
                }
            }
        } else {
            errors.add(ErrorString.wrap(BookingErrorMessages.FFREF_REQUEST_BLANK));
        }
    }

    private Optional<NetworkParticipant> validateCarrier(TenantContext tenantContext, List<ErrorString> errors, Carrier carrier) {
        if (carrier != null && isNotBlank(carrier.getScac())) {
            String scacCode = carrier.getScac().trim();
            Optional<NetworkParticipant> networkParticipantByScac = networkParticipantClient.findNetworkParticipantByScac(scacCode);
            if (networkParticipantByScac.isPresent()) {
                NetworkParticipant carrierParticipant = networkParticipantByScac.get();
                Map<Integer, Boolean> connectionBetweenParticipants = networkParticipantClient.verifyConnectionBetweenParticipants(tenantContext.getGlobalParticipantId(),
                        ConnectionType.CARRIER.getType(), ImmutableList.of(carrierParticipant.getId()));
                if (!connectionBetweenParticipants.getOrDefault(carrierParticipant.getId(), false)) {
                    ErrorString carrierNotConnected = ErrorString.wrap(BookingErrorMessages.CARRIER_NOTCONNECTED, scacCode);
                    errors.add(carrierNotConnected);
                } else {
                    return Optional.of(carrierParticipant);
                }
            } else {
                ErrorString carrierNotFound = ErrorString.wrap(BookingErrorMessages.CARRIER_NOTFOUND, scacCode);
                errors.add(carrierNotFound);
            }
        } else {
            ErrorString noCarrierInfo = ErrorString.wrap(BookingErrorMessages.CARRIER_BLANK);
            errors.add(noCarrierInfo);
        }
        return Optional.empty();
    }

    private Optional<Geography> validateFirstMainCarriage(List<ErrorString> errors, FirstMainCarriage firstMainCarriage) {
        if (firstMainCarriage != null && isNotBlank(firstMainCarriage.getPortOfLoadUNLoc())) {
            String portOfLoadUNLoc = firstMainCarriage.getPortOfLoadUNLoc();
            Optional<Geography> byUnlocCode = geographyClient.getByUnlocCode(portOfLoadUNLoc);
            if (byUnlocCode.isPresent()) {
                return byUnlocCode;
            } else {
                ErrorString invalidPort = ErrorString.wrap(BookingErrorMessages.PORTOFLOAD_INVALID, portOfLoadUNLoc);
                errors.add(invalidPort);
            }
        } else {
            ErrorString invalidFirstMainCarriage = ErrorString.wrap(BookingErrorMessages.FIRSTCARRIAGE_BLANK);
            errors.add(invalidFirstMainCarriage);
        }
        return Optional.empty();
    }

    private Optional<Geography> validateLastMainCarriage(List<ErrorString> errors, LastMainCarriage lastMainCarriage) {
        if (lastMainCarriage != null && isNotBlank(lastMainCarriage.getPortOfDischargeUNLoc())) {
            String portOfDischargeUNLoc = lastMainCarriage.getPortOfDischargeUNLoc();
            Optional<Geography> byUnlocCode = geographyClient.getByUnlocCode(portOfDischargeUNLoc);
            if (byUnlocCode.isPresent()) {
                return byUnlocCode;
            } else {
                ErrorString invalidPort = ErrorString.wrap(BookingErrorMessages.PORTOFDISCHARGE_INVALID, portOfDischargeUNLoc);
                errors.add(invalidPort);
            }
        } else {
            ErrorString invalidLastMainCarriage = ErrorString.wrap(BookingErrorMessages.LASTCARRIAGE_BLANK);
            errors.add(invalidLastMainCarriage);
        }
        return Optional.empty();
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    private class Customers {
        private Optional<Customer> consignee;
        private Optional<Customer> consignor;
    }
}
