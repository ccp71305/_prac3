package com.inttra.mercury.containertracking.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.networkservices.geography.GeographyService;
import com.inttra.mercury.booking.networkservices.geography.model.Geography;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.booking.networkservices.referencedata.ReferenceDataService;
import com.inttra.mercury.booking.networkservices.referencedata.model.ContainerType;
import com.inttra.mercury.booking.service.BookingService;
import com.inttra.mercury.containertracking.model.Container;
import com.inttra.mercury.containertracking.model.ContainerTrackingEvent;
import com.inttra.mercury.containertracking.model.ContainerTrackingEventMessage;
import com.inttra.mercury.containertracking.persistence.ContainerTrackingEventDao;

import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import javax.inject.Inject;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ContainerTrackingService {
	
	private static final Logger logger = LoggerFactory.getLogger(ContainerTrackingService.class);

	private ContainerTrackingEventDao containerTrackingEventDao;

	private BookingService bookingService;
	
	private NetworkParticipantService networkParticipantService;
	
	private GeographyService geographyService;
	
	private ReferenceDataService referenceDataService;
	
	private static final ResourceBundle statusCodes = ResourceBundle.getBundle("containertracking/i18n/StatusCode");
	
	private static final ResourceBundle fullEmptyIndicatorCodes = ResourceBundle.getBundle("containertracking/i18n/FullEmptyIndicatorCode");

	@Inject
	public ContainerTrackingService(ContainerTrackingEventDao containerTrackingEventDao,
			BookingService bookingService,
			NetworkParticipantService networkParticipantService,
			GeographyService geographyService,
			ReferenceDataService referenceDataService) {
		this.containerTrackingEventDao = containerTrackingEventDao;
		this.bookingService = bookingService;
		this.networkParticipantService = networkParticipantService;
		this.geographyService = geographyService;
		this.referenceDataService = referenceDataService;
	}

	/**
	 * Get all of the containers associated with a booking, or null if no containers are found.
	 */
	public List<Container> getContainers(InttraPrincipal actor, String inttraReferenceNumber) throws Exception {
		Booking booking = bookingService.getBooking(actor, inttraReferenceNumber);
		if (booking != null) {
			String carrierScac = booking.getCarrierScac();
			String carrierReferenceNumber = booking.calcCarrierReferenceNumber();
			List<ContainerTrackingEvent> events = containerTrackingEventDao.findByCarrierScacAndCarrierReferenceNumber(carrierScac, carrierReferenceNumber);
			if (events != null && !events.isEmpty()) {
				Map<String, Optional<Geography>> statusLocations = new HashMap<String, Optional<Geography>>();
				Map<String, Optional<ContainerType>> containerTypes = new HashMap<String, Optional<ContainerType>>();
				return events
						.stream()
						.map(x -> x.getPayload())
						.filter(x -> x != null)
						.map(x -> updateStatusLocation(statusLocations, x))
						.map(x -> updateContainerType(containerTypes, x))
						.map(x -> updateCodes(x))
						.collect(Collectors.groupingBy(ContainerTrackingEventMessage::getEquipmentId))
						.values()
						.stream()
						.map(x -> new Container(booking, x)).collect(Collectors.toList());
			}
			else {
				logger.info(String.format("No events for booking %s", inttraReferenceNumber));
			}
		}
		else {
			logger.info(String.format("Can't find booking %s", inttraReferenceNumber));
		}
		return null;
	}
	
	private ContainerTrackingEventMessage updateContainerType(Map<String, Optional<ContainerType>> containerTypes, ContainerTrackingEventMessage containerTrackingEventMessage) {
		String equipmentTypeId = containerTrackingEventMessage.getEquipmentTypeId();
		if (equipmentTypeId != null) {
			Optional<ContainerType> containerType = containerTypes.computeIfAbsent(equipmentTypeId, referenceDataService::getContainerGroupType);
			containerType.ifPresent(x -> containerTrackingEventMessage.setEquipmentType(x));
		}
		return containerTrackingEventMessage;
	}
	
	private ContainerTrackingEventMessage updateStatusLocation(Map<String, Optional<Geography>> statusLocations, ContainerTrackingEventMessage containerTrackingEventMessage) {
		String statusLocationCode = containerTrackingEventMessage.getStatusLocationCode();
		if (statusLocationCode != null) {
			Optional<Geography> statusLocation = statusLocations.computeIfAbsent(statusLocationCode, geographyService::getByLocationCode);
			statusLocation.ifPresent(x -> containerTrackingEventMessage.setStatusLocation(x));
		}
		return containerTrackingEventMessage;
	}
	
	private ContainerTrackingEventMessage updateCodes(ContainerTrackingEventMessage containerTrackingEventMessage) {
		
		String statusCode = containerTrackingEventMessage.getStatusCode();
		if (statusCode != null) {
			if (statusCodes.containsKey(statusCode)) {
				containerTrackingEventMessage.setStatusDescription(statusCodes.getString(statusCode));
			}
			else {
				containerTrackingEventMessage.setStatusDescription(fullEmptyIndicatorCodes.getString("UNKNOWN"));
			}
		}
		
		String fullEmptyIndicatorCode = containerTrackingEventMessage.getFullEmptyIndicatorCode();
		if (fullEmptyIndicatorCode != null) {
			if (fullEmptyIndicatorCodes.containsKey(fullEmptyIndicatorCode)) {
				containerTrackingEventMessage.setFullEmptyIndicatorDescription(fullEmptyIndicatorCodes.getString(containerTrackingEventMessage.getFullEmptyIndicatorCode()));
			}
			else {
				containerTrackingEventMessage.setFullEmptyIndicatorDescription(fullEmptyIndicatorCodes.getString("UNKNOWN"));
			}
		}
		
		return containerTrackingEventMessage;
	}
	
	/**
	 * Get all of the containers associated with a equipment identifier and booking, or null if no containers are found.
	 */
	public Container getContainer(InttraPrincipal actor, String inttraReferenceNumber, String equipmentId) throws Exception {
		List<Container> containers = getContainers(actor, inttraReferenceNumber);
		if (containers != null && !containers.isEmpty()) {
			return containers.stream().filter(x -> x.getEquipmentId().equals(equipmentId)).findFirst().orElse(null);
		}
		return null;
	}
	
	ContainerTrackingEvent newContainerTrackingEvent(InttraPrincipal actor, Audit audit, 
			Map<String, Optional<NetworkParticipant>> byScac,
			Map<String, Optional<Booking>> byHashKey, ContainerTrackingEventMessage payload,
			OffsetDateTime now) {

		String carrierScac = payload.getCarrierScac();

		Optional<NetworkParticipant> carrier = byScac.computeIfAbsent(carrierScac, x -> x != null ? networkParticipantService.getByScacCode(x) : Optional.empty());
		if (!carrier.isPresent()) {
			logger.info(String.format("Can't resolve carrierScac %s, skipping event %s", carrierScac, payload));
			return null;
		}
		
		String carrierId = carrier.map(x -> x.getInttraCompanyId()).get();
		String carrierReferenceNumber = payload.getCarrierReferenceNumber();
		String hashKey = ContainerTrackingEvent.calcHashKey(carrierScac, carrierReferenceNumber);
		
		byHashKey.computeIfAbsent(hashKey, x -> getBooking(actor, carrierId, carrierReferenceNumber));
		if (!byHashKey.containsKey(hashKey) || !byHashKey.get(hashKey).isPresent()) {
			logger.info(String.format("Can't find booking for carrierId %s and carrierReferenceNumber %s", carrierId, carrierReferenceNumber, payload));
		}
		
		Optional<Booking> booking = byHashKey.get(hashKey);
		return booking.map(x -> new ContainerTrackingEvent(payload, x.getExpiresOn()))
				.orElse(new ContainerTrackingEvent(payload, java.util.Date.from(now.plusDays(400).toInstant())));

	}
	
	public int  addEvents(InttraPrincipal actor, List<ContainerTrackingEventMessage> payloads) {
		return addEvents(actor, payloads.stream(), OffsetDateTime.now());
	}
		
	public int addEvents(InttraPrincipal actor, Stream<ContainerTrackingEventMessage> payloads, OffsetDateTime now) {

		Audit audit = new Audit(actor);
		
		Map<String, Optional<NetworkParticipant>> byScac = new HashMap<String, Optional<NetworkParticipant>>();

		Map<String, Optional<Booking>> byHashKey = new HashMap<String, Optional<Booking>>();
		
		List<ContainerTrackingEvent> iterable = payloads
				.map(x -> newContainerTrackingEvent(actor, audit, byScac, byHashKey, x, now))
				.filter(x -> x != null)
				.collect(Collectors.toList());
		
		List<ContainerTrackingEvent> saved = containerTrackingEventDao.save(iterable);
		
		int count = saved.size();
		
		logger.info(String.format("Saved %d events", count));
		
		return count;
		
	}
	
	Optional<Booking> getBooking(InttraPrincipal actor, String carrierId, String carrierReferenceNumber) {
		List<Booking> bookings = bookingService.getBookings(actor, carrierId, carrierReferenceNumber);
		if (bookings != null && bookings.size() == 1) {
			return Optional.of(bookings.get(0));
		}
		else {
			return Optional.empty();
		}
	}
}
