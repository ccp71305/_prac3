package com.inttra.mercury.containertracking.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.networkservices.geography.GeographyService;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.booking.networkservices.referencedata.ReferenceDataService;
import com.inttra.mercury.booking.service.BookingService;
import com.inttra.mercury.containertracking.model.ContainerTrackingEvent;
import com.inttra.mercury.containertracking.model.ContainerTrackingEventMessage;
import com.inttra.mercury.containertracking.persistence.ContainerTrackingEventDao;
import com.inttra.mercury.util.CollectionSupport;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;
import org.testng.Assert;
import org.testng.annotations.Test;

public class ContainerTrackingServiceTest {

	@Test
	public void testGetBookingMultipleResults() {
		
		User actor = TestSupport.genRandomUser(888999, "BOOKING_ADMIN");
		String carrierId = TestSupport.genRandomString("CARRIER_");
		String carrierReferenceNumber = TestSupport.genRandomString("CARRIER_REFERENCE_");

		Booking booking0 = Mockito.mock(Booking.class);
		Booking booking1 = Mockito.mock(Booking.class);
		
		BookingService bookingService = Mockito.mock(BookingService.class);
		Mockito.when(bookingService.getBookings(Mockito.eq(actor), Mockito.eq(carrierId), Mockito.eq(carrierReferenceNumber))).thenReturn(CollectionSupport.list(booking0, booking1));

		ContainerTrackingEventDao containerTrackingEventDao = Mockito.mock(ContainerTrackingEventDao.class);
		NetworkParticipantServiceImpl networkParticipantService = Mockito.mock(NetworkParticipantServiceImpl.class);

		GeographyService geographyService = Mockito.mock(GeographyService.class);

		ReferenceDataService referenceDataService = Mockito.mock(ReferenceDataService.class);

		ContainerTrackingService containerTrackingService = new ContainerTrackingService(containerTrackingEventDao, bookingService, networkParticipantService, geographyService, referenceDataService);
		Optional<Booking> result = containerTrackingService.getBooking(actor, carrierId, carrierReferenceNumber);
		
		Assert.assertNotNull(result);
		Assert.assertFalse(result.isPresent());
	}

	@Test
	public void testGetBookingOneResult() {
		
		User actor = TestSupport.genRandomUser(888999, "BOOKING_ADMIN");
		String carrierId = TestSupport.genRandomString("CARRIER_");
		String carrierReferenceNumber = TestSupport.genRandomString("CARRIER_REFERENCE_");

		Booking booking0 = Mockito.mock(Booking.class);
		
		BookingService bookingService = Mockito.mock(BookingService.class);
		Mockito.when(bookingService.getBookings(Mockito.eq(actor), Mockito.eq(carrierId), Mockito.eq(carrierReferenceNumber))).thenReturn(CollectionSupport.list(booking0));

		ContainerTrackingEventDao containerTrackingEventDao = Mockito.mock(ContainerTrackingEventDao.class);
		NetworkParticipantServiceImpl networkParticipantService = Mockito.mock(NetworkParticipantServiceImpl.class);
		
		GeographyService geographyService = Mockito.mock(GeographyService.class);

		ReferenceDataService referenceDataService = Mockito.mock(ReferenceDataService.class);

		ContainerTrackingService containerTrackingService = new ContainerTrackingService(containerTrackingEventDao, bookingService, networkParticipantService, geographyService, referenceDataService);
		Optional<Booking> result = containerTrackingService.getBooking(actor, carrierId, carrierReferenceNumber);
		
		Assert.assertNotNull(result);
		Assert.assertTrue(result.isPresent());
		Assert.assertEquals(result.get(), booking0);
	}
	
	@SuppressWarnings("unchecked")
	@Test
	public void testNewContainerTrackingEventUnknownScac() {
		
		OffsetDateTime now = OffsetDateTime.now();
		
		User actor = TestSupport.genRandomUser(888999, "BOOKING_ADMIN");
		
		String scac = TestSupport.genRandomString("SCAC_");
		
		ContainerTrackingEventMessage payload = Mockito.mock(ContainerTrackingEventMessage.class);
		Mockito.when(payload.getCarrierScac()).thenReturn(scac);

		BookingService bookingService = Mockito.mock(BookingService.class);

		ContainerTrackingEventDao containerTrackingEventDao = Mockito.mock(ContainerTrackingEventDao.class);

		NetworkParticipantServiceImpl networkParticipantService = Mockito.mock(NetworkParticipantServiceImpl.class);
		Mockito.when(networkParticipantService.getByScacCode(Mockito.anyString())).thenReturn(Optional.empty());

		Map<String, Optional<NetworkParticipant>> byScac = new HashMap<String, Optional<NetworkParticipant>>();
		
		Map<String, Optional<Booking>> byHashKey = Mockito.mock(Map.class);

		GeographyService geographyService = Mockito.mock(GeographyService.class);
		
		ReferenceDataService referenceDataService = Mockito.mock(ReferenceDataService.class);

		ContainerTrackingService containerTrackingService = new ContainerTrackingService(containerTrackingEventDao, bookingService, networkParticipantService, geographyService, referenceDataService);
		ContainerTrackingEvent event = containerTrackingService.newContainerTrackingEvent(actor, new Audit(actor), byScac, byHashKey, payload, now);
		
		Assert.assertNull(event);
		Assert.assertEquals(byScac.get(scac), Optional.empty());
		
		Mockito.verify(payload).getCarrierScac();
		
		Mockito.verify(networkParticipantService).getByScacCode(Mockito.eq(scac));

		Mockito.verifyNoMoreInteractions(byHashKey, networkParticipantService, containerTrackingEventDao, bookingService, payload, geographyService, referenceDataService);
	}
	
	@Test
	public void testNewContainerTrackingEventUnknownBooking() throws Exception {
		
		OffsetDateTime now = OffsetDateTime.now();

		User actor = TestSupport.genRandomUser(888999, "BOOKING_ADMIN");
		
		String carrierScac = TestSupport.genRandomString("SCAC_");
		String carrierId = TestSupport.genRandomString("CARRIER_");
		String carrierReferenceNumber = TestSupport.genRandomString("CARRIER_REFERENCE_");
		
		ContainerTrackingEventMessage payload = Mockito.mock(ContainerTrackingEventMessage.class);
		Mockito.when(payload.getCarrierScac()).thenReturn(carrierScac);
		Mockito.when(payload.getCarrierReferenceNumber()).thenReturn(carrierReferenceNumber);

		BookingService bookingService = Mockito.mock(BookingService.class);

		ContainerTrackingEventDao containerTrackingEventDao = Mockito.mock(ContainerTrackingEventDao.class);

		NetworkParticipant carrier = Mockito.mock(NetworkParticipant.class);
		Mockito.when(carrier.getInttraCompanyId()).thenReturn(carrierId);
		
		NetworkParticipantServiceImpl networkParticipantService = Mockito.mock(NetworkParticipantServiceImpl.class);
		Mockito.when(networkParticipantService.getByScacCode(Mockito.anyString())).thenReturn(Optional.of(carrier));

		Map<String, Optional<NetworkParticipant>> byScac = new HashMap<String, Optional<NetworkParticipant>>();
		
		Map<String, Optional<Booking>> byHashKey = new HashMap<String, Optional<Booking>>();

		GeographyService geographyService = Mockito.mock(GeographyService.class);
		
		ReferenceDataService referenceDataService = Mockito.mock(ReferenceDataService.class);

		ContainerTrackingService containerTrackingService = new ContainerTrackingService(containerTrackingEventDao, bookingService, networkParticipantService, geographyService, referenceDataService);
		ContainerTrackingEvent event = containerTrackingService.newContainerTrackingEvent(actor, new Audit(actor), byScac, byHashKey, payload, now);
		
		Assert.assertNotNull(event);
		Assert.assertEquals(byScac.get(carrierScac), Optional.of(carrier));
		Assert.assertEquals(byHashKey.get(ContainerTrackingEvent.calcHashKey(carrierScac, carrierReferenceNumber)), Optional.empty());
		Assert.assertNotNull(event.getExpiresOn());
		
		Mockito.verify(payload, Mockito.atLeastOnce()).getCarrierScac();
		Mockito.verify(payload, Mockito.atLeastOnce()).getCarrierReferenceNumber();
		Mockito.verify(payload, Mockito.atLeastOnce()).getTxSetHdrNumber();
		Mockito.verify(payload, Mockito.atLeastOnce()).getZip();

		Mockito.verify(bookingService).getBookings(Mockito.eq(actor), Mockito.eq(carrierId), Mockito.eq(carrierReferenceNumber));

		Mockito.verify(networkParticipantService).getByScacCode(Mockito.eq(carrierScac));
		
		Mockito.verifyNoMoreInteractions(networkParticipantService, containerTrackingEventDao, bookingService, payload, geographyService, referenceDataService);


	}

	@Test
	public void testNewContainerTrackingEvent() {
		
		OffsetDateTime now = OffsetDateTime.now();

		User actor = TestSupport.genRandomUser(888999, "BOOKING_ADMIN");
		
		String carrierScac = TestSupport.genRandomString("SCAC_");
		String carrierId = TestSupport.genRandomString("CARRIER_");
		String carrierReferenceNumber = TestSupport.genRandomString("CARRIER_REFERENCE_");
		String inttraReferenceNumber = TestSupport.genRandomString("INTTRA_REFERENCE_");
		String equipmentId = TestSupport.genRandomString("EQUIPMENT_");
		String equipmentTypeId = TestSupport.genRandomString("22G0_");
		Date latestStatusDate = new Date(LocalDateTime.now());
		String statusLocationCode = TestSupport.genRandomString("LOC_");
		String sealNumber = TestSupport.genRandomString("SEAL_");
		long txSetHdrNumber = System.currentTimeMillis();
		String zip = TestSupport.genRandomString("ZIP_");
		java.util.Date expiresOn = new java.util.Date();
		
		ContainerTrackingEventMessage payload = Mockito.mock(ContainerTrackingEventMessage.class);
		Mockito.when(payload.getCarrierScac()).thenReturn(carrierScac);
		Mockito.when(payload.getCarrierReferenceNumber()).thenReturn(carrierReferenceNumber);
		Mockito.when(payload.getEquipmentId()).thenReturn(equipmentId);
		Mockito.when(payload.getTxSetHdrNumber()).thenReturn(txSetHdrNumber);
		Mockito.when(payload.getZip()).thenReturn(zip);
		Mockito.when(payload.getEquipmentTypeId()).thenReturn(equipmentTypeId);
		Mockito.when(payload.getStatusDate()).thenReturn(latestStatusDate);
		Mockito.when(payload.getStatusLocationCode()).thenReturn(statusLocationCode);
		Mockito.when(payload.getSealNumber()).thenReturn(sealNumber);

		Booking booking = Mockito.mock(Booking.class);
		Mockito.when(booking.getCarrierId()).thenReturn(carrierId);
		Mockito.when(booking.getCarrierReferenceNumber()).thenReturn(carrierReferenceNumber);
		Mockito.when(booking.getInttraReferenceNumber()).thenReturn(inttraReferenceNumber);
		Mockito.when(booking.getExpiresOn()).thenReturn(expiresOn);
		
		BookingService bookingService = Mockito.mock(BookingService.class);
		Mockito.when(bookingService.getBookings(Mockito.eq(actor), Mockito.eq(carrierId), Mockito.eq(carrierReferenceNumber))).thenReturn(CollectionSupport.list(booking));

		ContainerTrackingEventDao containerTrackingEventDao = Mockito.mock(ContainerTrackingEventDao.class);

		NetworkParticipant carrier = Mockito.mock(NetworkParticipant.class);
		Mockito.when(carrier.getInttraCompanyId()).thenReturn(carrierId);
		
		NetworkParticipantServiceImpl networkParticipantService = Mockito.mock(NetworkParticipantServiceImpl.class);
		Mockito.when(networkParticipantService.getByScacCode(Mockito.anyString())).thenReturn(Optional.of(carrier));

		Map<String, Optional<NetworkParticipant>> byScac = new HashMap<String, Optional<NetworkParticipant>>();
		
		Map<String, Optional<Booking>> byHashKey = new HashMap<String, Optional<Booking>>();

		GeographyService geographyService = Mockito.mock(GeographyService.class);

		ReferenceDataService referenceDataService = Mockito.mock(ReferenceDataService.class);

		ContainerTrackingService containerTrackingService = new ContainerTrackingService(containerTrackingEventDao, bookingService, networkParticipantService, geographyService, referenceDataService);
		ContainerTrackingEvent event = containerTrackingService.newContainerTrackingEvent(actor, new Audit(actor), byScac, byHashKey, payload, now);

		String hashKey = ContainerTrackingEvent.calcHashKey(carrierScac, carrierReferenceNumber);
		String sortKey = ContainerTrackingEvent.calcSortKey(zip, txSetHdrNumber);
		
		Assert.assertNotNull(event);
		Assert.assertEquals(event.getCarrierReferenceNumber(), carrierReferenceNumber);
		Assert.assertEquals(event.getHashKey(), hashKey);
		Assert.assertEquals(event.getSortKey(), sortKey);
		Assert.assertEquals(event.getExpiresOn(), new java.util.Date((expiresOn.getTime() / 1000) * 1000));
		Assert.assertEquals(byScac.get(carrierScac), Optional.of(carrier));
		Assert.assertEquals(byHashKey.get(hashKey), Optional.of(booking));
		
		Mockito.verify(payload, Mockito.atLeastOnce()).getCarrierScac();
		Mockito.verify(payload, Mockito.atLeastOnce()).getCarrierReferenceNumber();
		Mockito.verify(payload, Mockito.atLeastOnce()).getTxSetHdrNumber();
		Mockito.verify(payload, Mockito.atLeastOnce()).getZip();
		
		Mockito.verify(bookingService).getBookings(Mockito.eq(actor), Mockito.eq(carrierId), Mockito.eq(carrierReferenceNumber));

		Mockito.verify(booking).getExpiresOn();
		
		Mockito.verify(networkParticipantService).getByScacCode(Mockito.eq(carrierScac));
		
		Mockito.verifyNoMoreInteractions(networkParticipantService, containerTrackingEventDao, bookingService, payload, booking, geographyService, referenceDataService);


	}
	
	private ContainerTrackingEventMessage newContainerTrackingEventMessage(LocalDateTime now, 
			String carrierReferenceNumber, 
			String carrierScac, 
			String equipmentId) {
		return ContainerTrackingEventMessage.builder()
				.carrierReferenceNumber(carrierReferenceNumber)
				.carrierScac(carrierScac)
				.conveyanceNumber(TestSupport.genRandomString("CONVEYANCE_NUMBER_"))
				.equipmentId(equipmentId)
				.equipmentTypeId("22G0")
				.fullEmptyIndicatorCode("E")
				.sealNumber(TestSupport.genRandomString("SEAL_"))
				.statusCode("X4")
				.statusDate(new Date(now.plusDays(TestSupport.genRandomInt(10,30))))
				.statusLocationCode(TestSupport.genRandomString("LOCATION_"))
				.txSetHdrNumber(TestSupport.genRandomInt(99999999,999999999))
				.vesselName(TestSupport.genRandomString("VESSEL_"))
				.zip(TestSupport.genRandomString("TT_") + ".zip")
				.build();
	}
	
	@SuppressWarnings("unchecked")
	@Test
	public void testAddEvents() throws Exception {
		
		LocalDateTime now = LocalDateTime.now();
		
		InttraPrincipal actor = TestSupport.genRandomUser(888999, "BOOKING_CPD");
		
		String inttraReferenceNumber = TestSupport.genRandomString("INTTRA_REFERENCE_");
		String carrierReferenceNumber = TestSupport.genRandomString("CARRIER_REFERENCE_");
		
		List<ContainerTrackingEventMessage> events0 = CollectionSupport.list(
				newContainerTrackingEventMessage(now, carrierReferenceNumber, "0BEL", TestSupport.genRandomString("EQUIPMENT_")),
				newContainerTrackingEventMessage(now, carrierReferenceNumber, "0BEL", TestSupport.genRandomString("EQUIPMENT_")),
				newContainerTrackingEventMessage(now, carrierReferenceNumber, "0BEL", TestSupport.genRandomString("EQUIPMENT_")));
		
		ContainerTrackingEventDao containerTrackingEventDao = Mockito.mock(ContainerTrackingEventDao.class);
		Mockito.when(containerTrackingEventDao.save(Mockito.any(Iterable.class))).thenAnswer(new Answer<List<ContainerTrackingEvent>>() {
			@Override
			public List<ContainerTrackingEvent> answer(InvocationOnMock invocation) throws Throwable {
				return (List<ContainerTrackingEvent>)invocation.getArgument(0);
			}
			
		});

		Booking booking = Mockito.mock(Booking.class);
		Mockito.when(booking.getExpiresOn()).thenReturn(new java.util.Date());
		Mockito.when(booking.getInttraReferenceNumber()).thenReturn(inttraReferenceNumber);
		Mockito.when(booking.getCarrierReferenceNumber()).thenReturn(carrierReferenceNumber);
		
		BookingService bookingService = Mockito.mock(BookingService.class);
		Mockito.when(bookingService.getBookings(Mockito.eq(actor), Mockito.eq("888999"), Mockito.eq(carrierReferenceNumber))).thenReturn(CollectionSupport.list(booking));

		NetworkParticipantServiceImpl networkParticipantServiceImpl = Mockito.mock(NetworkParticipantServiceImpl.class);
		Mockito.when(networkParticipantServiceImpl.getByScacCode(Mockito.eq("0BEL"))).thenReturn(Optional.of(NetworkParticipant.builder().scacCode("0BEL").inttraCompanyId("888999").build()));
		
		GeographyService geographyService = Mockito.mock(GeographyService.class);

		ReferenceDataService referenceDataService = Mockito.mock(ReferenceDataService.class);

		ContainerTrackingService containerTrackingService = new ContainerTrackingService(containerTrackingEventDao, bookingService, networkParticipantServiceImpl, geographyService, referenceDataService);
		
		containerTrackingService.addEvents(actor, events0);
		
		Mockito.verify(networkParticipantServiceImpl).getByScacCode("0BEL");
		Mockito.verify(containerTrackingEventDao).save(Mockito.any(Iterable.class));
		Mockito.verify(bookingService).getBookings(Mockito.eq(actor), Mockito.eq("888999"), Mockito.eq(carrierReferenceNumber));
		
		Mockito.verifyNoMoreInteractions(containerTrackingEventDao, bookingService, networkParticipantServiceImpl, geographyService, referenceDataService);
	}
}
