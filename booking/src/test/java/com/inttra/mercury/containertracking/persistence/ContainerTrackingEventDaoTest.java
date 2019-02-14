package com.inttra.mercury.containertracking.persistence;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.List;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.inttra.mercury.booking.AbstractIntegrationTest;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.containertracking.model.ContainerTrackingEvent;
import com.inttra.mercury.containertracking.model.ContainerTrackingEventMessage;
import com.inttra.mercury.containertracking.model.ContainerTrackingEventMessageConverter;

public class ContainerTrackingEventDaoTest extends AbstractIntegrationTest {

	private ContainerTrackingEventMessage genRandomPayload(LocalDateTime now, long txSetHdrNumber, String carrierScac, String carrierReferenceNumber, String equipmentId) {
		return ContainerTrackingEventMessage.builder()
				.carrierReferenceNumber(carrierReferenceNumber)
				.carrierScac(carrierScac)
				.conveyanceNumber(TestSupport.genRandomString("CONVEYANCE_NUMBER_"))
				.equipmentId(equipmentId)
				.equipmentTypeId(TestSupport.genRandomString("EQUIPMENT_TYPE_ID_"))
				.fullEmptyIndicatorCode("L")
				.sealNumber(TestSupport.genRandomString("SEAL_NUMBER_"))
				.statusCode(TestSupport.genRandomString("STATUS_CODE_"))
				.statusDate(new Date(now))
				.statusLocationCode(TestSupport.genRandomString("STATUS_LOCATION_"))
				.txSetHdrNumber(txSetHdrNumber)
				.vesselName(TestSupport.genRandomString("VESSEL_"))
				.zip(TestSupport.genRandomString("ZIP_"))
				.build();
	}
	
	private ContainerTrackingEvent genRandomContainerTrackingEvent(OffsetDateTime now, long txSetHdrNumber, String carrierScac, String carrierReferenceNumber, String carrierId, String inttraReferenceNumber, String equipmentId) {
		ContainerTrackingEvent event0 = new ContainerTrackingEvent(
				genRandomPayload(now.toLocalDateTime(), txSetHdrNumber, carrierScac, carrierReferenceNumber, equipmentId), 
				java.util.Date.from(now.plusDays(400).toInstant()));
		return event0;
	}
	
	@Test(groups = {"integration"})
	public void testFindByCarrierIdAndCarrierReferenceNumber() throws Exception {
	
        OffsetDateTime now = OffsetDateTime.now();

        String carrierScac = TestSupport.genRandomString("SCAC_");
        String carrierId = TestSupport.genRandomString("CARRIER_");
		String carrierReferenceNumber = TestSupport.genRandomString("CARRIER_REFERENCE_");
		String equipmentId = TestSupport.genRandomString("EQUIPMENT_ID_");
		
		ContainerTrackingEvent event0 = genRandomContainerTrackingEvent(now, 123L, carrierScac, carrierReferenceNumber, carrierId, null, equipmentId);
		ContainerTrackingEvent event1 = genRandomContainerTrackingEvent(now, 456L, carrierScac, carrierReferenceNumber, carrierId, null, equipmentId);
		ContainerTrackingEvent event2 = genRandomContainerTrackingEvent(now, 789L, carrierScac, carrierReferenceNumber, carrierId, null, equipmentId);
		
		ContainerTrackingEventDao dao = getInstance(ContainerTrackingEventDao.class);
		dao.save(event0);
		dao.save(event1);
		dao.save(event2);
		
		List<ContainerTrackingEvent> result = dao.findByCarrierScacAndCarrierReferenceNumber(carrierScac, carrierReferenceNumber);
		
		Assert.assertNotNull(result);
		Assert.assertEquals(result.size(), 3);
		Assert.assertTrue(result.contains(event0));
		Assert.assertTrue(result.contains(event1));
		Assert.assertTrue(result.contains(event2));
		
	}
	
}
