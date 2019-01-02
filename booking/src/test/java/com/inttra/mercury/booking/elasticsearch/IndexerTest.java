package com.inttra.mercury.booking.elasticsearch;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.inttra.mercury.booking.AbstractIntegrationTest;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.elasticsearch.SearcherTest.BookingAndValidationContext;
import com.inttra.mercury.util.JsonSupport;

import io.searchbox.client.JestResult;

public class IndexerTest extends AbstractIntegrationTest {
	
	@Test(groups = { "integration" })
	public void testGet() throws Exception {

		String bookingId = TestSupport.genRandomString("BOOKING_");
		String inttraReferenceNumber = TestSupport.genRandomString("INTTRARef_");

		BookingAndValidationContext bookingAndValidationContext = SearcherTest.genRandomBookingAndValidationContext(bookingId, inttraReferenceNumber);
		
		Indexer indexer = getInstance(Indexer.class);
		IndexedBooking indexedBooking0 = indexer.index(bookingAndValidationContext.getBooking());
		
		Thread.sleep(3000);
		
		JestResult result = indexer.get(indexedBooking0.getId());
		
		Assert.assertNotNull(result);
		Assert.assertTrue(result.isSucceeded());

		IndexedBooking indexedBooking1 = JsonSupport.fromJson(result.getSourceAsString(), IndexedBooking.class);
		
		Assert.assertNotNull(indexedBooking1);
		
		Assert.assertNotNull(indexedBooking1.getExpiresOn());
		Assert.assertNotNull(indexedBooking1.getCompanyIds());
		
		Assert.assertNotNull(indexedBooking1.getCreatedDateUtc());
		Assert.assertNotNull(indexedBooking1.getLastModifiedDateUtc());
		Assert.assertNotNull(indexedBooking1.getState());
		
		Assert.assertNotNull(indexedBooking1.getBookerName());
		Assert.assertNotNull(indexedBooking1.getShipperName());
		Assert.assertNotNull(indexedBooking1.getForwarderName());
		Assert.assertNotNull(indexedBooking1.getConsigneeName());
		Assert.assertNotNull(indexedBooking1.getContractPartyName());
		Assert.assertNotNull(indexedBooking1.getCarrierName());
		
		Assert.assertNotNull(indexedBooking1.getInttraReferenceNumber());
		Assert.assertNotNull(indexedBooking1.getContractNumber());
		Assert.assertNotNull(indexedBooking1.getCarrierReferenceNumber());
		Assert.assertNotNull(indexedBooking1.getShipperReferenceNumbers());
		Assert.assertFalse(indexedBooking1.getShipperReferenceNumbers().isEmpty());
		Assert.assertNotNull(indexedBooking1.getForwarderReferenceNumbers());
		Assert.assertFalse(indexedBooking1.getForwarderReferenceNumbers().isEmpty());
		Assert.assertNotNull(indexedBooking1.getPurchaseOrderNumbers());
		Assert.assertFalse(indexedBooking1.getPurchaseOrderNumbers().isEmpty());
		Assert.assertNotNull(indexedBooking1.getBillOfLadingNumbers());
		Assert.assertFalse(indexedBooking1.getBillOfLadingNumbers().isEmpty());
		Assert.assertNotNull(indexedBooking1.getTariffNumber());
		Assert.assertNotNull(indexedBooking1.getContractPartyReferenceNumbers());
		Assert.assertFalse(indexedBooking1.getContractPartyReferenceNumbers().isEmpty());
		Assert.assertNotNull(indexedBooking1.getConsigneeReferenceNumbers());
		Assert.assertFalse(indexedBooking1.getConsigneeReferenceNumbers().isEmpty());
		
		Assert.assertNotNull(indexedBooking1.getPlaceOfCarrierReceipt());
		Assert.assertNotNull(indexedBooking1.getPlaceOfCarrierReceiptEarliestDepartureDate());
		Assert.assertNotNull(indexedBooking1.getPlaceOfCarrierReceiptEarliestDepartureDateAsSubmitted());
		Assert.assertNotNull(indexedBooking1.getPlaceOfCarrierReceiptEarliestDepartureDateAsSubmittedFormat());
		Assert.assertTrue(indexedBooking1.isPlaceOfCarrierReceiptEarliestDepartureDateAsSubmittedHasTimeComponent());
		
		Assert.assertNotNull(indexedBooking1.getPlaceOfCarrierReceiptEstimatedDepartureDate());
		Assert.assertNotNull(indexedBooking1.getPlaceOfCarrierReceiptEstimatedDepartureDateAsSubmitted());
		Assert.assertNotNull(indexedBooking1.getPlaceOfCarrierReceiptEstimatedDepartureDateAsSubmittedFormat());
		Assert.assertTrue(indexedBooking1.isPlaceOfCarrierReceiptEstimatedDepartureDateAsSubmittedHasTimeComponent());
		
		Assert.assertNotNull(indexedBooking1.getFirstLegCutoffDate());
		Assert.assertNotNull(indexedBooking1.getFirstLegCutoffDateAsSubmitted());
		Assert.assertNotNull(indexedBooking1.getFirstLegCutoffDateAsSubmittedFormat());
		Assert.assertTrue(indexedBooking1.isFirstLegCutoffDateAsSubmittedHasTimeComponent());

		Assert.assertNotNull(indexedBooking1.getPortOfLoad());
		Assert.assertNotNull(indexedBooking1.getPortOfLoadEstimatedDepartureDate());
		Assert.assertNotNull(indexedBooking1.getPortOfLoadEstimatedDepartureDateAsSubmitted());
		Assert.assertNotNull(indexedBooking1.getPortOfLoadEstimatedDepartureDateAsSubmittedFormat());
		Assert.assertTrue(indexedBooking1.isPortOfLoadEstimatedDepartureDateAsSubmittedHasTimeComponent());
		Assert.assertNotNull(indexedBooking1.getPortOfLoadEarliestDepartureDate());
		Assert.assertNotNull(indexedBooking1.getPortOfLoadEarliestDepartureDateAsSubmitted());
		Assert.assertNotNull(indexedBooking1.getPortOfLoadEarliestDepartureDateAsSubmittedFormat());
		Assert.assertTrue(indexedBooking1.isPortOfLoadEarliestDepartureDateAsSubmittedHasTimeComponent());

		Assert.assertNotNull(indexedBooking1.getMainCarriageCutoffDate());
		Assert.assertNotNull(indexedBooking1.getMainCarriageCutoffDateAsSubmitted());
		Assert.assertNotNull(indexedBooking1.getMainCarriageCutoffDateAsSubmittedFormat());
		Assert.assertTrue(indexedBooking1.isMainCarriageCutoffDateAsSubmittedHasTimeComponent());
		
		Assert.assertNotNull(indexedBooking1.getMainCarriageVesselName());
		Assert.assertNotNull(indexedBooking1.getMainCarriageConveyanceNumber());
		Assert.assertNotNull(indexedBooking1.getFirstLegVesselName());
		Assert.assertNotNull(indexedBooking1.getFirstLegConveyanceNumber());

		Assert.assertNotNull(indexedBooking1.getPlaceOfCarrierDelivery());

		Assert.assertNotNull(indexedBooking1.getPlaceOfCarrierDeliveryEstimatedArrivalDate());
		Assert.assertNotNull(indexedBooking1.getPlaceOfCarrierDeliveryEstimatedArrivalDateAsSubmitted());
		Assert.assertNotNull(indexedBooking1.getPlaceOfCarrierDeliveryEstimatedArrivalDateAsSubmittedFormat());
		Assert.assertTrue(indexedBooking1.isPlaceOfCarrierDeliveryEstimatedArrivalDateAsSubmittedHasTimeComponent());
		
		Assert.assertNotNull(indexedBooking1.getPlaceOfCarrierDeliveryLatestDeliveryDate());
		Assert.assertNotNull(indexedBooking1.getPlaceOfCarrierDeliveryLatestDeliveryDateAsSubmitted());
		Assert.assertNotNull(indexedBooking1.getPlaceOfCarrierDeliveryLatestDeliveryDateAsSubmittedFormat());
		Assert.assertTrue(indexedBooking1.isPlaceOfCarrierDeliveryLatestDeliveryDateAsSubmittedHasTimeComponent());

		Assert.assertNotNull(indexedBooking1.getShipmentId());

		Assert.assertNotNull(indexedBooking1.getParentInttraReferenceNumber());
		Assert.assertNotNull(indexedBooking1.getChildInttraReferenceNumbers());
		Assert.assertFalse(indexedBooking1.getChildInttraReferenceNumbers().isEmpty());

		Assert.assertNotNull(indexedBooking1.getLastModifiedBy());

		Assert.assertNotNull(indexedBooking1.getVgmCutoffDate());
		Assert.assertNotNull(indexedBooking1.getVgmCutoffDateAsSubmitted());
		Assert.assertNotNull(indexedBooking1.getVgmCutoffDateAsSubmittedFormat());
		Assert.assertFalse(indexedBooking1.isVgmCutoffDateAsSubmittedHasTimeComponent()); // specified as CCYYMMDD above
		
		Assert.assertNotNull(indexedBooking1.getDocumentationCutoffDate());
		Assert.assertNotNull(indexedBooking1.getDocumentationCutoffDateAsSubmitted());
		Assert.assertNotNull(indexedBooking1.getDocumentationCutoffDateAsSubmittedFormat());
		Assert.assertTrue(indexedBooking1.isDocumentationCutoffDateAsSubmittedHasTimeComponent());
		
		Assert.assertNotNull(indexedBooking1.getFullContainerDropoffLocation());
		Assert.assertNotNull(indexedBooking1.getNumContainers());
		
		Assert.assertNotNull(indexedBooking1.getFullContainerDropoffLocationCutoffDate());
		Assert.assertNotNull(indexedBooking1.getFullContainerDropoffLocationCutoffDateAsSubmitted());
		Assert.assertNotNull(indexedBooking1.getFullContainerDropoffLocationCutoffDateAsSubmittedFormat());
		Assert.assertNotNull(indexedBooking1.isFullContainerDropoffLocationCutoffDateAsSubmittedHasTimeComponent());
		
		Assert.assertNotNull(indexedBooking1.getContainerTypes());
		
		Assert.assertNotNull(indexedBooking1.getCarrierScac());

		Assert.assertNotNull(indexedBooking1.getCarrierIdAndName());
		Assert.assertNotNull(indexedBooking1.getCarrierId());
		Assert.assertNotNull(indexedBooking1.getChannel());
		
		Assert.assertNotNull(indexedBooking1.getCreatedBy());
		Assert.assertNotNull(indexedBooking1.getCreatedByAndFullName());
		
		Assert.assertNotNull(indexedBooking1.getPortOfDischarge());
		Assert.assertNotNull(indexedBooking1.getPortOfDischargeEstimatedArrivalDate());
		Assert.assertNotNull(indexedBooking1.getPortOfDischargeEstimatedArrivalDateAsSubmitted());
		Assert.assertNotNull(indexedBooking1.getPortOfDischargeEstimatedArrivalDateAsSubmittedFormat());
		Assert.assertTrue(indexedBooking1.isPortOfDischargeEstimatedArrivalDateAsSubmittedHasTimeComponent());
		Assert.assertNotNull(indexedBooking1.getPortOfDischargeLatestDeliveryDate());
		Assert.assertNotNull(indexedBooking1.getPortOfDischargeLatestDeliveryDateAsSubmitted());
		Assert.assertNotNull(indexedBooking1.getPortOfDischargeLatestDeliveryDateAsSubmittedFormat());
		Assert.assertTrue(indexedBooking1.isPortOfDischargeLatestDeliveryDateAsSubmittedHasTimeComponent());
		Assert.assertFalse(indexedBooking1.isNonInttraBooking());
		Assert.assertNotNull(indexedBooking1.getLatestShipperReferenceNumber());
		
		Assert.assertEquals(indexedBooking1, indexedBooking0);
		
	}
	
	@Test(groups={"integration"})
	public void testDelete() throws Exception {
		
		String bookingId = TestSupport.genRandomString("BOOKING_");
		String inttraReferenceNumber = TestSupport.genRandomString("INTTRARef_");

		BookingAndValidationContext bookingAndValidationContext = SearcherTest.genRandomBookingAndValidationContext(bookingId, inttraReferenceNumber);
		
		Indexer indexer = getInstance(Indexer.class);
		IndexedBooking indexedBooking0 = indexer.index(bookingAndValidationContext.getBooking());
		
		Thread.sleep(3000);
		
		JestResult result0 = indexer.get(indexedBooking0.getId());
		
		Assert.assertNotNull(result0);
		Assert.assertTrue(result0.isSucceeded());

		IndexedBooking indexedBooking1 = JsonSupport.fromJson(result0.getSourceAsString(), IndexedBooking.class);
		
		Assert.assertNotNull(indexedBooking1);
		
		JestResult result1 = indexer.delete(indexedBooking0.getId());

		Assert.assertNotNull(result1);
		Assert.assertTrue(result1.isSucceeded());

		Thread.sleep(3000);

		JestResult result2 = indexer.get(indexedBooking0.getId());
		
		Assert.assertNotNull(result2);
		Assert.assertFalse(result2.isSucceeded());

	}

}
