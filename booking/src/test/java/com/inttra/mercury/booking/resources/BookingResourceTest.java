package com.inttra.mercury.booking.resources;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;

import com.inttra.mercury.booking.inbound.decline.DeclineRequest;
import com.inttra.mercury.booking.model.CancelRequest;
import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.decline.DeclineReplaceMessage;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.booking.service.BookingDisposition;
import com.inttra.mercury.booking.service.BookingResult;
import com.inttra.mercury.booking.service.BookingService;
import com.inttra.mercury.booking.service.ValidationService;
import com.inttra.mercury.containertracking.service.ContainerTrackingService;
import com.inttra.mercury.util.CollectionSupport;

public class BookingResourceTest {

	@Test
	public void testRequestDispositionRejected() {
		
		User user = TestSupport.genRandomUser(1000, "BOOKING_ADMIN");
		user.setNetworkParticipantId(TestSupport.genRandomInt(100, 200));

		BookingService bookingService = Mockito.mock(BookingService.class);
		Mockito.when(bookingService.request(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.isNull())).thenReturn(new BookingResult(Collections.emptyList(), BookingDisposition.REJECTED));
		Mockito.when(bookingService.pending(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.isNull())).thenReturn(new BookingResult(Collections.emptyList(), BookingDisposition.REJECTED));
		Mockito.when(bookingService.confirm(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.isNull())).thenReturn(new BookingResult(Collections.emptyList(), BookingDisposition.REJECTED));
		Mockito.when(bookingService.cancel(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.isNull())).thenReturn(new BookingResult(Collections.emptyList(), BookingDisposition.REJECTED));
		Mockito.when(bookingService.decline(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.isNull())).thenReturn(new BookingResult(Collections.emptyList(), BookingDisposition.REJECTED));
		Mockito.when(bookingService.amend(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.isNull())).thenReturn(new BookingResult(Collections.emptyList(), BookingDisposition.REJECTED));
		Mockito.when(bookingService.replace(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.isNull())).thenReturn(new BookingResult(Collections.emptyList(), BookingDisposition.REJECTED));

		ValidationService validationService = Mockito.mock(ValidationService.class);

		NetworkParticipantServiceImpl networkParticipantService = Mockito.mock(NetworkParticipantServiceImpl.class);
		Mockito.when(networkParticipantService.getByNetworkParticipantId(Mockito.eq(user.getNetworkParticipantId())))
		.thenReturn(Optional.of(new NetworkParticipant(user.getNetworkParticipantId(), TestSupport.genRandomString("NP_"), String.valueOf(user.getCompanyId()), null)));
		
		ContainerTrackingService containerTrackingService = Mockito.mock(ContainerTrackingService.class);

		CarrierBookingResource carrierResource = new CarrierBookingResource(bookingService, validationService, containerTrackingService);
		CustomerBookingResource customerResource = new CustomerBookingResource(bookingService, validationService, networkParticipantService);

		SecurityContext securityContext = Mockito.mock(SecurityContext.class);
		Mockito.when(securityContext.getUserPrincipal()).thenReturn(user);
		
		List<Response> responses = CollectionSupport.list(
				customerResource.request(securityContext, Mockito.mock(BookingRequestContract.class)),
				customerResource.cancel(securityContext, TestSupport.genRandomString("INTTRA_REF_"), Mockito.mock(CancelRequest.class)),
				customerResource.amend(securityContext, TestSupport.genRandomString("INTTRA_REF_"), Mockito.mock(BookingRequestContract.class)),
				carrierResource.decline(securityContext, TestSupport.genRandomString("INTTRA_REF_"), Mockito.mock(DeclineRequest.class)),
				carrierResource.acknowledge(securityContext, TestSupport.genRandomString("INTTRA_REF_"), Mockito.mock(ConfirmPendingMessage.class)),
				carrierResource.confirm(securityContext, TestSupport.genRandomString("INTTRA_REF_"), Mockito.mock(ConfirmPendingMessage.class)),
				carrierResource.replace(securityContext, TestSupport.genRandomString("INTTRA_REF_"), Mockito.mock(DeclineReplaceMessage.class))
		);
		
		for (Response response : responses) {
			Assert.assertNotNull(response);
			Assert.assertEquals(response.getStatus(), Response.Status.BAD_REQUEST.getStatusCode());
		}
	}

}
