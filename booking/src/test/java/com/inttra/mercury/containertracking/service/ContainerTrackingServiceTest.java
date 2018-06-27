package com.inttra.mercury.containertracking.service;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.booking.service.BookingService;
import com.inttra.mercury.containertracking.model.ContainerTrackingEvent;
import com.inttra.mercury.containertracking.model.ContainerTrackingEventMessage;
import com.inttra.mercury.containertracking.persistence.ContainerTrackingEventDao;
import com.inttra.mercury.util.CollectionSupport;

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

		ContainerTrackingService containerTrackingService = new ContainerTrackingService(containerTrackingEventDao, bookingService, networkParticipantService);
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

		ContainerTrackingService containerTrackingService = new ContainerTrackingService(containerTrackingEventDao, bookingService, networkParticipantService);
		Optional<Booking> result = containerTrackingService.getBooking(actor, carrierId, carrierReferenceNumber);
		
		Assert.assertNotNull(result);
		Assert.assertTrue(result.isPresent());
		Assert.assertEquals(result.get(), booking0);
	}
	
	@SuppressWarnings("unchecked")
	@Test
	public void testNewContainerTrackingEventUnknownScac() {
		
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

		ContainerTrackingService containerTrackingService = new ContainerTrackingService(containerTrackingEventDao, bookingService, networkParticipantService);
		ContainerTrackingEvent event = containerTrackingService.newContainerTrackingEvent(actor, new Audit(actor), byScac, byHashKey, payload);
		
		Assert.assertNull(event);
		Assert.assertEquals(byScac.get(scac), Optional.empty());
		
		Mockito.verify(payload).getCarrierScac();
		
		Mockito.verify(networkParticipantService).getByScacCode(Mockito.eq(scac));

		Mockito.verifyNoMoreInteractions(byHashKey, networkParticipantService, containerTrackingEventDao, bookingService, payload);
	}
	
	@Test
	public void testNewContainerTrackingEventUnknownBooking() throws Exception {
		
		User actor = TestSupport.genRandomUser(888999, "BOOKING_ADMIN");
		
		String scac = TestSupport.genRandomString("SCAC_");
		String carrierId = TestSupport.genRandomString("CARRIER_");
		String carrierReferenceNumber = TestSupport.genRandomString("CARRIER_REFERENCE_");
		
		ContainerTrackingEventMessage payload = Mockito.mock(ContainerTrackingEventMessage.class);
		Mockito.when(payload.getCarrierScac()).thenReturn(scac);
		Mockito.when(payload.getCarrierReferenceNumber()).thenReturn(carrierReferenceNumber);

		BookingService bookingService = Mockito.mock(BookingService.class);

		ContainerTrackingEventDao containerTrackingEventDao = Mockito.mock(ContainerTrackingEventDao.class);

		NetworkParticipant carrier = Mockito.mock(NetworkParticipant.class);
		Mockito.when(carrier.getInttraCompanyId()).thenReturn(carrierId);
		
		NetworkParticipantServiceImpl networkParticipantService = Mockito.mock(NetworkParticipantServiceImpl.class);
		Mockito.when(networkParticipantService.getByScacCode(Mockito.anyString())).thenReturn(Optional.of(carrier));

		Map<String, Optional<NetworkParticipant>> byScac = new HashMap<String, Optional<NetworkParticipant>>();
		
		Map<String, Optional<Booking>> byHashKey = new HashMap<String, Optional<Booking>>();

		ContainerTrackingService containerTrackingService = new ContainerTrackingService(containerTrackingEventDao, bookingService, networkParticipantService);
		ContainerTrackingEvent event = containerTrackingService.newContainerTrackingEvent(actor, new Audit(actor), byScac, byHashKey, payload);
		
		Assert.assertNull(event);
		Assert.assertEquals(byScac.get(scac), Optional.of(carrier));
		Assert.assertEquals(byHashKey.get(ContainerTrackingEvent.calcHashKey(carrierId, carrierReferenceNumber)), Optional.empty());
		
		Mockito.verify(payload).getCarrierScac();
		Mockito.verify(payload).getCarrierReferenceNumber();
		
		Mockito.verify(bookingService).getBookings(Mockito.eq(actor), Mockito.eq(carrierId), Mockito.eq(carrierReferenceNumber));

		Mockito.verify(networkParticipantService).getByScacCode(Mockito.eq(scac));
		
		Mockito.verifyNoMoreInteractions(networkParticipantService, containerTrackingEventDao, bookingService, payload);


	}

	@Test
	public void testNewContainerTrackingEvent() {
		
		User actor = TestSupport.genRandomUser(888999, "BOOKING_ADMIN");
		
		String scac = TestSupport.genRandomString("SCAC_");
		String carrierId = TestSupport.genRandomString("CARRIER_");
		String carrierReferenceNumber = TestSupport.genRandomString("CARRIER_REFERENCE_");
		String inttraReferenceNumber = TestSupport.genRandomString("INTTRA_REFERENCE_");
		String equipmentId = TestSupport.genRandomString("EQUIPMENT_");
		long txSetHdrNumber = System.currentTimeMillis();
		String zip = TestSupport.genRandomString("ZIP_");
		java.util.Date expiresOn = new java.util.Date();
		
		ContainerTrackingEventMessage payload = Mockito.mock(ContainerTrackingEventMessage.class);
		Mockito.when(payload.getCarrierScac()).thenReturn(scac);
		Mockito.when(payload.getCarrierReferenceNumber()).thenReturn(carrierReferenceNumber);
		Mockito.when(payload.getEquipmentId()).thenReturn(equipmentId);
		Mockito.when(payload.getTxSetHdrNumber()).thenReturn(txSetHdrNumber);
		Mockito.when(payload.getZip()).thenReturn(zip);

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

		ContainerTrackingService containerTrackingService = new ContainerTrackingService(containerTrackingEventDao, bookingService, networkParticipantService);
		ContainerTrackingEvent event = containerTrackingService.newContainerTrackingEvent(actor, new Audit(actor), byScac, byHashKey, payload);

		String hashKey = ContainerTrackingEvent.calcHashKey(carrierId, carrierReferenceNumber);
		String sortKey = ContainerTrackingEvent.calcSortKey(zip, txSetHdrNumber);
		
		Assert.assertNotNull(event);
		Assert.assertEquals(event.getCarrierId(), carrierId);
		Assert.assertEquals(event.getCarrierReferenceNumber(), carrierReferenceNumber);
		Assert.assertEquals(event.getEquipmentId(), equipmentId);
		Assert.assertEquals(event.getHashKey(), hashKey);
		Assert.assertEquals(event.getSortKey(), sortKey);
		Assert.assertEquals(event.getInttraReferenceNumber(), inttraReferenceNumber);
		Assert.assertNotNull(event.getAudit());
		Assert.assertEquals(event.getExpiresOn(), new java.util.Date((expiresOn.getTime() / 1000) * 1000));
		Assert.assertEquals(byScac.get(scac), Optional.of(carrier));
		Assert.assertEquals(byHashKey.get(hashKey), Optional.of(booking));
		
		Mockito.verify(payload).getCarrierScac();
		Mockito.verify(payload, Mockito.times(2)).getCarrierReferenceNumber();
		Mockito.verify(payload).getEquipmentId();
		Mockito.verify(payload).getTxSetHdrNumber();
		Mockito.verify(payload).getZip();
		
		Mockito.verify(bookingService).getBookings(Mockito.eq(actor), Mockito.eq(carrierId), Mockito.eq(carrierReferenceNumber));

		Mockito.verify(booking).getInttraReferenceNumber();
		Mockito.verify(booking).getExpiresOn();
		
		Mockito.verify(networkParticipantService).getByScacCode(Mockito.eq(scac));
		
		Mockito.verifyNoMoreInteractions(networkParticipantService, containerTrackingEventDao, bookingService, payload, booking);


	}
}
